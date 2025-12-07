package id.fahmikudo.incubation.repository;

import id.fahmikudo.incubation.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    void save(Category category);
    Optional<List<Category>> findAll(CategoryEntityRequest request);
}
