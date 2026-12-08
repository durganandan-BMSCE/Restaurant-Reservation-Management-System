// DiningTable.java
package com.restaurant.restaurant_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "dining_tables")
@Data @NoArgsConstructor @AllArgsConstructor
public class DiningTable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long tableId;

    @NotBlank(message = "Table number is required")
    @Column(nullable = false, unique = true, length = 20)
    private String tableNumber;

    @NotNull @Min(value = 1, message = "Capacity must be at least 1")
    @Column(nullable = false)
    private Integer seatingCapacity;

    @NotBlank(message = "Section name is required")
    @Column(nullable = false, length = 60)
    private String sectionName;

    @Column(nullable = false)
    private String tableStatus = "AVAILABLE";
}