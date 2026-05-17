package com.ecom.price.exception;

public class PriceNotFoundException extends RuntimeException {
    public PriceNotFoundException(Long productId) {
        super("Price details not found for product id: " + productId);
    }
}