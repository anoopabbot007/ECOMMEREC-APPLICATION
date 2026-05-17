package com.ecom.cart.model;

import java.time.LocalDateTime;

public record OrderPlacedEvent(
    Long orderId,
    Long userId,
    Double totalAmount,
    LocalDateTime timestamp
) {}