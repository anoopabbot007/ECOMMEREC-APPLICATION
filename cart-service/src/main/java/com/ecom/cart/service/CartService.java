package com.ecom.cart.service;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecom.cart.model.Cart;
import com.ecom.cart.model.CartItem;
import com.ecom.cart.model.OrderPlacedEvent;
import com.ecom.cart.repository.CartRepository;

@Service
public class CartService {
    private static final Logger logger = LoggerFactory.getLogger(CartService.class);
    private final AtomicLong orderIdGenerator = new AtomicLong(1);

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private NotificationAsyncSender notificationAsyncSender;

    public Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElse(new Cart(userId));
    }

    public Cart addItem(Long userId, Long productId, String productName, Integer quantity, Double price) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().add(new CartItem(productId, productName, quantity, price));
        cartRepository.save(cart);
        return cart;
    }

    public Cart removeItem(Long userId, Long productId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().removeIf(item -> item.productId().equals(productId));
        cartRepository.save(cart);
        return cart;
    }

    public Cart getCart(Long userId) {
        return getOrCreateCart(userId);
    }

    // ... other methods (getOrCreateCart, addItem, removeItem, getCart) remain same as before ...

    public OrderPlacedEvent checkout(Long userId) {
    Cart cart = getOrCreateCart(userId);
    if (cart.getItems().isEmpty()) {
        throw new IllegalStateException("Cart is empty for user " + userId);
    }
    double total = cart.getItems().stream()
            .mapToDouble(item -> item.price() * item.quantity())
            .sum();
    Long orderId = orderIdGenerator.getAndIncrement();
    OrderPlacedEvent event = new OrderPlacedEvent(orderId, userId, total, LocalDateTime.now());

    // Async HTTP call (non-blocking)
    notificationAsyncSender.sendOrderPlacedEvent(event);

    cartRepository.deleteByUserId(userId);
    logger.info("Checkout completed for user {} with orderId {}", userId, orderId);
    return event;
    }
}