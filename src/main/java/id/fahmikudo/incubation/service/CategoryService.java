package id.fahmikudo.incubation.service;

import id.fahmikudo.incubation.entity.Category;
import id.fahmikudo.incubation.repository.CategoryEntityRequest;
import id.fahmikudo.incubation.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;


    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories(CategoryEntityRequest request) {

        Optional<List<Category>> categories = categoryRepository.findAll(request);
        if (categories.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found");
        }


        return categories.get();
    }

}
