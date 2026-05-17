package com.ecom.product.model;

public record PriceDetails(
    Long productId,
    Double price,
    String size,
    String design
) {}