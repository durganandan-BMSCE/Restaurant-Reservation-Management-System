// DiningTableController.java
package com.restaurant.restaurant_backend.controller;

import com.restaurant.restaurant_backend.model.DiningTable;
import com.restaurant.restaurant_backend.service.DiningTableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/dining-tables")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class DiningTableController {
    private final DiningTableService service;

    @GetMapping
    public List<DiningTable> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public DiningTable getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<DiningTable> create(@Valid @RequestBody DiningTable table) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(table));
    }

    @PutMapping("/{id}")
    public DiningTable update(@PathVariable Long id, @Valid @RequestBody DiningTable table) {
        return service.update(id, table);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}