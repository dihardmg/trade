package com.trade.app.service;

import com.trade.app.model.Trade;
import com.trade.app.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for trade operations.
 * Uses Lombok for constructor injection and logging.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TradeService {

    private final TradeRepository tradeRepository;

    /**
     * Create a new trade record.
     *
     * @param trade the trade to create
     * @return the created trade with generated ID
     */
    public Trade createTrade(Trade trade) {
        log.debug("Saving trade to database: {}", trade);
        Trade savedTrade = tradeRepository.save(trade);
        log.debug("Trade saved successfully: {}", savedTrade);
        return savedTrade;
    }

    /**
     * Retrieve all trades with optional filtering.
     *
     * @param type   optional filter by trade type (buy/sell)
     * @param userId optional filter by user ID
     * @return list of trades matching the criteria
     */
    public List<Trade> getAllTrades(String type, Long userId) {
        log.debug("Fetching trades with filters - type: {}, userId: {}", type, userId);
        List<Trade> trades = tradeRepository.findByTypeAndUserId(type, userId);
        log.debug("Found {} trades", trades.size());
        return trades;
    }

    /**
     * Find a trade by its ID.
     *
     * @param id the trade ID
     * @return Optional containing the trade if found
     */
    public Optional<Trade> getTradeById(Long id) {
        log.debug("Looking for trade with ID: {}", id);
        return tradeRepository.findById(id);
    }
}
