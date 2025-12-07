package id.fahmikudo.incubation.example;

import id.fahmikudo.incubation.entity.Category;
import id.fahmikudo.incubation.entity.Product;
import id.fahmikudo.incubation.repository.CategoryEntityRequest;
import id.fahmikudo.incubation.repository.CategoryRepository;
import id.fahmikudo.incubation.repository.ProductEntityRequest;
import id.fahmikudo.incubation.repository.ProductRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Example usage of the Dynamic Specification Builder pattern
 * This demonstrates various query scenarios with Category and Product entities
 */
@Component
public class DynamicSpecificationUsageExamples {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DynamicSpecificationUsageExamples(
            CategoryRepository categoryRepository,
            ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    /**
     * Example 1: Simple query - Find category by ID
     */
    public List<Category> findCategoryById(Long id) {
        CategoryEntityRequest request = new CategoryEntityRequest();
        request.setId(id);

        return categoryRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 2: IN operator - Find categories by multiple IDs
     */
    public List<Category> findCategoriesByIds(Set<Long> ids) {
        CategoryEntityRequest request = new CategoryEntityRequest();
        request.setIds(ids);

        return categoryRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 3: LIKE operator - Find categories by name (case-insensitive)
     */
    public List<Category> searchCategoriesByName(String searchTerm) {
        CategoryEntityRequest request = new CategoryEntityRequest();
        request.setName(searchTerm); // Will search: name LIKE '%searchTerm%' (case-insensitive)

        return categoryRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 4: Combined filters - Category by ID and name
     */
    public List<Category> findCategoryByIdAndName(Long id, String name) {
        CategoryEntityRequest request = new CategoryEntityRequest();
        request.setId(id);
        request.setName(name);
        // Both conditions are combined with AND

        return categoryRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 5: Simple product query by name
     */
    public List<Product> searchProductsByName(String name) {
        ProductEntityRequest request = new ProductEntityRequest();
        request.setName(name);
        // Automatically joins with Category (defined in @QueryConfig)

        return productRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 6: Price range query (GREATER_THAN_OR_EQUAL and LESS_THAN_OR_EQUAL)
     */
    public List<Product> findProductsByPriceRange(Double minPrice, Double maxPrice) {
        ProductEntityRequest request = new ProductEntityRequest();
        request.setMinPrice(minPrice);  // price >= minPrice
        request.setMaxPrice(maxPrice);  // price <= maxPrice

        return productRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 7: Query with join - Find products by category ID
     * Demonstrates querying nested entity fields
     */
    public List<Product> findProductsByCategoryId(Long categoryId) {
        ProductEntityRequest request = new ProductEntityRequest();
        request.setCategoryId(categoryId); // Queries: category.id = categoryId
        // Category is automatically joined and fetched

        return productRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 8: Query with join - Find products by category name
     * Demonstrates LIKE operator on nested field
     */
    public List<Product> searchProductsByCategoryName(String categoryName) {
        ProductEntityRequest request = new ProductEntityRequest();
        request.setCategoryName(categoryName); // Queries: category.name LIKE '%categoryName%'

        return productRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 9: Complex query combining multiple filters
     * Find products by name, price range, and category
     */
    public List<Product> complexProductSearch(
            String productName,
            Double minPrice,
            Double maxPrice,
            String categoryName) {

        ProductEntityRequest request = new ProductEntityRequest();
        request.setName(productName);
        request.setMinPrice(minPrice);
        request.setMaxPrice(maxPrice);
        request.setCategoryName(categoryName);

        // Generated SQL (approximate):
        // SELECT DISTINCT p FROM Product p
        // LEFT JOIN FETCH p.category c
        // WHERE p.name LIKE '%productName%'
        //   AND p.price >= minPrice
        //   AND p.price <= maxPrice
        //   AND c.name LIKE '%categoryName%'

        return productRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 10: Search for expensive electronics
     */
    public List<Product> findExpensiveElectronics() {
        ProductEntityRequest request = new ProductEntityRequest();
        request.setMinPrice(1000.0);
        request.setCategoryName("electronics");

        return productRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 11: Find all products in specific categories with price filter
     */
    public List<Product> findAffordableProductsInCategory(Long categoryId, Double maxPrice) {
        ProductEntityRequest request = new ProductEntityRequest();
        request.setCategoryId(categoryId);
        request.setMaxPrice(maxPrice);

        return productRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 12: Find products by multiple IDs
     */
    public List<Product> findProductsByIds(Set<Long> ids) {
        ProductEntityRequest request = new ProductEntityRequest();
        request.setIds(ids); // Uses IN operator

        return productRepository.findAll(request).orElse(List.of());
    }
}

