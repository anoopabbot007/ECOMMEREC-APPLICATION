package com.ecom.price.model;

public record PriceRequest(
    Double price,
    String size,
    String design
) {}