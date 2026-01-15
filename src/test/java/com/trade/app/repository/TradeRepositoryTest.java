package com.trade.app.repository;

import com.trade.app.model.Trade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for TradeRepository.
 * Uses @SpringBootTest with test profile for integration testing.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("TradeRepository Integration Tests")
class TradeRepositoryTest {

    @Autowired
    private TradeRepository tradeRepository;

    private Trade buyTrade1;
    private Trade buyTrade2;
    private Trade sellTrade1;
    private Trade sellTrade2;

    @BeforeEach
    void setUp() {
        // Arrange - Clear database and set up test data
        tradeRepository.deleteAll();

        buyTrade1 = Trade.builder()
                .type("buy")
                .userId(23L)
                .symbol("ABX")
                .shares(30)
                .price(134)
                .timestamp(1531522701000L)
                .build();

        buyTrade2 = Trade.builder()
                .type("buy")
                .userId(122L)
                .symbol("AAPL")
                .shares(100)
                .price(150)
                .timestamp(1531522703000L)
                .build();

        sellTrade1 = Trade.builder()
                .type("sell")
                .userId(122L)
                .symbol("XYZ")
                .shares(50)
                .price(200)
                .timestamp(1531522702000L)
                .build();

        sellTrade2 = Trade.builder()
                .type("sell")
                .userId(23L)
                .symbol("GOOGL")
                .shares(25)
                .price(2500)
                .timestamp(1531522704000L)
                .build();
    }

    @Test
    @DisplayName("Should save trade with auto-generated ID")
    void save_ShouldGenerateId() {
        // Act
        Trade saved = tradeRepository.save(buyTrade1);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getId()).isGreaterThan(0);
    }

    @Test
    @DisplayName("Should find all trades without filters")
    void findByTypeAndUserId_WithoutFilters_ShouldReturnAllTrades() {
        // Arrange
        tradeRepository.save(buyTrade1);
        tradeRepository.save(buyTrade2);
        tradeRepository.save(sellTrade1);
        tradeRepository.save(sellTrade2);

        // Act
        List<Trade> result = tradeRepository.findByTypeAndUserId(null, null);

        // Assert
        assertThat(result).hasSize(4);
    }

    @Test
    @DisplayName("Should find trades by type 'buy'")
    void findByTypeAndUserId_WithBuyType_ShouldReturnOnlyBuyTrades() {
        // Arrange
        tradeRepository.save(buyTrade1);
        tradeRepository.save(buyTrade2);
        tradeRepository.save(sellTrade1);

        // Act
        List<Trade> result = tradeRepository.findByTypeAndUserId("buy", null);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(trade -> "buy".equals(trade.getType()));
    }

    @Test
    @DisplayName("Should find trades by type 'sell'")
    void findByTypeAndUserId_WithSellType_ShouldReturnOnlySellTrades() {
        // Arrange
        tradeRepository.save(buyTrade1);
        tradeRepository.save(sellTrade1);
        tradeRepository.save(sellTrade2);

        // Act
        List<Trade> result = tradeRepository.findByTypeAndUserId("sell", null);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(trade -> "sell".equals(trade.getType()));
    }

    @Test
    @DisplayName("Should find trades by userId")
    void findByTypeAndUserId_WithUserId_ShouldReturnOnlyUserTrades() {
        // Arrange
        tradeRepository.save(buyTrade1);  // userId: 23
        tradeRepository.save(buyTrade2);  // userId: 122
        tradeRepository.save(sellTrade1); // userId: 122

        // Act
        List<Trade> result = tradeRepository.findByTypeAndUserId(null, 122L);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(trade -> trade.getUserId().equals(122L));
    }

    @Test
    @DisplayName("Should find trades by both type and userId")
    void findByTypeAndUserId_WithBothFilters_ShouldReturnMatchingTrades() {
        // Arrange
        tradeRepository.save(buyTrade1);  // type: buy, userId: 23
        tradeRepository.save(buyTrade2);  // type: buy, userId: 122
        tradeRepository.save(sellTrade1); // type: sell, userId: 122

        // Act - Find buy trades for user 122
        List<Trade> result = tradeRepository.findByTypeAndUserId("buy", 122L);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo("buy");
        assertThat(result.get(0).getUserId()).isEqualTo(122L);
    }

    @Test
    @DisplayName("Should return empty list when no trades match filters")
    void findByTypeAndUserId_WithNoMatchingTrades_ShouldReturnEmptyList() {
        // Arrange
        tradeRepository.save(buyTrade1);

        // Act
        List<Trade> result = tradeRepository.findByTypeAndUserId("sell", 999L);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should find trade by ID")
    void findById_ShouldReturnTrade() {
        // Arrange
        Trade saved = tradeRepository.save(buyTrade1);

        // Act
        Trade found = tradeRepository.findById(saved.getId()).orElse(null);

        // Assert
        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(saved.getId());
        assertThat(found.getType()).isEqualTo(saved.getType());
        assertThat(found.getUserId()).isEqualTo(saved.getUserId());
        assertThat(found.getSymbol()).isEqualTo(saved.getSymbol());
    }

    @Test
    @DisplayName("Should return empty optional when trade not found by ID")
    void findById_WhenTradeNotFound_ShouldReturnEmpty() {
        // Act
        boolean exists = tradeRepository.findById(999L).isPresent();

        // Assert
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Should return trades ordered by ID ascending")
    void findByTypeAndUserId_ShouldReturnTradesOrderedById() {
        // Arrange
        Trade trade1 = tradeRepository.save(buyTrade1);
        Trade trade2 = tradeRepository.save(sellTrade1);
        Trade trade3 = tradeRepository.save(buyTrade2);

        // Act
        List<Trade> result = tradeRepository.findByTypeAndUserId(null, null);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result.get(0).getId()).isLessThan(result.get(1).getId());
        assertThat(result.get(1).getId()).isLessThan(result.get(2).getId());
    }

    @Test
    @DisplayName("Should handle multiple saves with sequential IDs")
    void save_MultipleTrades_ShouldGenerateSequentialIds() {
        // Act
        Trade saved1 = tradeRepository.save(buyTrade1);
        Trade saved2 = tradeRepository.save(sellTrade1);
        Trade saved3 = tradeRepository.save(buyTrade2);

        // Assert - Verify IDs are sequential regardless of starting value
        assertThat(saved2.getId()).isEqualTo(saved1.getId() + 1);
        assertThat(saved3.getId()).isEqualTo(saved2.getId() + 1);
    }

    @Test
    @DisplayName("Should count all trades")
    void count_ShouldReturnCorrectCount() {
        // Arrange
        tradeRepository.save(buyTrade1);
        tradeRepository.save(sellTrade1);
        tradeRepository.save(buyTrade2);

        // Act
        long count = tradeRepository.count();

        // Assert
        assertThat(count).isEqualTo(3);
    }

    @Test
    @DisplayName("Should delete all trades")
    void deleteAll_ShouldRemoveAllTrades() {
        // Arrange
        tradeRepository.save(buyTrade1);
        tradeRepository.save(sellTrade1);

        // Act
        tradeRepository.deleteAll();

        // Assert
        assertThat(tradeRepository.count()).isEqualTo(0);
    }
}
