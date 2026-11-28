package com.quickbite.restaurant_service.controller;

import com.quickbite.restaurant_service.entity.MenuItem;
import com.quickbite.restaurant_service.service.MenuService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/menus")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @PostMapping
    public MenuItem addMenuItem(
            @RequestBody MenuItem menuItem) {

        return menuService.addMenuItem(menuItem);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public List<MenuItem> getMenu(
            @PathVariable Long restaurantId) {

        return menuService.getMenuByRestaurant(
                restaurantId
        );
    }

    @PutMapping("/{id}")
    public MenuItem updateMenuItem(
            @PathVariable Long id,
            @RequestBody MenuItem menuItem) {

        return menuService.updateMenuItem(
                id,
                menuItem
        );
    }

    @DeleteMapping("/{id}")
    public String deleteMenuItem(
            @PathVariable Long id) {

        menuService.deleteMenuItem(id);

        return "Menu item deleted successfully";
    }
}