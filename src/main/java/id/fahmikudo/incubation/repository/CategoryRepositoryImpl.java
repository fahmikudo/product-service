package id.fahmikudo.incubation.repository;

import id.fahmikudo.incubation.common.specification.DynamicSpecificationBuilder;
import id.fahmikudo.incubation.entity.Category;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
public class CategoryRepositoryImpl implements CategoryRepository {

    private final CategoryJpaRepository categoryJpaRepository;
    private final DynamicSpecificationBuilder<Category> specificationBuilder;

    public CategoryRepositoryImpl(CategoryJpaRepository categoryJpaRepository) {
        this.categoryJpaRepository = categoryJpaRepository;
        this.specificationBuilder = new DynamicSpecificationBuilder<>();
    }

    @Override
    public void save(Category category) {
        categoryJpaRepository.save(category);
    }

    @Override
    public Optional<List<Category>> findAll(CategoryEntityRequest request) {
        Specification<Category> specification = builderSpecification(request);
        List<Category> categories = categoryJpaRepository.findAll(specification);
        if (categories.isEmpty()) {
            return Optional.of(Collections.emptyList());
        }
        return Optional.of(categories);
    }

    public Specification<Category> builderSpecification(CategoryEntityRequest request){
        return specificationBuilder.buildSpecification(request);
    }

}
