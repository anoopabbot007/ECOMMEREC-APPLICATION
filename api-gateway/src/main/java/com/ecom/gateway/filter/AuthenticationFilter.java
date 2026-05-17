package com.ecom.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String method = request.getMethod().name();

        logger.debug("Request: {} {}", method, path);

        // Admin endpoints: POST /api/products, DELETE /api/products/{id}
        boolean isAdminEndpoint = path.startsWith("/api/products") && 
                                  (method.equals("POST") || method.equals("DELETE"));
        
        // Also price modification endpoints (POST, DELETE) require admin
        boolean isPriceModification = path.startsWith("/api/prices") && 
                                      (method.equals("POST") || method.equals("DELETE"));

        if (isAdminEndpoint || isPriceModification) {
            String role = request.getHeaders().getFirst("X-Role");
            if (role == null || !role.equals("ADMIN")) {
                logger.warn("Forbidden access to {} by role: {}", path, role);
                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }
        }

        // For simplicity, we allow all other endpoints (user view, cart, checkout, notifications)
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -1; // Run before other filters
    }
}