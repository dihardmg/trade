package com.trade.app.controller;

import com.trade.app.dto.ProductDTO;
import com.trade.app.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/productCustom")
@RequiredArgsConstructor
public class ProductCustomController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProductsCustom() {
        log.info("Fetching all products as custom DTO");
        List<ProductDTO> products = productService.getAllProductsAsDTO();
        log.info("Found {} products", products.size());
        return ResponseEntity.ok(products);
    }
}
