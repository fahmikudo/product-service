package id.fahmikudo.incubation.repository;

import id.fahmikudo.incubation.common.specification.DynamicSpecificationBuilder;
import id.fahmikudo.incubation.entity.Product;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Product repository implementation demonstrating the reusable pattern
 * with dynamic specification builder and Category join
 */
@Component
public class ProductRepositoryImpl implements ProductRepository {

    private final ProductJpaRepository productJpaRepository;
    private final DynamicSpecificationBuilder<Product> specificationBuilder;

    public ProductRepositoryImpl(ProductJpaRepository productJpaRepository) {
        this.productJpaRepository = productJpaRepository;
        this.specificationBuilder = new DynamicSpecificationBuilder<>();
    }

    @Override
    public void save(Product product) {
        productJpaRepository.save(product);
    }

    @Override
    public Optional<List<Product>> findAll(ProductEntityRequest request) {
        Specification<Product> specification = builderSpecification(request);
        List<Product> products = productJpaRepository.findAll(specification);
        if (products.isEmpty()) {
            return Optional.of(Collections.emptyList());
        }
        return Optional.of(products);
    }

    @Override
    public Optional<List<Product>> findAll(ProductSearchRequest request) {
        Specification<Product> specification = buildSearchSpecification(request);
        List<Product> products = productJpaRepository.findAll(specification);
        if (products.isEmpty()) {
            return Optional.of(Collections.emptyList());
        }
        return Optional.of(products);
    }

    @Override
    public Page<Product> findAllWithPagination(ProductSearchRequest request) {
        Specification<Product> specification = buildSearchSpecification(request);
        Sort sort = buildSort(request.getSortBy(), request.getSortDirection());
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);
        Page<Product> data = productJpaRepository.findAll(specification, pageable);
        if (!data.hasContent()) {
            return Page.empty();
        }
        return new PageImpl<>(data.getContent(), pageable, data.getTotalElements());
    }

    /**
     * Build specification using the dynamic specification builder
     * This method is reusable for any entity - just change the types!
     */
    public Specification<Product> builderSpecification(ProductEntityRequest request) {
        return specificationBuilder.buildSpecification(request);
    }

    /**
     * Build specification for ProductSearchRequest with OR logic
     */
    public Specification<Product> buildSearchSpecification(ProductSearchRequest request) {
        return specificationBuilder.buildSpecification(request);
    }

    private Sort buildSort(List<String> sortFields, List<String> sortDirections) {
        if (sortFields == null || sortFields.isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }

        List<Sort.Order> orders = new ArrayList<>();
        for (int i = 0; i < sortFields.size(); i++) {
            Sort.Direction direction = (sortDirections != null && i < sortDirections.size()
                    && "ASC".equalsIgnoreCase(sortDirections.get(i)))
                    ? Sort.Direction.ASC
                    : Sort.Direction.DESC;
            orders.add(new Sort.Order(direction, sortFields.get(i)));
        }
        return Sort.by(orders);
    }

}

