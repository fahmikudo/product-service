package id.fahmikudo.incubation.repository;

import id.fahmikudo.incubation.entity.Product;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    void save(Product product);

    Optional<List<Product>> findAll(ProductEntityRequest request);

    Optional<List<Product>> findAll(ProductSearchRequest request);

    Page<Product> findAllWithPagination(ProductSearchRequest request);
}

