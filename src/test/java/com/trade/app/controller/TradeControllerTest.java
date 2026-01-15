package com.trade.app.controller;

import com.trade.app.model.Trade;
import com.trade.app.service.TradeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * Unit tests for TradeController.
 * Uses Mockito for isolated unit testing without Spring context.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TradeController Unit Tests")
class TradeControllerTest {

    @Mock
    private TradeService tradeService;

    @InjectMocks
    private TradeController tradeController;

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
    @DisplayName("POST /trades - Should create trade and return 201")
    void createTrade_ShouldReturn201Created() {
        // Arrange
        Trade newTrade = Trade.builder()
                .type("buy")
                .userId(23L)
                .symbol("ABX")
                .shares(30)
                .price(134)
                .timestamp(1531522701000L)
                .build();

        when(tradeService.createTrade(any(Trade.class))).thenReturn(buyTrade);

        // Act
        ResponseEntity<Trade> response = tradeController.createTrade(newTrade);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getType()).isEqualTo("buy");
        assertThat(response.getBody().getUserId()).isEqualTo(23L);
    }

    @Test
    @DisplayName("GET /trades - Should return all trades")
    void getAllTrades_WithoutFilters_ShouldReturn200() {
        // Arrange
        List<Trade> trades = Arrays.asList(buyTrade, sellTrade);
        when(tradeService.getAllTrades(null, null)).thenReturn(trades);

        // Act
        ResponseEntity<List<Trade>> response = tradeController.getAllTrades(null, null);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
    }

    @Test
    @DisplayName("GET /trades?type=buy - Should return filtered trades by type")
    void getAllTrades_WithTypeFilter_ShouldReturn200() {
        // Arrange
        List<Trade> trades = Arrays.asList(buyTrade);
        when(tradeService.getAllTrades("buy", null)).thenReturn(trades);

        // Act
        ResponseEntity<List<Trade>> response = tradeController.getAllTrades("buy", null);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getType()).isEqualTo("buy");
    }

    @Test
    @DisplayName("GET /trades?userId=23 - Should return filtered trades by userId")
    void getAllTrades_WithUserIdFilter_ShouldReturn200() {
        // Arrange
        List<Trade> trades = Arrays.asList(buyTrade);
        when(tradeService.getAllTrades(null, 23L)).thenReturn(trades);

        // Act
        ResponseEntity<List<Trade>> response = tradeController.getAllTrades(null, 23L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getUserId()).isEqualTo(23L);
    }

    @Test
    @DisplayName("GET /trades?type=buy&userId=23 - Should return filtered trades by both parameters")
    void getAllTrades_WithBothFilters_ShouldReturn200() {
        // Arrange
        List<Trade> trades = Arrays.asList(buyTrade);
        when(tradeService.getAllTrades("buy", 23L)).thenReturn(trades);

        // Act
        ResponseEntity<List<Trade>> response = tradeController.getAllTrades("buy", 23L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getType()).isEqualTo("buy");
        assertThat(response.getBody().get(0).getUserId()).isEqualTo(23L);
    }

    @Test
    @DisplayName("GET /trades - Should return empty array when no trades match")
    void getAllTrades_WhenNoTradesExist_ShouldReturn200WithEmptyArray() {
        // Arrange
        when(tradeService.getAllTrades(null, null)).thenReturn(List.of());

        // Act
        ResponseEntity<List<Trade>> response = tradeController.getAllTrades(null, null);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    @DisplayName("GET /trades/{id} - Should return trade when exists")
    void getTradeById_WhenTradeExists_ShouldReturn200() {
        // Arrange
        when(tradeService.getTradeById(1L)).thenReturn(Optional.of(buyTrade));

        // Act
        ResponseEntity<Trade> response = tradeController.getTradeById(1L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("GET /trades/{id} - Should return 404 when trade not found")
    void getTradeById_WhenTradeNotFound_ShouldReturn404() {
        // Arrange
        when(tradeService.getTradeById(999L)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Trade> response = tradeController.getTradeById(999L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    @Test
    @DisplayName("DELETE /trades/{id} - Should return 405 Method Not Allowed")
    void deleteTrade_ShouldReturn405() {
        // Act
        ResponseEntity<Void> response = tradeController.deleteTrade(1L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Test
    @DisplayName("PUT /trades/{id} - Should return 405 Method Not Allowed")
    void updateTrade_ShouldReturn405() {
        // Arrange
        Trade updatedTrade = Trade.builder().type("sell").build();

        // Act
        ResponseEntity<Void> response = tradeController.updateTrade(1L, updatedTrade);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Test
    @DisplayName("PATCH /trades/{id} - Should return 405 Method Not Allowed")
    void patchTrade_ShouldReturn405() {
        // Arrange
        Trade patchedTrade = Trade.builder().shares(40).build();

        // Act
        ResponseEntity<Void> response = tradeController.patchTrade(1L, patchedTrade);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
    }
}
