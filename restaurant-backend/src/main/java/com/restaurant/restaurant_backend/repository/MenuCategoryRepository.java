package com.restaurant.restaurant_backend.repository;

import com.restaurant.restaurant_backend.model.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {
}