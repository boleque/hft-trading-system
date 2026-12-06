package com.hft.tradingengine.orderbookmanager;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hft.tradingengine.orderbook.TreeOrderBook;
import com.hft.tradingengine.orderbookmanager.model.OrderBookContext;
import com.hft.tradingengine.orderbookmanager.model.OrderBookState;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class DefaultOrderBookManagerTest {

    private static final long INSTRUMENT_ID = 1L;
    private static final long SEQUENCE_NUMBER = 100L;
    private static final long EXPECTED_ORDER_COUNT = 2L;

    private Map<Long, OrderBookContext> contextsByInstrumentId;
    private DefaultOrderBookManager orderBookManager;

    @BeforeEach
    void setUp() {
        contextsByInstrumentId = new HashMap<>();
        orderBookManager = new DefaultOrderBookManager(
                TreeOrderBook::new, contextsByInstrumentId);
    }

    @Test
    void shouldStartSnapshotSync() {
        // Arrange
        long instrumentId = INSTRUMENT_ID;

        // Act
        orderBookManager.startSnapshotSync(
                instrumentId, SEQUENCE_NUMBER, EXPECTED_ORDER_COUNT);

        // Assert
        OrderBookContext context = contextsByInstrumentId.get(instrumentId);
        assertNotNull(context);
        assertAll(
                () -> assertNotNull(context.getOrderBook()),
                () -> assertEquals(OrderBookState.SYNC_IN_PROGRESS, context.getState()),
                () -> assertEquals(SEQUENCE_NUMBER, context.getLastSequenceNumber()),
                () -> assertEquals(EXPECTED_ORDER_COUNT, context.getExpectedOrderCount())
        );
    }
}
