package id.fahmikudo.incubation.common.specification;

import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Generic specification builder that creates JPA Specifications dynamically
 * based on annotated request objects
 *
 * @param <T> Entity type
 */
public class DynamicSpecificationBuilder<T> {

    /**
     * Build a JPA Specification from an annotated request object
     *
     * @param request Request object with @QueryField annotations
     * @return JPA Specification
     */
    public Specification<T> buildSpecification(Object request) {
        if (request == null) {
            return (root, query, criteriaBuilder) -> null;
        }

        Specification<T> specification = (root, query, criteriaBuilder) -> null;

        // Apply query configuration (distinct, joins)
        specification = specification.and(buildQueryConfig(request));

        // Build predicates from annotated fields
        specification = specification.and(buildPredicates(request));

        return specification;
    }

    /**
     * Build query configuration specification (distinct, joins)
     */
    private Specification<T> buildQueryConfig(Object request) {
        QueryConfig config = request.getClass().getAnnotation(QueryConfig.class);
        if (config == null) {
            return (root, query, criteriaBuilder) -> null;
        }

        return (root, query, criteriaBuilder) -> {
            // Apply distinct
            if (config.distinct() && query != null) {
                query.distinct(true);
            }

            // Apply joins
            for (Join joinConfig : config.joins()) {
                applyJoin(root, joinConfig);
            }

            return null;
        };
    }

    /**
     * Apply a join configuration to the root
     */
    private void applyJoin(Root<T> root, Join joinConfig) {
        String[] pathParts = joinConfig.path().split("\\.");

        if (joinConfig.fetch()) {
            // Use fetch join
            jakarta.persistence.criteria.JoinType jpaJoinType = convertJoinType(joinConfig.type());
            FetchParent<?, ?> current = root;

            for (String part : pathParts) {
                current = current.fetch(part, jpaJoinType);
            }
        } else {
            // Use regular join
            jakarta.persistence.criteria.JoinType jpaJoinType = convertJoinType(joinConfig.type());
            From<?, ?> current = root;

            for (String part : pathParts) {
                current = current.join(part, jpaJoinType);
            }
        }
    }

    /**
     * Convert custom JoinType to JPA JoinType
     */
    private jakarta.persistence.criteria.JoinType convertJoinType(JoinType joinType) {
        return switch (joinType) {
            case LEFT -> jakarta.persistence.criteria.JoinType.LEFT;
            case RIGHT -> jakarta.persistence.criteria.JoinType.RIGHT;
            case INNER -> jakarta.persistence.criteria.JoinType.INNER;
        };
    }

    /**
     * Build predicates from annotated fields
     */
    private Specification<T> buildPredicates(Object request) {
        List<Specification<T>> andSpecifications = new ArrayList<>();
        java.util.Map<String, List<Specification<T>>> orGroups = new java.util.HashMap<>();

        for (Field field : getAllFields(request.getClass())) {
            QueryField annotation = field.getAnnotation(QueryField.class);
            if (annotation != null) {
                field.setAccessible(true);
                try {
                    Object value = field.get(request);
                    if (value != null) {
                        Specification<T> spec = buildPredicate(field, annotation, value);
                        if (spec != null) {
                            // Check if this field belongs to an OR group
                            String orGroupName = annotation.orGroup();
                            if (orGroupName != null && !orGroupName.isEmpty()) {
                                // Add to OR group
                                orGroups.computeIfAbsent(orGroupName, k -> new ArrayList<>()).add(spec);
                            } else {
                                // Add to AND specifications
                                andSpecifications.add(spec);
                            }
                        }
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Failed to access field: " + field.getName(), e);
                }
            }
        }

        // Combine OR groups
        for (List<Specification<T>> orGroupSpecs : orGroups.values()) {
            if (!orGroupSpecs.isEmpty()) {
                // Combine all specs in the OR group with OR logic
                Specification<T> orGroupSpec = orGroupSpecs.stream()
                        .reduce((spec1, spec2) -> (root, query, criteriaBuilder) ->
                            criteriaBuilder.or(spec1.toPredicate(root, query, criteriaBuilder),
                                             spec2.toPredicate(root, query, criteriaBuilder)))
                        .orElse(null);
                if (orGroupSpec != null) {
                    andSpecifications.add(orGroupSpec);
                }
            }
        }

        // Combine all specifications with AND logic
        Specification<T> emptySpec = (root, query, criteriaBuilder) -> null;
        return andSpecifications.stream()
                .reduce(emptySpec, Specification::and);
    }

    /**
     * Get all fields including inherited fields
     */
    private List<Field> getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        while (clazz != null && clazz != Object.class) {
            for (Field field : clazz.getDeclaredFields()) {
                fields.add(field);
            }
            clazz = clazz.getSuperclass();
        }
        return fields;
    }

