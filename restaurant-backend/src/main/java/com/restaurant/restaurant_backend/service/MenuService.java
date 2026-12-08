package com.restaurant.restaurant_backend.service;

import com.restaurant.restaurant_backend.exception.*;
import com.restaurant.restaurant_backend.model.*;
import com.restaurant.restaurant_backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuService {
    private final MenuCategoryRepository categoryRepo;
    private final MenuItemRepository itemRepo;

    // Categories
    public List<MenuCategory> getAllCategories() {
        return categoryRepo.findAll();
    }

    public MenuCategory getCategoryById(Long id) {
        return categoryRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    public MenuCategory createCategory(MenuCategory cat) {
        return categoryRepo.save(cat);
    }

    public MenuCategory updateCategory(Long id, MenuCategory req) {
        MenuCategory existing = getCategoryById(id);
        existing.setCategoryName(req.getCategoryName());
        existing.setDescription(req.getDescription());
        existing.setActive(req.getActive());
        return categoryRepo.save(existing);
    }

    public void deleteCategory(Long id) {
        MenuCategory existing = getCategoryById(id);
        boolean hasItems = itemRepo.findAll().stream().anyMatch(i -> i.getCategory().getCategoryId().equals(id));
        if (hasItems)
            throw new BusinessRuleException("Cannot delete category with existing menu items. Deactivate it instead.");
        categoryRepo.delete(existing);
    }

    // Menu Items
    public List<MenuItem> getAllItems() {
        return itemRepo.findAll();
    }

    public MenuItem getItemById(Long id) {
        return itemRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + id));
    }

    public MenuItem createItem(MenuItem item) {
        MenuCategory cat = getCategoryById(item.getCategory().getCategoryId());
        item.setCategory(cat);
        return itemRepo.save(item);
    }

    public MenuItem updateItem(Long id, MenuItem req) {
        MenuItem existing = getItemById(id);
        MenuCategory cat = getCategoryById(req.getCategory().getCategoryId());
        existing.setItemCode(req.getItemCode());
        existing.setItemName(req.getItemName());
        existing.setCategory(cat);
        existing.setPrice(req.getPrice());
        existing.setDietaryLabel(req.getDietaryLabel());
        existing.setAvailabilityStatus(req.getAvailabilityStatus());
        return itemRepo.save(existing);
    }

    public void deleteItem(Long id) {
        itemRepo.delete(getItemById(id));
    }
}