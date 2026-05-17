package com.ecom.cart.controller;

import com.ecom.cart.model.Cart;
import com.ecom.cart.model.CheckoutRequest;
import com.ecom.cart.model.OrderPlacedEvent;
import com.ecom.cart.service.CartService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private static final Logger logger = LoggerFactory.getLogger(CartController.class);

    @Autowired
    private CartService cartService;

    // Add item to cart (product details passed in request)
    @PostMapping("/add")
    public ResponseEntity<Cart> addToCart(@RequestParam Long userId,
                                          @RequestParam Long productId,
                                          @RequestParam String productName,
                                          @RequestParam Integer quantity,
                                          @RequestParam Double price) {
        Cart cart = cartService.addItem(userId, productId, productName, quantity, price);
        return ResponseEntity.ok(cart);
    }

    // Remove item
    @DeleteMapping("/remove")
    public ResponseEntity<Cart> removeFromCart(@RequestParam Long userId,
                                               @RequestParam Long productId) {
        Cart cart = cartService.removeItem(userId, productId);
        return ResponseEntity.ok(cart);
    }

    // View cart
    @GetMapping
    public ResponseEntity<Cart> getCart(@RequestParam Long userId) {
        Cart cart = cartService.getCart(userId);
        return ResponseEntity.ok(cart);
    }

    // Checkout
    @PostMapping("/checkout")
    public ResponseEntity<OrderPlacedEvent> checkout(@RequestBody CheckoutRequest request) {
        OrderPlacedEvent event = cartService.checkout(request.userId());
        return ResponseEntity.ok(event);
    }
}