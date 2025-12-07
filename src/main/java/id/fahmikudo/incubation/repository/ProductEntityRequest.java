package id.fahmikudo.incubation.repository;

import id.fahmikudo.incubation.common.BaseEntityRequest;
import id.fahmikudo.incubation.common.specification.Join;
import id.fahmikudo.incubation.common.specification.JoinType;
import id.fahmikudo.incubation.common.specification.QueryConfig;
import id.fahmikudo.incubation.common.specification.QueryField;
import id.fahmikudo.incubation.common.specification.QueryOperator;

import java.util.Set;

/**
 * Request object for Product queries with Category join example
 * This demonstrates how to use the dynamic specification builder with joins
 */
@QueryConfig(
    distinct = true,
    joins = {
        @Join(path = "category", type = JoinType.LEFT, fetch = true)
    }
)
public class ProductEntityRequest extends BaseEntityRequest {

    @QueryField
    private Long id;

    @QueryField(operator = QueryOperator.IN)
    private Set<Long> ids;

    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true)
    private String name;

    @QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
    private Double minPrice;

    @QueryField(operator = QueryOperator.LESS_THAN_OR_EQUAL, path = "price")
    private Double maxPrice;

    // Query by category ID
    @QueryField(path = "category.id")
    private Long categoryId;

    // Query by category name (demonstrates nested path)
    @QueryField(path = "category.name", operator = QueryOperator.LIKE, ignoreCase = true)
    private String categoryName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Set<Long> getIds() {
        return ids;
    }

    public void setIds(Set<Long> ids) {
        this.ids = ids;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(Double minPrice) {
        this.minPrice = minPrice;
    }

    public Double getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(Double maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}

