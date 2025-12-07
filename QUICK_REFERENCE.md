# Dynamic Specification Builder - Quick Reference

## 🚀 Quick Start (3 Steps)

### Step 1: Annotate Your Request Class
```java
@QueryConfig(distinct = true, joins = {@Join(path = "relatedEntity")})
public class MyEntityRequest extends BaseEntityRequest {
    @QueryField
    private Long id;
    
    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true)
    private String name;
    
    @QueryField(path = "relatedEntity.id")
    private Long relatedId;
}
```

### Step 2: Use in Repository
```java
@Component
public class MyEntityRepositoryImpl implements MyEntityRepository {
    private final DynamicSpecificationBuilder<MyEntity> builder;
    
    public MyEntityRepositoryImpl(MyEntityJpaRepository jpaRepo) {
        this.builder = new DynamicSpecificationBuilder<>();
    }
    
    public List<MyEntity> findAll(MyEntityRequest request) {
        return jpaRepo.findAll(builder.buildSpecification(request));
    }
}
```

### Step 3: Use It!
```java
MyEntityRequest request = new MyEntityRequest();
request.setName("search");
List<MyEntity> results = repository.findAll(request);
```

---

## 📝 Annotation Cheat Sheet

### @QueryConfig (Class Level)
```java
@QueryConfig(
    distinct = true,                    // Apply DISTINCT
    joins = {
        @Join(path = "category", type = JoinType.LEFT, fetch = true),
        @Join(path = "supplier", type = JoinType.INNER)
    }
)
```

### @QueryField (Field Level)
```java
// Simple equality
@QueryField
private Long id;

// With operator
@QueryField(operator = QueryOperator.LIKE)
private String name;

// Case-insensitive
@QueryField(operator = QueryOperator.LIKE, ignoreCase = true)
private String description;

// Custom path
@QueryField(path = "category.name", operator = QueryOperator.EQUALS)
private String categoryName;

// Nested path
@QueryField(path = "category.parent.id")
private Long parentCategoryId;
```

---

## 🔧 Operators Quick Reference

| Operator | Usage | Generated SQL |
|----------|-------|---------------|
| `EQUALS` | `@QueryField` | `field = value` |
| `NOT_EQUALS` | `@QueryField(operator = NOT_EQUALS)` | `field != value` |
| `LIKE` | `@QueryField(operator = LIKE)` | `field LIKE '%value%'` |
| `LIKE_START` | `@QueryField(operator = LIKE_START)` | `field LIKE 'value%'` |
| `LIKE_END` | `@QueryField(operator = LIKE_END)` | `field LIKE '%value'` |
| `IN` | `@QueryField(operator = IN)` | `field IN (...)` |
| `NOT_IN` | `@QueryField(operator = NOT_IN)` | `field NOT IN (...)` |
| `GREATER_THAN` | `@QueryField(operator = GREATER_THAN)` | `field > value` |
| `GREATER_THAN_OR_EQUAL` | `@QueryField(operator = GREATER_THAN_OR_EQUAL)` | `field >= value` |
| `LESS_THAN` | `@QueryField(operator = LESS_THAN)` | `field < value` |
| `LESS_THAN_OR_EQUAL` | `@QueryField(operator = LESS_THAN_OR_EQUAL)` | `field <= value` |
| `IS_NULL` | `@QueryField(operator = IS_NULL)` | `field IS NULL` |
| `IS_NOT_NULL` | `@QueryField(operator = IS_NOT_NULL)` | `field IS NOT NULL` |
| `BETWEEN` | `@QueryField(operator = BETWEEN)` | `field BETWEEN x AND y` |

