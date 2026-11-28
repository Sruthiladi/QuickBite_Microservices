package com.quickbite.gateway.security;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpMethod;
import io.jsonwebtoken.Claims;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }


@Override
public Mono<Void> filter(
        ServerWebExchange exchange,
        org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {

    String path = exchange.getRequest().getURI().getPath();
    HttpMethod method = exchange.getRequest().getMethod();

    // Allow registration and login without JWT
    if (path.equals("/auth/register") ||
        path.equals("/auth/login")) {
        return chain.filter(exchange);
    }

    // Read Authorization header
    String authHeader = exchange.getRequest()
            .getHeaders()
            .getFirst(HttpHeaders.AUTHORIZATION);

    // Missing token
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
        return unauthorized(exchange);
    }

    String token = authHeader.substring(7);

    try {
        // Validate JWT and extract claims
        Claims claims = jwtUtil.validateToken(token);

        // Extract role from JWT
        String role = claims.get("role", String.class);

        if (role == null || !isAuthorized(method, path, role)) {
            return forbidden(exchange);
        }

    } catch (JwtException | IllegalArgumentException e) {
        return unauthorized(exchange);
    }

    // Token valid and role permitted
    return chain.filter(exchange);
}

    private Mono<Void> unauthorized(ServerWebExchange exchange) {

        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);

        return exchange.getResponse().setComplete();
    }

private boolean isAuthorized(
        HttpMethod method, String path, String role) {

    // Admin can access all protected endpoints
    if ("ADMIN".equals(role)) {
        return true;
    }

    // USER permissions
 // Track order status
    if (method == HttpMethod.GET &&
            path.matches("/orders/\\d+/tracking")) {
        return true;
    }
    if ("USER".equals(role)) {

        // Browse restaurants and menus
        if (method == HttpMethod.GET &&
                (path.startsWith("/restaurants") ||
                 path.startsWith("/menus"))) {
            return true;
        }

        // Place orders
        if (method == HttpMethod.POST &&
                path.equals("/orders")) {
            return true;
        }

        // Make payments
        if (method == HttpMethod.POST &&
                path.equals("/payments")) {
            return true;
        }
        if (path.matches("/payments/order/\\d+") &&
                method == HttpMethod.GET) {
            return true;
        }
    }

    // RESTAURANT_OWNER permissions
    if ("RESTAURANT_OWNER".equals(role)) {

        // Manage restaurants
        if (path.startsWith("/restaurants") &&
                (method == HttpMethod.GET ||
                 method == HttpMethod.POST ||
                 method == HttpMethod.PUT ||
                 method == HttpMethod.DELETE)) {
            return true;
        }

        // Manage menus
        if (path.startsWith("/menus") &&
                (method == HttpMethod.GET ||
                 method == HttpMethod.POST ||
                 method == HttpMethod.PUT ||
                 method == HttpMethod.DELETE)) {
            return true;
        }

        // View orders belonging to restaurants
        if (method == HttpMethod.GET &&
                path.startsWith("/orders/restaurant/")) {
            return true;
        }

        // Accept/reject orders by updating their status
        if (method == HttpMethod.PUT &&
                path.matches("/orders/\\d+/status")) {
            return true;
        }
    }

    // All other operations are denied
    return false;
}

private Mono<Void> forbidden(ServerWebExchange exchange) {

    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);

    return exchange.getResponse().setComplete();
}


    @Override
    public int getOrder() {
        return -1;
    }
}