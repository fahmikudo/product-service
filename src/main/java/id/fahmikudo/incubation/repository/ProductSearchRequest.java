package id.fahmikudo.incubation.repository;

import id.fahmikudo.incubation.common.BaseEntityRequest;
import id.fahmikudo.incubation.common.specification.QueryConfig;
import id.fahmikudo.incubation.common.specification.QueryField;
import id.fahmikudo.incubation.common.specification.QueryOperator;

import java.util.List;

/**
 * Example request demonstrating OR logic
 * This searches for products where name OR description contains the search term
 */
@QueryConfig(distinct = true)
public class ProductSearchRequest extends BaseEntityRequest {

    // These two fields are in the same OR group "search"
    // They will be combined with OR: (name LIKE '%searchTerm%' OR description LIKE '%searchTerm%')
    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true, orGroup = "search")
    private String name;

    @QueryField(operator = QueryOperator.LIKE, ignoreCase = true, orGroup = "search")
    private String description;

    // This field is not in an OR group, so it's combined with AND
    @QueryField(operator = QueryOperator.GREATER_THAN_OR_EQUAL)
    private Double minPrice;

    private boolean isPaginated;

    private int page;

    private int size;

    private List<String> sortDirection;

    private List<String> sortBy;

    // Generated query:
    // SELECT p FROM Product p
    // WHERE (p.name LIKE '%searchTerm%' OR p.description LIKE '%searchTerm%')
    //   AND p.price >= minPrice

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(Double minPrice) {
        this.minPrice = minPrice;
    }

    public boolean isPaginated() {
        return isPaginated;
    }

    public void setPaginated(boolean paginated) {
        isPaginated = paginated;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public List<String> getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(List<String> sortDirection) {
        this.sortDirection = sortDirection;
    }

    public List<String> getSortBy() {
        return sortBy;
    }

    public void setSortBy(List<String> sortBy) {
        this.sortBy = sortBy;
    }
}

