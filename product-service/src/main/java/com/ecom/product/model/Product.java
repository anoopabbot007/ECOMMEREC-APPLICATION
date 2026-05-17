package com.ecom.product.model;

public record Product(Long id, String name, String description) {
    // No need for constructors, getters, equals, hashCode, toString – all provided by record
}