# Dynamic Specification Builder Pattern

A comprehensive, reusable pattern for building JPA Specifications dynamically using annotations.

## Overview

This pattern allows you to create type-safe, flexible query APIs without writing repetitive specification code. Simply annotate your request objects, and the `DynamicSpecificationBuilder` handles the rest.

## Features

- ✅ **Annotation-based**: Define query behavior declaratively
- ✅ **Reusable**: Works with any JPA entity
- ✅ **Type-safe**: Compile-time checking
- ✅ **Flexible**: Supports multiple operators (EQUALS, LIKE, IN, GREATER_THAN, etc.)
- ✅ **Join support**: Automatically handles entity relationships
- ✅ **Distinct queries**: Built-in distinct support
- ✅ **Case-insensitive**: Optional case-insensitive string matching
- ✅ **Nested paths**: Query nested entity fields (e.g., `category.name`)

## Architecture

### Core Components

1. **Annotations**
   - `@QueryConfig`: Class-level configuration (distinct, joins)
   - `@QueryField`: Field-level query configuration
   - `@Join`: Join configuration
   - `QueryOperator`: Supported query operators
   - `JoinType`: JOIN types (LEFT, RIGHT, INNER)

2. **Builder**
   - `DynamicSpecificationBuilder<T>`: Generic specification builder

## Usage Examples

### Example 1: Simple Query (Category)

```java
@QueryConfig(distinct = true)
public class CategoryEntityRequest extends BaseEntityRequest {

    @QueryField
    private Long id;

    @QueryField(operator = QueryOperator.IN)
    private Set<Long> ids;

    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true)
    private String name;
    
    // getters and setters...
}
```

**Repository Implementation:**
```java
@Component
public class CategoryRepositoryImpl implements CategoryRepository {
    private final CategoryJpaRepository categoryJpaRepository;
    private final DynamicSpecificationBuilder<Category> specificationBuilder;

    public CategoryRepositoryImpl(CategoryJpaRepository categoryJpaRepository) {
        this.categoryJpaRepository = categoryJpaRepository;
        this.specificationBuilder = new DynamicSpecificationBuilder<>();
    }

    @Override
    public Optional<List<Category>> findAll(CategoryEntityRequest request) {
        Specification<Category> specification = specificationBuilder.buildSpecification(request);
        List<Category> categories = categoryJpaRepository.findAll(specification);
        return Optional.of(categories);
    }
}
```

**Usage:**
```java
CategoryEntityRequest request = new CategoryEntityRequest();
request.setName("electronics"); // Will search for categories with name LIKE '%electronics%'
List<Category> categories = categoryRepository.findAll(request).orElse(Collections.emptyList());
```

### Example 2: Query with Join (Product with Category)

```java
@QueryConfig(
    distinct = true,
    joins = {
        @Join(path = "category", type = JoinType.LEFT, fetch = true)
    }
)
public class ProductEntityRequest extends BaseEntityRequest {

    @QueryField
    private Long id;

    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true)
    private String name;

    @QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
    private Double minPrice;

    @QueryField(operator = QueryOperator.LESS_THAN_OR_EQUAL, path = "price")
    private Double maxPrice;

    // Query by category ID (nested field)
    @QueryField(path = "category.id")
    private Long categoryId;

    // Query by category name (nested field)
    @QueryField(path = "category.name", operator = QueryOperator.LIKE, ignoreCase = true)
    private String categoryName;
    
    // getters and setters...
}
```

**Repository Implementation:**
```java
@Component
public class ProductRepositoryImpl implements ProductRepository {
    private final ProductJpaRepository productJpaRepository;
    private final DynamicSpecificationBuilder<Product> specificationBuilder;

    public ProductRepositoryImpl(ProductJpaRepository productJpaRepository) {
        this.productJpaRepository = productJpaRepository;
        this.specificationBuilder = new DynamicSpecificationBuilder<>();
    }

    @Override
    public Optional<List<Product>> findAll(ProductEntityRequest request) {
        Specification<Product> specification = specificationBuilder.buildSpecification(request);
        List<Product> products = productJpaRepository.findAll(specification);
        return Optional.of(products);
    }
}
```

**Usage:**
```java
// Find products by name and price range
ProductEntityRequest request = new ProductEntityRequest();
request.setName("laptop");
request.setMinPrice(500.0);
request.setMaxPrice(2000.0);
List<Product> products = productRepository.findAll(request).orElse(Collections.emptyList());

// Find products by category
ProductEntityRequest request2 = new ProductEntityRequest();
request2.setCategoryName("electronics");
List<Product> electronicProducts = productRepository.findAll(request2).orElse(Collections.emptyList());
```

## Supported Query Operators

| Operator | Description | Example |
|----------|-------------|---------|
| `EQUALS` | Exact match | `id = 1` |
| `NOT_EQUALS` | Not equal | `id != 1` |
| `LIKE` | Contains (case-sensitive) | `name LIKE '%value%'` |
| `LIKE_START` | Starts with | `name LIKE 'value%'` |
| `LIKE_END` | Ends with | `name LIKE '%value'` |
| `IN` | In collection | `id IN (1, 2, 3)` |
| `NOT_IN` | Not in collection | `id NOT IN (1, 2, 3)` |
| `GREATER_THAN` | Greater than | `price > 100` |
| `GREATER_THAN_OR_EQUAL` | Greater than or equal | `price >= 100` |
| `LESS_THAN` | Less than | `price < 100` |
| `LESS_THAN_OR_EQUAL` | Less than or equal | `price <= 100` |
| `IS_NULL` | Is null | `field IS NULL` |
| `IS_NOT_NULL` | Is not null | `field IS NOT NULL` |
| `BETWEEN` | Between two values | `price BETWEEN 10 AND 100` |

