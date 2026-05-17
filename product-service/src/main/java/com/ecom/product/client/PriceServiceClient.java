package com.ecom.product.client;

import com.ecom.product.model.PriceDetails;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "price-service")
public interface PriceServiceClient {
    @GetMapping("/api/prices/{productId}")
    PriceDetails getPriceDetails(@PathVariable("productId") Long productId);
}