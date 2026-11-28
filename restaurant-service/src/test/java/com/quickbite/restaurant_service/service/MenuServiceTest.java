
package com.quickbite.restaurant_service.service;

import com.quickbite.restaurant_service.entity.MenuItem;
import com.quickbite.restaurant_service.repository.MenuItemRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @InjectMocks
    private MenuService menuService;

    private MenuItem menuItem;

    @BeforeEach
    void setUp() {

        menuItem = new MenuItem();

        menuItem.setRestaurantId(1L);
        menuItem.setName("Chicken Biryani");
        menuItem.setPrice(250.0);
        menuItem.setAvailable(true);
    }

    // Test 1: Add menu item
    @Test
    void testAddMenuItem() {

        when(menuItemRepository.save(menuItem))
                .thenReturn(menuItem);

        MenuItem result =
                menuService.addMenuItem(menuItem);

        assertEquals("Chicken Biryani", result.getName());
        assertEquals(250.0, result.getPrice());
        assertTrue(result.isAvailable());

        verify(menuItemRepository).save(menuItem);
    }

    // Test 2: Get menu by restaurant ID
    @Test
    void testGetMenuByRestaurant() {

        List<MenuItem> items = Arrays.asList(
                menuItem,
                createMenuItem("Veg Biryani", 180.0)
        );

        when(menuItemRepository.findByRestaurantId(1L))
                .thenReturn(items);

        List<MenuItem> result =
                menuService.getMenuByRestaurant(1L);

        assertEquals(2, result.size());
        assertEquals("Chicken Biryani", result.get(0).getName());

        verify(menuItemRepository).findByRestaurantId(1L);
    }

    // Test 3: Get empty menu
    @Test
    void testGetEmptyMenu() {

        when(menuItemRepository.findByRestaurantId(99L))
                .thenReturn(List.of());

        List<MenuItem> result =
                menuService.getMenuByRestaurant(99L);

        assertTrue(result.isEmpty());
    }

    // Test 4: Update menu item
    @Test
    void testUpdateMenuItem() {

        when(menuItemRepository.findById(1L))
                .thenReturn(Optional.of(menuItem));

        MenuItem updatedItem =
                createMenuItem("Special Chicken Biryani", 300.0);

        updatedItem.setAvailable(false);

        when(menuItemRepository.save(menuItem))
                .thenReturn(menuItem);

        MenuItem result =
                menuService.updateMenuItem(1L, updatedItem);

        assertEquals("Special Chicken Biryani", result.getName());
        assertEquals(300.0, result.getPrice());
        assertFalse(result.isAvailable());

        verify(menuItemRepository).save(menuItem);
    }

    // Test 5: Update menu item that does not exist
    @Test
    void testUpdateMenuItemNotFound() {

        when(menuItemRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> menuService.updateMenuItem(
                        99L,
                        menuItem
                )
        );

        assertEquals("Menu item not found", exception.getMessage());
    }

    // Test 6: Delete menu item
    @Test
    void testDeleteMenuItem() {

        when(menuItemRepository.findById(1L))
                .thenReturn(Optional.of(menuItem));

        menuService.deleteMenuItem(1L);

        verify(menuItemRepository).delete(menuItem);
    }

    // Helper method
    private MenuItem createMenuItem(String name, double price) {

        MenuItem item = new MenuItem();

        item.setRestaurantId(1L);
        item.setName(name);
        item.setPrice(price);
        item.setAvailable(true);

        return item;
    }
}
