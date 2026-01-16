package com.trade.app.controller;

import com.trade.app.dto.ProductDTO;
import com.trade.app.model.Product;
import com.trade.app.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        log.info("Received product: name={}, description={}", product.getName(), product.getDescription());

        Product createdProduct = productService.createProduct(product);
        log.info("Created product with id: {}", createdProduct.getId());
        return ResponseEntity.ok().body(createdProduct);
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long productId) {
        List<Product> products = productService.getAllProducts(name, productId);
        log.info("Found {} product", products.size());
        return ResponseEntity.ok().body(products);
        //return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        log.debug("Fetching product with id: {}", id);
        Product product = productService.getProductById(id);
        log.info("Found product with id: {}", product.getId());
        return ResponseEntity.ok().body(product);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestBody Product product) {
        log.info("Updating product with id: {}, name={}, description={}",
                id, product.getName(), product.getDescription());

        Product updatedProduct = productService.updateProduct(id, product);
        log.info("Updated product with id: {}", updatedProduct.getId());
        return ResponseEntity.ok().body(updatedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("Deleting product with id: {}", id);
        productService.deleteProduct(id);
        log.info("Deleted product with id: {}", id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAllProducts() {
        log.info("Deleting all products");
        productService.deleteAllProducts();
        return ResponseEntity.noContent().build();
    }

}
