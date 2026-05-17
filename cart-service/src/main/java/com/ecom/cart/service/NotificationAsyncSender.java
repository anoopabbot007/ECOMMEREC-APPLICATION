package com.ecom.cart.service;

import com.ecom.cart.model.OrderPlacedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class NotificationAsyncSender {

    private static final Logger logger = LoggerFactory.getLogger(NotificationAsyncSender.class);
    private final WebClient webClient;

    public NotificationAsyncSender(@Value("${notification.service.url:http://localhost:8084}") String notificationUrl) {
        this.webClient = WebClient.builder().baseUrl(notificationUrl).build();
    }

    @Async
    public void sendOrderPlacedEvent(OrderPlacedEvent event) {
        logger.info("Sending async notification for order {}", event.orderId());
        webClient.post()
                .uri("/api/notifications/order-placed")
                .bodyValue(event)
                .retrieve()
                .toBodilessEntity()
                .doOnSuccess(response -> logger.info("Notification sent for order {}", event.orderId()))
                .doOnError(error -> logger.error("Failed to send notification: {}", error.getMessage()))
                .subscribe();
    }
}