package com.ecom.notification.model;

import java.time.LocalDateTime;

public record OrderPlacedEvent(
    Long orderId,
    Long userId,
    Double totalAmount,
    LocalDateTime timestamp
) {}