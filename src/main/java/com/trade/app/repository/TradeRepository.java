package com.trade.app.repository;

import com.trade.app.model.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TradeRepository extends JpaRepository<Trade, Long> {

    @Query("SELECT t FROM Trade t WHERE " +
           "(:type IS NULL OR t.type = :type) AND " +
           "(:userId IS NULL OR t.userId = :userId) " +
           "ORDER BY t.id ASC")
    List<Trade> findByTypeAndUserId(@Param("type") String type, @Param("userId") Long userId);
}