**Note:** For OR logic, use the `orGroup` parameter in `@QueryField` annotation. See OR Logic section below.

## OR Logic Support

### Using OR Groups

By default, all conditions are combined with AND logic. To use OR logic, use the `orGroup` parameter:

```java
@QueryConfig(distinct = true)
public class ProductSearchRequest extends BaseEntityRequest {

    // These fields are in the same OR group
    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true, orGroup = "search")
    private String name;

    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true, orGroup = "search")
    private String description;

    // This field is not in an OR group (combined with AND)
    @QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
    private Double minPrice;
}
```

**Generated Query:**
```sql
SELECT p FROM Product p 
WHERE (p.name LIKE '%laptop%' OR p.description LIKE '%laptop%')
  AND p.price >= 500.0
```

### OR Logic Rules

1. Fields with the **same** `orGroup` name are combined with **OR**
2. Fields with **different** `orGroup` names are combined with **AND**
3. Fields **without** `orGroup` are combined with **AND**
4. Each OR group is wrapped in parentheses

See `OR_LOGIC_GUIDE.md` for complete OR logic documentation with examples.

---

### @QueryConfig

Class-level annotation for query configuration.

**Attributes:**
- `distinct`: Apply DISTINCT to query (default: `false`)
- `joins`: Array of `@Join` configurations

**Example:**
```java
@QueryConfig(
    distinct = true,
    joins = {
        @Join(path = "category", type = JoinType.LEFT, fetch = true),
        @Join(path = "supplier", type = JoinType.INNER, fetch = true)
    }
)
public class ProductEntityRequest { ... }
```

### @QueryField

Field-level annotation for query field configuration.

**Attributes:**
- `path`: Entity field path (default: field name). Supports nested paths like `"category.name"`
- `operator`: Query operator (default: `EQUALS`)
- `ignoreCase`: Case-insensitive comparison for strings (default: `false`)

**Examples:**
```java
@QueryField
private Long id; // Simple equality

@QueryField(operator = QueryOperator.LIKE, ignoreCase = true)
private String name; // Case-insensitive LIKE

@QueryField(path = "category.name", operator = QueryOperator.EQUALS)
private String categoryName; // Nested path

@QueryField(operator = QueryOperator.IN)
private Set<Long> ids; // IN operator
```

### @Join

Join configuration annotation (used in `@QueryConfig`).

**Attributes:**
- `path`: Path to join (e.g., `"category"`, `"category.parent"`)
- `type`: Join type (default: `LEFT`)
- `fetch`: Whether to fetch the joined entity (default: `true`)

**Example:**
```java
@Join(path = "category", type = JoinType.LEFT, fetch = true)
```

## How to Add to a New Entity

1. **Create Entity Request Class**
```java
@QueryConfig(distinct = true)
public class YourEntityRequest extends BaseEntityRequest {
    
    @QueryField
    private Long id;
    
    @QueryField(operator = QueryOperator.LIKE)
    private String name;
    
    // Add more fields as needed...
}
```

2. **Create/Update Repository**
```java
@Component
public class YourEntityRepositoryImpl implements YourEntityRepository {
    
    private final YourEntityJpaRepository jpaRepository;
    private final DynamicSpecificationBuilder<YourEntity> specificationBuilder;
    
    public YourEntityRepositoryImpl(YourEntityJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
        this.specificationBuilder = new DynamicSpecificationBuilder<>();
    }
    
    @Override
    public Optional<List<YourEntity>> findAll(YourEntityRequest request) {
        Specification<YourEntity> specification = specificationBuilder.buildSpecification(request);
        List<YourEntity> results = jpaRepository.findAll(specification);
        return Optional.of(results);
    }
}
```

3. **Use in Service/Controller**
```java
YourEntityRequest request = new YourEntityRequest();
request.setName("search term");
List<YourEntity> results = repository.findAll(request).orElse(Collections.emptyList());
```

## Benefits

1. **No Boilerplate**: No need to write specification builders for each entity
2. **Consistent API**: Same pattern across all entities
3. **Maintainable**: Query logic is declarative and easy to understand
4. **Testable**: Easy to test with simple POJOs
5. **Extensible**: Easy to add new operators or features

## Advanced Usage

### Multiple Joins

```java
@QueryConfig(
    joins = {
        @Join(path = "category", type = JoinType.LEFT),
        @Join(path = "supplier", type = JoinType.LEFT),
        @Join(path = "category.parent", type = JoinType.LEFT) // Nested join
    }
)
public class ProductEntityRequest { ... }
```

### Complex Queries

```java
ProductEntityRequest request = new ProductEntityRequest();
request.setName("laptop");          // Product name contains "laptop"
request.setMinPrice(500.0);         // Price >= 500
request.setMaxPrice(2000.0);        // Price <= 2000
request.setCategoryName("electronics"); // Category name contains "electronics"

// This generates:
// SELECT DISTINCT p FROM Product p 
// LEFT JOIN FETCH p.category c
// WHERE p.name LIKE '%laptop%' 
//   AND p.price >= 500.0 
//   AND p.price <= 2000.0 
//   AND c.name LIKE '%electronics%'
```

## Notes

- All query conditions are combined with AND logic
- Null values in request fields are ignored
- The builder supports inheritance - fields from parent classes are also processed
- Join fetching helps avoid N+1 query problems

## Future Enhancements

Potential improvements:
- OR logic support
- Custom predicate functions
- Sorting/Pagination integration
- Query result transformation
- Caching of reflection operations

