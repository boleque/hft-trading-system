package com.hft.tradingengine.orderbookmanager.model;

public class OrderBookContext {
    private final OrderBook orderBook;
    private OrderBookState state;
    private long lastSequenceNumber;
    private long expectedOrdersCounts;
}
