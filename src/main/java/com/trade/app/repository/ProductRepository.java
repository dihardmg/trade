package com.trade.app.repository;

import com.trade.app.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;



import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT t FROM Product t WHERE " +
            "(:name IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:productId IS NULL OR t.id = :productId) " +
            "ORDER BY t.id ASC")
    List<Product> findByNameAndProductID(@Param("name") String name, @Param("productId") Long productId);
}
