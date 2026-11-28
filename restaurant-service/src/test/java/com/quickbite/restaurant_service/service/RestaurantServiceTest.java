
package com.quickbite.restaurant_service.service;

import com.quickbite.restaurant_service.entity.Restaurant;
import com.quickbite.restaurant_service.repository.RestaurantRepository;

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
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant(
                "Spice Garden",
                "Vijayawada"
        );
    }

    // Test 1: Add restaurant
    @Test
    void testAddRestaurant() {

        when(restaurantRepository.save(restaurant))
                .thenReturn(restaurant);

        Restaurant result =
                restaurantService.addRestaurant(restaurant);

        assertEquals("Spice Garden", result.getName());
        assertEquals("Vijayawada", result.getLocation());

        verify(restaurantRepository).save(restaurant);
    }

    // Test 2: Get all restaurants
    @Test
    void testGetAllRestaurants() {

        List<Restaurant> restaurants = Arrays.asList(
                restaurant,
                new Restaurant("Food Hub", "Hyderabad")
        );

        when(restaurantRepository.findAll())
                .thenReturn(restaurants);

        List<Restaurant> result =
                restaurantService.getAllRestaurants();

        assertEquals(2, result.size());
        assertEquals("Spice Garden", result.get(0).getName());

        verify(restaurantRepository).findAll();
    }

    // Test 3: Get restaurant by ID
    @Test
    void testGetRestaurantById() {

        when(restaurantRepository.findById(1L))
                .thenReturn(Optional.of(restaurant));

        Restaurant result =
                restaurantService.getRestaurantById(1L);

        assertEquals("Spice Garden", result.getName());

        verify(restaurantRepository).findById(1L);
    }

    // Test 4: Restaurant not found
    @Test
    void testGetRestaurantByIdNotFound() {

        when(restaurantRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> restaurantService.getRestaurantById(99L)
        );

        assertEquals("Restaurant not found", exception.getMessage());
    }

    // Test 5: Update restaurant
    @Test
    void testUpdateRestaurant() {

        when(restaurantRepository.findById(1L))
                .thenReturn(Optional.of(restaurant));

        Restaurant updatedRestaurant =
                new Restaurant("New Spice Garden", "Chennai");

        when(restaurantRepository.save(restaurant))
                .thenReturn(restaurant);

        Restaurant result = restaurantService.updateRestaurant(
                1L,
                updatedRestaurant
        );

        assertEquals("New Spice Garden", result.getName());
        assertEquals("Chennai", result.getLocation());

        verify(restaurantRepository).save(restaurant);
    }

    // Test 6: Delete restaurant
    @Test
    void testDeleteRestaurant() {

        when(restaurantRepository.findById(1L))
                .thenReturn(Optional.of(restaurant));

        restaurantService.deleteRestaurant(1L);

        verify(restaurantRepository).delete(restaurant);
    }
}
