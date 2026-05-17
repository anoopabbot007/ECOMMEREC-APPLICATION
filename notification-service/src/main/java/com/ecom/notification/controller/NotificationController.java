package com.ecom.notification.controller;

import com.ecom.notification.model.OrderPlacedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @PostMapping("/order-placed")
    public ResponseEntity<String> notifyOrderPlaced(@RequestBody OrderPlacedEvent event) {
        String message = String.format(
            "🔔 NOTIFICATION: Order #%d placed by User #%d | Total Amount: $%.2f | Time: %s",
            event.orderId(), event.userId(), event.totalAmount(), event.timestamp()
        );
        logger.info(message);
        System.out.println(message);  // explicit console output as required
        return ResponseEntity.ok("Notification received");
    }
}