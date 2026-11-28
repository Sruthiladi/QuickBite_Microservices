package com.quickbite.restaurant_service.service;
import com.quickbite.restaurant_service.entity.MenuItem;
import com.quickbite.restaurant_service.repository.MenuItemRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuService {

    private final MenuItemRepository menuItemRepository;

    public MenuService(
            MenuItemRepository menuItemRepository) {

        this.menuItemRepository = menuItemRepository;
    }

    public MenuItem addMenuItem(MenuItem menuItem) {

        return menuItemRepository.save(menuItem);
    }

    public List<MenuItem> getMenuByRestaurant(
            Long restaurantId) {

        return menuItemRepository
                .findByRestaurantId(restaurantId);
    }

    public MenuItem updateMenuItem(
            Long id,
            MenuItem menuItem) {

        MenuItem existing =
                menuItemRepository.findById(id)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "Menu item not found"
                                )
                        );

        existing.setName(menuItem.getName());
        existing.setPrice(menuItem.getPrice());
        existing.setAvailable(menuItem.isAvailable());

        return menuItemRepository.save(existing);
    }

    public void deleteMenuItem(Long id) {

        MenuItem existing =
                menuItemRepository.findById(id)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "Menu item not found"
                                )
                        );

        menuItemRepository.delete(existing);
    }
}