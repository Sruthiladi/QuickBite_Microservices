package com.quickbite.restaurant_service.service;

import com.quickbite.restaurant_service.entity.Restaurant;
import com.quickbite.restaurant_service.repository.RestaurantRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(
            RestaurantRepository restaurantRepository) {

        this.restaurantRepository = restaurantRepository;
    }

    public Restaurant addRestaurant(Restaurant restaurant) {

        return restaurantRepository.save(restaurant);
    }

    public List<Restaurant> getAllRestaurants() {

        return restaurantRepository.findAll();
    }

    public Restaurant getRestaurantById(Long id) {

        return restaurantRepository.findById(id)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Restaurant not found"
                        )
                );
    }

    public Restaurant updateRestaurant(
            Long id,
            Restaurant restaurant) {

        Restaurant existing =
                getRestaurantById(id);

        existing.setName(restaurant.getName());
        existing.setLocation(restaurant.getLocation());

        return restaurantRepository.save(existing);
    }

    public void deleteRestaurant(Long id) {

        Restaurant existing =
                getRestaurantById(id);

        restaurantRepository.delete(existing);
    }
}