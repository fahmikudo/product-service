package id.fahmikudo.incubation.service;
import id.fahmikudo.incubation.entity.Product;
import id.fahmikudo.incubation.repository.ProductEntityRequest;
import id.fahmikudo.incubation.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;
@Service
public class ProductService {
    private final ProductRepository productRepository;
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    public void save(Product product) {
        productRepository.save(product);
    }
    public List<Product> findAll(ProductEntityRequest request) {
        return productRepository.findAll(request).orElse(Collections.emptyList());
    }
}
