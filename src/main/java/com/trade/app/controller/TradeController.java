package com.trade.app.controller;

import com.trade.app.model.Trade;
import com.trade.app.service.TradeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing trade records.
 * Uses Lombok for constructor injection and logging.
 */
@Slf4j
@RestController
@RequestMapping("/trades")
@RequiredArgsConstructor
public class TradeController {

    private final TradeService tradeService;

    @PostMapping
    public ResponseEntity<Trade> createTrade(@RequestBody Trade trade) {
        log.info("Creating new trade: {}", trade);
        Trade createdTrade = tradeService.createTrade(trade);
        log.info("Trade created successfully with ID: {}", createdTrade.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTrade);
    }

    @GetMapping
    public ResponseEntity<List<Trade>> getAllTrades(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long userId) {
        log.info("Fetching all trades with filters - type: {}, userId: {}", type, userId);
        List<Trade> trades = tradeService.getAllTrades(type, userId);
        log.info("Found {} trades", trades.size());
        return ResponseEntity.ok(trades);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Trade> getTradeById(@PathVariable Long id) {
        log.info("Fetching trade with ID: {}", id);
        return tradeService.getTradeById(id)
                .map(trade -> {
                    log.info("Trade found: {}", trade);
                    return ResponseEntity.ok().body(trade);
                })
                .orElseGet(() -> {
                    log.warn("Trade with ID {} not found", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrade(@PathVariable Long id) {
        log.warn("Attempted to delete trade with ID: {} - Operation not allowed", id);
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateTrade(@PathVariable Long id, @RequestBody Trade trade) {
        log.warn("Attempted to update trade with ID: {} - Operation not allowed", id);
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> patchTrade(@PathVariable Long id, @RequestBody Trade trade) {
        log.warn("Attempted to patch trade with ID: {} - Operation not allowed", id);
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build();
    }
}
