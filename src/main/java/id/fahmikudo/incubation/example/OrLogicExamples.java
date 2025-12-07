package id.fahmikudo.incubation.example;

import id.fahmikudo.incubation.entity.Product;
import id.fahmikudo.incubation.repository.ProductRepository;
import id.fahmikudo.incubation.repository.ProductSearchRequest;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Examples demonstrating OR logic with the Dynamic Specification Builder
 */
@Component
public class OrLogicExamples {

    private final ProductRepository productRepository;

    public OrLogicExamples(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Example 1: Simple OR search
     * Search products where name OR description contains the search term
     */
    public List<Product> searchByNameOrDescription(String searchTerm) {
        ProductSearchRequest request = new ProductSearchRequest();
        request.setName(searchTerm);
        request.setDescription(searchTerm);

        // Generates: WHERE (name LIKE '%searchTerm%' OR description LIKE '%searchTerm%')

        return productRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 2: OR search with additional AND filter
     * Search products where (name OR description contains search term) AND price >= minPrice
     */
    public List<Product> searchWithPriceFilter(String searchTerm, Double minPrice) {
        ProductSearchRequest request = new ProductSearchRequest();
        request.setName(searchTerm);
        request.setDescription(searchTerm);
        request.setMinPrice(minPrice);

        // Generates: WHERE (name LIKE '%searchTerm%' OR description LIKE '%searchTerm%')
        //                  AND price >= minPrice

        return productRepository.findAll(request).orElse(List.of());
    }

    /**
     * Example 3: Search by name OR description only (no price filter)
     */
    public List<Product> flexibleSearch(String searchTerm) {
        ProductSearchRequest request = new ProductSearchRequest();
        // Set the same value for both OR fields
        request.setName(searchTerm);
        request.setDescription(searchTerm);

        return productRepository.findAll(request).orElse(List.of());
    }
}

