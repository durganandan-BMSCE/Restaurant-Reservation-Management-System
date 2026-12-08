// MenuCategoryController.java
package com.restaurant.restaurant_backend.controller;

import com.restaurant.restaurant_backend.model.MenuCategory;
import com.restaurant.restaurant_backend.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/menu-categories")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class MenuCategoryController {
    private final MenuService service;

    @GetMapping
    public List<MenuCategory> getAll() {
        return service.getAllCategories();
    }

    @GetMapping("/{id}")
    public MenuCategory getById(@PathVariable Long id) {
        return service.getCategoryById(id);
    }

    @PostMapping
    public ResponseEntity<MenuCategory> create(@Valid @RequestBody MenuCategory cat) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createCategory(cat));
    }

    @PutMapping("/{id}")
    public MenuCategory update(@PathVariable Long id, @Valid @RequestBody MenuCategory cat) {
        return service.updateCategory(id, cat);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}