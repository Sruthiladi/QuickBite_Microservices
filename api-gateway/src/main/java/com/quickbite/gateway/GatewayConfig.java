package com.quickbite.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRoutes(RouteLocatorBuilder builder) {

        return builder.routes()

                // Auth Service
                .route("auth-service", r -> r
                        .path("/auth/**")
                        .uri("lb://AUTH-SERVICE"))

                // Restaurant Service
                .route("restaurant-service", r -> r
                        .path("/restaurants/**")
                        .uri("lb://RESTAURANT-SERVICE"))
                
                .route("menu-service", r -> r
                        .path("/menus/**")
                        .uri("lb://RESTAURANT-SERVICE"))

                // Order Service
                .route("order-service", r -> r
                        .path("/orders/**")
                        .uri("lb://ORDER-SERVICE"))

                // Payment Service
                .route("payment-service", r -> r
                        .path("/payments/**")
                        .uri("lb://PAYMENT-SERVICE"))

                .build();
    }
}