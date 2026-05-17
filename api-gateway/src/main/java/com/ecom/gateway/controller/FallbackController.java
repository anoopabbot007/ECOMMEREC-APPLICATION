package com.ecom.gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class FallbackController {

    @GetMapping("/fallback/products")
    public Map<String, String> productFallback() {
        return Map.of("message", "Product service is currently unavailable. Please try again later.");
    }

    @GetMapping("/fallback/cart")
    public Map<String, String> cartFallback() {
        return Map.of("message", "Cart service is temporarily down.");
    }
}