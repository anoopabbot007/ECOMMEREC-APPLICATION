package com.ecom.cart.model;

public record CartItem(Long productId, String productName, Integer quantity, Double price) {}