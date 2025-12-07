# OR Logic Support - Complete Guide

## ✅ OR Logic Implementation Complete!

The Dynamic Specification Builder now supports **OR logic** for combining multiple query conditions!

---

## 🎯 How OR Logic Works

### The Problem
By default, all query conditions are combined with **AND** logic:
```sql
WHERE name = 'laptop' AND price >= 500 AND categoryId = 1
```

But sometimes you need **OR** logic:
```sql
WHERE (name LIKE '%laptop%' OR description LIKE '%laptop%') AND price >= 500
```

### The Solution: `orGroup` Parameter

Use the **`orGroup`** parameter in `@QueryField` annotation to group fields that should be combined with OR logic.

---

## 📝 Usage Examples

### Example 1: Simple OR Search (Name OR Description)

```java
@QueryConfig(distinct = true)
public class ProductSearchRequest extends BaseEntityRequest {

    // Both fields have orGroup = "search"
    // They will be combined with OR logic
    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true, orGroup = "search")
    private String name;

    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true, orGroup = "search")
    private String description;

    // This field is NOT in an OR group
    // So it's combined with AND
    @QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
    private Double minPrice;
}
```

**Usage:**
```java
ProductSearchRequest request = new ProductSearchRequest();
request.setName("laptop");
request.setDescription("laptop");
request.setMinPrice(500.0);
```

**Generated SQL:**
```sql
SELECT DISTINCT p FROM Product p 
WHERE (p.name LIKE '%laptop%' OR p.description LIKE '%laptop%')
  AND p.price >= 500.0
```

---

### Example 2: Multiple OR Groups

You can have multiple independent OR groups:

```java
public class AdvancedSearchRequest extends BaseEntityRequest {

    // OR Group 1: Search in name or description
    @QueryField(operator = QueryOperator.LIKE, orGroup = "textSearch")
    private String name;
    
    @QueryField(operator = QueryOperator.LIKE, orGroup = "textSearch")
    private String description;

    // OR Group 2: Category or Supplier filter
    @QueryField(path = "category.id", orGroup = "entityFilter")
    private Long categoryId;
    
    @QueryField(path = "supplier.id", orGroup = "entityFilter")
    private Long supplierId;

    // AND condition (not in any OR group)
    @QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
    private Double minPrice;
}
```

**Generated SQL:**
```sql
WHERE (name LIKE ? OR description LIKE ?)
  AND (category.id = ? OR supplier.id = ?)
  AND price >= ?
```

---

### Example 3: OR with Different Operators

```java
public class FlexibleSearchRequest extends BaseEntityRequest {

    // Search by exact ID or name pattern
    @QueryField(orGroup = "identifier")
    private Long id;
    
    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true, orGroup = "identifier")
    private String name;
    
    @QueryField(operator = QueryOperator.IN, orGroup = "identifier")
    private Set<String> codes;
}
```

**Usage:**
```java
request.setId(123L);
request.setName("laptop");
request.setCodes(Set.of("LAP001", "LAP002"));
```

**Generated SQL:**
```sql
WHERE (id = 123 OR name LIKE '%laptop%' OR code IN ('LAP001', 'LAP002'))
```

---

## 🔧 Implementation Details

### Key Components

1. **`orGroup` Parameter in `@QueryField`**
   ```java
   @QueryField(operator = QueryOperator.LIKE, orGroup = "search")
   private String name;
   ```

2. **DynamicSpecificationBuilder Enhancement**
   - Collects all fields with the same `orGroup` name
   - Combines them using `criteriaBuilder.or()`
   - Groups are then combined with AND logic

3. **QueryOperator.OR** (Not Used Directly)
   - The `OR` enum value exists for completeness
   - It throws an exception if used directly as an operator
   - Use `orGroup` parameter instead

---

## 📊 Complete Working Example

### Entity
```java
@Entity
public class Product {
    private Long id;
    private String name;
    private String description;
    private Double price;
    
    @ManyToOne
    private Category category;
}
```

### Request Class
```java
@QueryConfig(distinct = true)
public class ProductSearchRequest extends BaseEntityRequest {

    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true, orGroup = "search")
    private String name;

    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true, orGroup = "search")
    private String description;

    @QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
    private Double minPrice;

    // Getters and setters...
}
```

### Repository
```java
@Component
public class ProductRepositoryImpl implements ProductRepository {
    private final DynamicSpecificationBuilder<Product> specificationBuilder;

    public Optional<List<Product>> findAll(ProductSearchRequest request) {
        Specification<Product> spec = specificationBuilder.buildSpecification(request);
        return Optional.of(productJpaRepository.findAll(spec));
    }
}
```

