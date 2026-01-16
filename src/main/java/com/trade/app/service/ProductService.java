package com.trade.app.service;

import com.trade.app.dto.ProductDTO;
import com.trade.app.model.Product;
import com.trade.app.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Create a new product record.
     *
     * @param product the trade to create
     * @return the created trade with generated ID
     */

    public Product createProduct(Product product) {
        Product savedProduct = productRepository.save(product);
        log.debug("Product saved successfully: {}", savedProduct);
        return savedProduct;
    }


    /**
     * Retrieve all product with optional filtering.
     *
     * @param name
     * @param productId optional filter by user ID
     * @return list of trades matching the criteria
     * @throws ResponseStatusException if productId filter is provided but no products found
     */

    public List<Product> getAllProducts(String name, Long productId) {
        log.debug("Fetching products with filters - name: {}, productId: {}", name, productId);
        List<Product> products = productRepository.findByNameAndProductID(name, productId);

        // Throw exception if productId filter is provided but no results found
        if (productId != null && products.isEmpty()) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "product not found");
        }

        // Throw exception if name filter is provided but no results found
        if (name != null && !name.isEmpty() && products.isEmpty()) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "product not found");
        }

        log.debug("Products found: {}", products);
        return products;
    }



    /**
     * Find a product by its ID.
     *
     * @param productId the product ID
     * @return the product if found
     * @throws ResponseStatusException if product not found
     */
    public Product getProductById(Long productId) {
        log.debug("Fetching product with id: {}", productId);
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "product not found"));
    }


    // get custom product name
    public List<ProductDTO> getAllProductsAsDTO() {
        List<Product> products = productRepository.findAll();
        return products.stream()
                .map(product -> ProductDTO.builder()
                        //.id(product.getId())
                        .name(product.getName())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Update an existing product.
     *
     * @param id the product ID
     * @param product the product data to update
     * @return the updated product
     * @throws ResponseStatusException if product not found
     */
    public Product updateProduct(Long id, Product product) {
        log.debug("Updating product with id: {}", id);

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));

        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());

        Product updatedProduct = productRepository.save(existingProduct);
        log.debug("Product updated successfully: {}", updatedProduct);
        return updatedProduct;
    }

    /**
     * Delete a product by ID.
     *
     * @param id the product ID
     * @throws ResponseStatusException if product not found
     */
    public void deleteProduct(Long id) {
        log.debug("Deleting product with id: {}", id);

        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        }

        productRepository.deleteById(id);
        log.debug("Product deleted successfully: {}", id);
    }

    public void deleteAllProducts() {
        try {
            log.info("All products deleted successfully");
            productRepository.deleteAll();
        }catch (Exception e) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}
