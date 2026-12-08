package com.restaurant.restaurant_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "menu_categories")
@Data @NoArgsConstructor @AllArgsConstructor
public class MenuCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long categoryId;

    @NotBlank(message = "Category name is required")
    @Column(nullable = false, unique = true, length = 100)
    private String categoryName;

    private String description;

    @Column(nullable = false)
    private Boolean active = true;
}