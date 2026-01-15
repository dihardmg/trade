package com.trade.app.service;

import com.trade.app.model.Trade;
import com.trade.app.repository.TradeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TradeService.
 * Uses Mockito to mock the repository layer.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TradeService Unit Tests")
class TradeServiceTest {

    @Mock
    private TradeRepository tradeRepository;

    @InjectMocks
    private TradeService tradeService;

    private Trade buyTrade;
    private Trade sellTrade;

    @BeforeEach
    void setUp() {
        // Arrange - Set up test data
        buyTrade = Trade.builder()
                .id(1L)
                .type("buy")
                .userId(23L)
                .symbol("ABX")
                .shares(30)
                .price(134)
                .timestamp(1531522701000L)
                .build();

        sellTrade = Trade.builder()
                .id(2L)
                .type("sell")
                .userId(122L)
                .symbol("XYZ")
                .shares(50)
                .price(200)
                .timestamp(1531522702000L)
                .build();
    }

    @Test
    @DisplayName("Should create trade successfully")
    void createTrade_ShouldReturnSavedTrade() {
        // Arrange
        Trade newTrade = Trade.builder()
                .type("buy")
                .userId(23L)
                .symbol("ABX")
                .shares(30)
                .price(134)
                .timestamp(1531522701000L)
                .build();

        when(tradeRepository.save(any(Trade.class))).thenReturn(buyTrade);

        // Act
        Trade result = tradeService.createTrade(newTrade);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getType()).isEqualTo("buy");
        assertThat(result.getUserId()).isEqualTo(23L);
        assertThat(result.getSymbol()).isEqualTo("ABX");
        assertThat(result.getShares()).isEqualTo(30);
        assertThat(result.getPrice()).isEqualTo(134);

        verify(tradeRepository, times(1)).save(any(Trade.class));
    }

    @Test
    @DisplayName("Should get all trades without filters")
    void getAllTrades_WithoutFilters_ShouldReturnAllTrades() {
        // Arrange
        List<Trade> expectedTrades = Arrays.asList(buyTrade, sellTrade);
        when(tradeRepository.findByTypeAndUserId(null, null)).thenReturn(expectedTrades);

        // Act
        List<Trade> result = tradeService.getAllTrades(null, null);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(buyTrade, sellTrade);
        verify(tradeRepository, times(1)).findByTypeAndUserId(null, null);
    }

    @Test
    @DisplayName("Should get trades filtered by type")
    void getAllTrades_WithTypeFilter_ShouldReturnFilteredTrades() {
        // Arrange
        List<Trade> expectedTrades = Arrays.asList(buyTrade);
        when(tradeRepository.findByTypeAndUserId("buy", null)).thenReturn(expectedTrades);

        // Act
        List<Trade> result = tradeService.getAllTrades("buy", null);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo("buy");
        verify(tradeRepository, times(1)).findByTypeAndUserId("buy", null);
    }

    @Test
    @DisplayName("Should get trades filtered by userId")
    void getAllTrades_WithUserIdFilter_ShouldReturnFilteredTrades() {
        // Arrange
        List<Trade> expectedTrades = Arrays.asList(buyTrade);
        when(tradeRepository.findByTypeAndUserId(null, 23L)).thenReturn(expectedTrades);

        // Act
        List<Trade> result = tradeService.getAllTrades(null, 23L);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserId()).isEqualTo(23L);
        verify(tradeRepository, times(1)).findByTypeAndUserId(null, 23L);
    }

    @Test
    @DisplayName("Should get trades filtered by both type and userId")
    void getAllTrades_WithBothFilters_ShouldReturnFilteredTrades() {
        // Arrange
        List<Trade> expectedTrades = Arrays.asList(buyTrade);
        when(tradeRepository.findByTypeAndUserId("buy", 23L)).thenReturn(expectedTrades);

        // Act
        List<Trade> result = tradeService.getAllTrades("buy", 23L);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo("buy");
        assertThat(result.get(0).getUserId()).isEqualTo(23L);
        verify(tradeRepository, times(1)).findByTypeAndUserId("buy", 23L);
    }

    @Test
    @DisplayName("Should return empty list when no trades match filters")
    void getAllTrades_WithNoMatchingTrades_ShouldReturnEmptyList() {
        // Arrange
        when(tradeRepository.findByTypeAndUserId("buy", 999L)).thenReturn(List.of());

        // Act
        List<Trade> result = tradeService.getAllTrades("buy", 999L);

        // Assert
        assertThat(result).isEmpty();
        verify(tradeRepository, times(1)).findByTypeAndUserId("buy", 999L);
    }

    @Test
    @DisplayName("Should get trade by ID when trade exists")
    void getTradeById_WhenTradeExists_ShouldReturnTrade() {
        // Arrange
        when(tradeRepository.findById(1L)).thenReturn(Optional.of(buyTrade));

        // Act
        Optional<Trade> result = tradeService.getTradeById(1L);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(buyTrade);
        assertThat(result.get().getId()).isEqualTo(1L);
        verify(tradeRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should return empty optional when trade does not exist")
    void getTradeById_WhenTradeDoesNotExist_ShouldReturnEmptyOptional() {
        // Arrange
        when(tradeRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Trade> result = tradeService.getTradeById(999L);

        // Assert
        assertThat(result).isEmpty();
        verify(tradeRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should call repository with correct parameters")
    void getAllTrades_ShouldCallRepositoryWithCorrectParameters() {
        // Arrange
        when(tradeRepository.findByTypeAndUserId("sell", 122L))
                .thenReturn(Arrays.asList(sellTrade));

        // Act
        tradeService.getAllTrades("sell", 122L);

        // Assert
        verify(tradeRepository, times(1)).findByTypeAndUserId("sell", 122L);
        verify(tradeRepository, never()).findAll();
    }
}
