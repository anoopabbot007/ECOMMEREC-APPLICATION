package com.ecom.product.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecom.product.client.PriceServiceClient;
import com.ecom.product.exception.ProductNotFoundException;
import com.ecom.product.model.PriceDetails;
import com.ecom.product.model.Product;
import com.ecom.product.model.ProductDetails;
import com.ecom.product.repository.ProductRepository;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PriceServiceClient priceServiceClient;

    // Admin: Add product (request body as Product record)
    @PostMapping
    public ResponseEntity<Product> addProduct(@RequestBody Product product,
                                              @RequestHeader(value = "X-Role", required = false) String role) {
        logger.info("Add product request received with role: {}", role);
        if (!"ADMIN".equals(role)) {
            throw new SecurityException("Only admin can add products");
        }
        Product saved = productRepository.save(product);
        logger.info("Product added successfully with id: {}", saved.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Admin: Remove product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeProduct(@PathVariable Long id,
                                              @RequestHeader(value = "X-Role", required = false) String role) {
        logger.info("Remove product request for id: {} with role: {}", id, role);
        if (!"ADMIN".equals(role)) {
            throw new SecurityException("Only admin can remove products");
        }
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
        logger.info("Product removed successfully: {}", id);
        return ResponseEntity.noContent().build();
    }

    // User: View all products (returns List<Product> records)
    @GetMapping
    public List<Product> getAllProducts() {
        logger.info("Fetching all products");
        return productRepository.findAll();
    }

    // Get product by id
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
        logger.info("Fetching product by id: {}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<ProductDetails> getProductDetails(@PathVariable Long id) {
        logger.info("Fetching full details for product id: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        PriceDetails priceDetails = priceServiceClient.getPriceDetails(id);
        ProductDetails details = new ProductDetails(product, priceDetails.price(), priceDetails.size(), priceDetails.design());
        return ResponseEntity.ok(details);
    }
}