    /**
     * Build a predicate for a single field
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private Specification<T> buildPredicate(Field field, QueryField annotation, Object value) {
        String path = annotation.path().isEmpty() ? field.getName() : annotation.path();
        QueryOperator operator = annotation.operator();
        boolean ignoreCase = annotation.ignoreCase();

        return (root, query, criteriaBuilder) -> {
            Expression<?> expression = getPath(root, path);

            return switch (operator) {
                case EQUALS -> {
                    if (ignoreCase && value instanceof String) {
                        yield criteriaBuilder.equal(
                                criteriaBuilder.lower(expression.as(String.class)),
                                ((String) value).toLowerCase()
                        );
                    }
                    yield criteriaBuilder.equal(expression, value);
                }
                case NOT_EQUALS -> criteriaBuilder.notEqual(expression, value);
                case LIKE -> {
                    if (ignoreCase) {
                        yield criteriaBuilder.like(
                                criteriaBuilder.lower(expression.as(String.class)),
                                "%" + ((String) value).toLowerCase() + "%"
                        );
                    }
                    yield criteriaBuilder.like(expression.as(String.class), "%" + value + "%");
                }
                case LIKE_START -> {
                    if (ignoreCase) {
                        yield criteriaBuilder.like(
                                criteriaBuilder.lower(expression.as(String.class)),
                                ((String) value).toLowerCase() + "%"
                        );
                    }
                    yield criteriaBuilder.like(expression.as(String.class), value + "%");
                }
                case LIKE_END -> {
                    if (ignoreCase) {
                        yield criteriaBuilder.like(
                                criteriaBuilder.lower(expression.as(String.class)),
                                "%" + ((String) value).toLowerCase()
                        );
                    }
                    yield criteriaBuilder.like(expression.as(String.class), "%" + value);
                }
                case IN -> expression.in((Collection<?>) value);
                case NOT_IN -> criteriaBuilder.not(expression.in((Collection<?>) value));
                case GREATER_THAN -> criteriaBuilder.greaterThan(
                        expression.as(Comparable.class),
                        (Comparable) value
                );
                case GREATER_THAN_OR_EQUAL -> criteriaBuilder.greaterThanOrEqualTo(
                        expression.as(Comparable.class),
                        (Comparable) value
                );
                case LESS_THAN -> criteriaBuilder.lessThan(
                        expression.as(Comparable.class),
                        (Comparable) value
                );
                case LESS_THAN_OR_EQUAL -> criteriaBuilder.lessThanOrEqualTo(
                        expression.as(Comparable.class),
                        (Comparable) value
                );
                case IS_NULL -> criteriaBuilder.isNull(expression);
                case IS_NOT_NULL -> criteriaBuilder.isNotNull(expression);
                case BETWEEN -> {
                    if (value instanceof List<?> list && list.size() == 2) {
                        yield criteriaBuilder.between(
                                expression.as(Comparable.class),
                                (Comparable) list.get(0),
                                (Comparable) list.get(1)
                        );
                    }
                    throw new IllegalArgumentException("BETWEEN operator requires a List with 2 elements");
                }
                case OR -> throw new IllegalArgumentException(
                    "OR operator should not be used directly. Use orGroup parameter in @QueryField annotation instead."
                );
            };
        };
    }

    /**
     * Get a path expression, supporting nested paths like "category.name"
     */
    private Expression<?> getPath(Root<T> root, String path) {
        String[] parts = path.split("\\.");
        Path<?> currentPath = root;

        for (String part : parts) {
            currentPath = currentPath.get(part);
        }

        return currentPath;
    }
}

