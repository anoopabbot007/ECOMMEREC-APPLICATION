package com.ecom.cart.repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.ecom.cart.model.Cart;

@Repository
public class CartRepository {
    private final Map<Long, Cart> carts = new ConcurrentHashMap<>();

    public Cart save(Cart cart) {
        carts.put(cart.getUserId(), cart);
        return cart;
    }

    public Optional<Cart> findByUserId(Long userId) {
        return Optional.ofNullable(carts.get(userId));
    }

    public void deleteByUserId(Long userId) {
        carts.remove(userId);
    }
}