**Note:** For OR logic, use the `orGroup` parameter instead of the OR operator. See [OR Logic](#or-logic) section below.

---

## 🔀 OR Logic

### Using OR Groups

Combine multiple fields with OR logic using the `orGroup` parameter:

```java
@QueryField(operator = QueryOperator.LIKE, orGroup = "search")
private String name;

@QueryField(operator = QueryOperator.LIKE, orGroup = "search")
private String description;
```

**Generated SQL:**
```sql
WHERE (name LIKE '%value%' OR description LIKE '%value%')
```

### OR Logic Rules

- Fields with the **same** `orGroup` value = **OR** logic
- Fields with **different** `orGroup` values = **AND** logic
- Fields **without** `orGroup` = **AND** logic

### OR Logic Example

```java
@QueryConfig(distinct = true)
public class ProductSearchRequest {
    // OR group: name OR description
    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true, orGroup = "search")
    private String name;
    
    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true, orGroup = "search")
    private String description;
    
    // AND condition (no OR group)
    @QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
    private Double minPrice;
}

// Usage:
request.setName("laptop");
request.setDescription("laptop");
request.setMinPrice(500.0);

// SQL: WHERE (name LIKE '%laptop%' OR description LIKE '%laptop%') AND price >= 500
```

See `OR_LOGIC_GUIDE.md` for complete documentation.

---

## 💡 Common Patterns

### Pattern 1: Simple Search
```java
@QueryConfig(distinct = true)
public class UserRequest {
    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true)
    private String username;
}
```

### Pattern 2: Range Query
```java
public class ProductRequest {
    @QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
    private Double minPrice;
    
    @QueryField(operator = QueryOperator.LESS_THAN_OR_EQUAL, path = "price")
    private Double maxPrice;
}
```

### Pattern 3: Join Query
```java
@QueryConfig(joins = {@Join(path = "category", type = JoinType.LEFT, fetch = true)})
public class ProductRequest {
    @QueryField(path = "category.id")
    private Long categoryId;
    
    @QueryField(path = "category.name", operator = QueryOperator.LIKE, ignoreCase = true)
    private String categoryName;
}
```

### Pattern 4: Multiple IDs
```java
public class EntityRequest {
    @QueryField(operator = QueryOperator.IN)
    private Set<Long> ids;
}
```

### Pattern 5: Complex Search
```java
@QueryConfig(
    distinct = true,
    joins = {
        @Join(path = "category", fetch = true),
        @Join(path = "supplier", fetch = true)
    }
)
public class ProductRequest {
    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true)
    private String name;
    
    @QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
    private Double minPrice;
    
    @QueryField(path = "category.id")
    private Long categoryId;
    
    @QueryField(path = "supplier.name", operator = QueryOperator.LIKE)
    private String supplierName;
}
```

---

## 🎯 Real Examples from This Project

### Category Query
```java
CategoryEntityRequest request = new CategoryEntityRequest();
request.setName("electronics");  // LIKE '%electronics%' (case-insensitive)
request.setIds(Set.of(1L, 2L, 3L));  // id IN (1,2,3)
```

### Product Query with Join
```java
ProductEntityRequest request = new ProductEntityRequest();
request.setName("laptop");           // product.name LIKE '%laptop%'
request.setMinPrice(500.0);          // product.price >= 500
request.setMaxPrice(2000.0);         // product.price <= 2000
request.setCategoryName("electronics"); // category.name LIKE '%electronics%'
// Category is automatically joined!
```

---

## ⚡ REST API Integration

```java
@GetMapping
public ResponseEntity<List<Product>> findAll(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) Double minPrice,
        @RequestParam(required = false) Double maxPrice,
        @RequestParam(required = false) String categoryName) {
    
    ProductEntityRequest request = new ProductEntityRequest();
    request.setName(name);
    request.setMinPrice(minPrice);
    request.setMaxPrice(maxPrice);
    request.setCategoryName(categoryName);
    
    return ResponseEntity.ok(productService.findAll(request));
}
```

**Usage:**
```bash
GET /api/products?name=laptop&minPrice=500&maxPrice=2000&categoryName=electronics
```

---

## 🔍 Troubleshooting

### Q: Query not working?
**A:** Check that:
1. Field is annotated with `@QueryField`
2. Field value is not null (null values are ignored)
3. Path is correct for nested fields

### Q: Join not happening?
**A:** Check that:
1. `@QueryConfig` has `joins` defined
2. `fetch = true` if you want to avoid lazy loading
3. Relationship exists in entity class

### Q: Case-insensitive search not working?
**A:** Add `ignoreCase = true`:
```java
@QueryField(operator = QueryOperator.LIKE, ignoreCase = true)
```

---

## 📚 Documentation Files

- **DYNAMIC_SPECIFICATION_PATTERN.md** - Complete documentation
- **IMPLEMENTATION_SUMMARY.md** - Implementation overview
- **FILE_STRUCTURE.md** - Project structure
- **DynamicSpecificationUsageExamples.java** - 12 code examples

---

## ✅ Checklist for New Entity

- [ ] Create entity class with relationships
- [ ] Create `EntityRequest` with `@QueryConfig` and `@QueryField`
- [ ] Create JPA repository interface
- [ ] Create repository implementation with `DynamicSpecificationBuilder`
- [ ] Test with simple query
- [ ] Add to service layer
- [ ] Expose via REST API (optional)

---

## 🎉 That's It!

You now have a powerful, reusable query builder that works with ANY entity!

**Remember:** All conditions are combined with AND logic. Null fields are ignored.

Happy coding! 🚀

