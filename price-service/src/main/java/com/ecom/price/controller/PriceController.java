package com.ecom.price.controller;

import com.ecom.price.exception.PriceNotFoundException;
import com.ecom.price.model.PriceDetails;
import com.ecom.price.model.PriceRequest;
import com.ecom.price.repository.PriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prices")
public class PriceController {

    private static final Logger logger = LoggerFactory.getLogger(PriceController.class);

    @Autowired
    private PriceRepository priceRepository;

    // Admin: Add or update price details for a product
    @PostMapping("/{productId}")
    public ResponseEntity<PriceDetails> addOrUpdatePrice(
            @PathVariable Long productId,
            @RequestBody PriceRequest request,
            @RequestHeader(value = "X-Role", required = false) String role) {
        logger.info("Add/Update price request for product {} with role: {}", productId, role);
        if (!"ADMIN".equals(role)) {
            throw new SecurityException("Only admin can modify price details");
        }
        PriceDetails saved = priceRepository.save(productId, request.price(), request.size(), request.design());
        logger.info("Price details saved for product {}", productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Get price details for a product (called by Product Service)
    @GetMapping("/{productId}")
    public PriceDetails getPriceByProductId(@PathVariable Long productId) {
        logger.info("Fetching price details for product {}", productId);
        return priceRepository.findByProductId(productId)
                .orElseThrow(() -> new PriceNotFoundException(productId));
    }

    // Admin: Delete price details
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deletePrice(@PathVariable Long productId,
                                            @RequestHeader("X-Role") String role) {
        if (!"ADMIN".equals(role)) {
            throw new SecurityException("Only admin can delete price details");
        }
        if (!priceRepository.existsByProductId(productId)) {
            throw new PriceNotFoundException(productId);
        }
        priceRepository.deleteByProductId(productId);
        return ResponseEntity.noContent().build();
    }
}