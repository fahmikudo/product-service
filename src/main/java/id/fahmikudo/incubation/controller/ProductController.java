package id.fahmikudo.incubation.controller;

import id.fahmikudo.incubation.entity.Product;
import id.fahmikudo.incubation.repository.ProductEntityRequest;
import id.fahmikudo.incubation.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Product Controller demonstrating the dynamic specification pattern
 *
 * Example requests:
 * - GET /api/products?name=laptop&minPrice=500&maxPrice=2000
 * - GET /api/products?categoryName=electronics
 * - GET /api/products?categoryId=1&minPrice=100
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<Void> create(@RequestBody Product product) {
        productService.save(product);
        return ResponseEntity.ok().build();
    }

    /**
     * Find products with dynamic filtering
     * All parameters are optional and combined with AND logic
     *
     * @param id Exact product ID
     * @param name Product name (LIKE search, case-insensitive)
     * @param minPrice Minimum price (>=)
     * @param maxPrice Maximum price (<=)
     * @param categoryId Exact category ID
     * @param categoryName Category name (LIKE search, case-insensitive)
     * @return List of matching products with their categories (joined)
     */
    @GetMapping
    public ResponseEntity<List<Product>> findAll(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String categoryName
    ) {
        ProductEntityRequest request = new ProductEntityRequest();
        request.setId(id);
        request.setName(name);
        request.setMinPrice(minPrice);
        request.setMaxPrice(maxPrice);
        request.setCategoryId(categoryId);
        request.setCategoryName(categoryName);

        List<Product> products = productService.findAll(request);
        return ResponseEntity.ok(products);
    }
}

