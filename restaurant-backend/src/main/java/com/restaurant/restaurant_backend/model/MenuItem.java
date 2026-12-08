// MenuItem.java
package com.restaurant.restaurant_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "menu_items")
@Data @NoArgsConstructor @AllArgsConstructor
public class MenuItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long menuItemId;

    @NotBlank(message = "Item code is required")
    @Column(nullable = false, unique = true, length = 30)
    private String itemCode;

    @NotBlank(message = "Item name is required")
    @Column(nullable = false, length = 120)
    private String itemName;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private MenuCategory category;

    @NotNull @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    private String dietaryLabel;

    @Column(nullable = false)
    private String availabilityStatus = "AVAILABLE";
}