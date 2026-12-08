package com.restaurant.restaurant_backend.repository;

import com.restaurant.restaurant_backend.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
}