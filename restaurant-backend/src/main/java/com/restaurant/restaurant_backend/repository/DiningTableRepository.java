package com.restaurant.restaurant_backend.repository;

import com.restaurant.restaurant_backend.model.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {
}