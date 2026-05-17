package com.ecom.price.model;

public record PriceDetails(
    Long productId,
    Double price,
    String size,
    String design
) {}