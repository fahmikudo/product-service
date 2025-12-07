package id.fahmikudo.incubation.controller;

import id.fahmikudo.incubation.entity.Category;
import id.fahmikudo.incubation.repository.CategoryEntityRequest;
import id.fahmikudo.incubation.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;


    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<List<Category>> getCategories() {
        CategoryEntityRequest request = new CategoryEntityRequest();
        request.setIds(Collections.singleton(2L));
        List<Category> allCategories = categoryService.getAllCategories(request);
        return ResponseEntity.ok(allCategories);
    }
}
