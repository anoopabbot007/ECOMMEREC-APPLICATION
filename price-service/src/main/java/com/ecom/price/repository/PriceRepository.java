package com.ecom.price.repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Repository;

import com.ecom.price.model.PriceDetails;

@Repository
public class PriceRepository {
    private final ConcurrentMap<Long, PriceDetails> store = new ConcurrentHashMap<>();

    public PriceDetails save(Long productId, Double price, String size, String design) {
        PriceDetails details = new PriceDetails(productId, price, size, design);
        store.put(productId, details);
        return details;
    }

    public Optional<PriceDetails> findByProductId(Long productId) {
        return Optional.ofNullable(store.get(productId));
    }

    public void deleteByProductId(Long productId) {
        store.remove(productId);
    }

    public boolean existsByProductId(Long productId) {
        return store.containsKey(productId);
    }
}