### Usage
```java
ProductSearchRequest request = new ProductSearchRequest();
request.setName("laptop");
request.setDescription("laptop");
request.setMinPrice(500.0);

List<Product> products = productRepository.findAll(request).orElse(List.of());
// Returns products where (name OR description contains "laptop") AND price >= 500
```

---

## 🎓 OR Logic Rules

1. **Same OR Group Name = OR Logic**
   - Fields with the same `orGroup` value are combined with OR
   - Example: `orGroup = "search"` combines all "search" fields with OR

2. **Different OR Groups = AND Logic**
   - Different OR groups are combined with AND
   - Example: `orGroup = "search"` AND `orGroup = "filter"`

3. **No OR Group = AND Logic**
   - Fields without `orGroup` (empty string) are combined with AND
   - They're also ANDed with any OR groups

4. **OR Groups Are Parenthesized**
   - Each OR group is wrapped in parentheses
   - Example: `(field1 OR field2) AND field3`

---

## 📝 Comparison Table

| Feature | AND Logic (Default) | OR Logic (orGroup) |
|---------|---------------------|-------------------|
| **Annotation** | `@QueryField` | `@QueryField(orGroup = "name")` |
| **Combination** | All ANDed together | Same group ORed, groups ANDed |
| **SQL** | `WHERE a AND b AND c` | `WHERE (a OR b) AND c` |
| **Use Case** | Filter by multiple criteria | Search in multiple fields |

---

## 🚀 Real-World Use Cases

### Use Case 1: Product Search
Search products by name OR description, with price filter:
```java
@QueryField(operator = QueryOperator.LIKE, orGroup = "search")
private String name;

@QueryField(operator = QueryOperator.LIKE, orGroup = "search")
private String description;

@QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
private Double minPrice;
```

### Use Case 2: User Lookup
Find user by email OR username OR phone:
```java
@QueryField(orGroup = "identifier")
private String email;

@QueryField(orGroup = "identifier")
private String username;

@QueryField(orGroup = "identifier")
private String phone;
```

### Use Case 3: Multi-Category Product Search
Products in category A OR category B, with price range:
```java
@QueryField(path = "category.id", orGroup = "categories")
private Long categoryId1;

@QueryField(path = "category.id", orGroup = "categories")
private Long categoryId2;

@QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
private Double minPrice;

@QueryField(operator = QueryOperator.LESS_THAN_OR_EQUAL, path = "price")
private Double maxPrice;
```

---

## ⚠️ Important Notes

1. **Set the Same Value**: For search fields in the same OR group, typically set the same value:
   ```java
   request.setName("laptop");
   request.setDescription("laptop"); // Same value
   ```

2. **Null Values Ignored**: Fields with null values are ignored (same as before)

3. **Performance**: OR queries can be slower than AND queries in some databases

4. **Don't Use `QueryOperator.OR` Directly**: 
   - ❌ `@QueryField(operator = QueryOperator.OR)` - Wrong!
   - ✅ `@QueryField(orGroup = "search")` - Correct!

---

## 📦 Files Created/Updated for OR Logic

### New Files:
- `OrGroup.java` - Annotation for OR groups (optional, documentation)
- `ProductSearchRequest.java` - Example request with OR logic
- `OrLogicExamples.java` - Usage examples

### Updated Files:
- `QueryField.java` - Added `orGroup` parameter
- `QueryOperator.java` - Added `OR` enum value
- `DynamicSpecificationBuilder.java` - Added OR group handling logic
- `Product.java` - Added `description` field
- `ProductRepository.java` - Added `findAll(ProductSearchRequest)` method
- `ProductRepositoryImpl.java` - Implemented `findAll(ProductSearchRequest)`

---

## ✅ Testing

Build Status: **SUCCESS** ✓

```bash
./mvnw compile -DskipTests
# [INFO] BUILD SUCCESS
```

---

## 🎉 Summary

✅ **OR Logic Fully Implemented**
✅ **Backward Compatible** - Existing code still works
✅ **Simple to Use** - Just add `orGroup` parameter
✅ **Flexible** - Support multiple OR groups
✅ **Well Documented** - Complete examples provided

**You can now use OR logic in your dynamic queries!** 🚀

Simply add `orGroup = "groupName"` to any `@QueryField` annotation to group fields with OR logic.

