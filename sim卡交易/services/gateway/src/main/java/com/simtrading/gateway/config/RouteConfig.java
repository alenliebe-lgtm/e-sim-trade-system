package com.simtrading.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service-auth", r -> r
                        .path("/api/auth/**")
                        .uri("http://localhost:8080"))
                .route("user-service-users", r -> r
                        .path("/api/users/**")
                        .uri("http://localhost:8080"))
                .route("user-service-admin-users", r -> r
                        .path("/api/admin/users/**")
                        .uri("http://localhost:8080"))
                .route("product-service", r -> r
                        .path("/api/products/**", "/api/categories/**")
                        .uri("http://localhost:8081"))
                .route("product-service-admin", r -> r
                        .path("/api/admin/products/**")
                        .uri("http://localhost:8081"))
                .route("order-service", r -> r
                        .path("/api/orders/**", "/api/admin/orders/**")
                        .uri("http://localhost:8082"))
                .route("payment-service", r -> r
                        .path("/api/payments/**")
                        .uri("http://localhost:3001"))
                .route("notification-service", r -> r
                        .path("/api/notifications/**")
                        .uri("http://localhost:3002"))
                .build();
    }
}
