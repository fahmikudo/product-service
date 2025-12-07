package id.fahmikudo.incubation.repository;

import id.fahmikudo.incubation.entity.Category;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;

public class CategorySpecificationQueryBuilder {

    public static Specification<Category> withId(Long id) {
        return (root, query, criteriaBuilder) ->
            criteriaBuilder.equal(root.get("id"), id);
    }

    public static Specification<Category> withIds(Collection<Long> ids) {
        return (root, query, criteriaBuilder) ->
            root.get("id").in(ids);
    }

}
