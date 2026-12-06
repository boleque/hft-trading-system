package com.hft.tradingengine.orderbook;

import org.junit.jupiter.api.BeforeEach;

public abstract class OrderBookContractTest {
    protected OrderBook orderBook;

    @BeforeEach
    void setUp() {
        orderBook = createOrderBook();
    }

    protected abstract OrderBook createOrderBook();
}
