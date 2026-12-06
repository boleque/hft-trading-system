package com.hft.tradingengine.orderbook;

import java.util.NoSuchElementException;

import com.hft.tradingengine.orderbook.model.Order;
import com.hft.tradingengine.orderbook.model.PriceLevel;
import com.hft.tradingengine.orderbook.model.Side;

public interface OrderBook extends OrderBookView {
    void addOrder(long orderId, long price, long quantity, Side side);

    /** Returns a snapshot of the order, not the internally stored instance. */
    Order getOrder(long orderId) throws NoSuchElementException;

    /** Returns a snapshot of the price level, not the internally stored instance. */
    PriceLevel getPriceLevel(long price, Side side) throws NoSuchElementException;

    /** @throws NoSuchElementException if the order does not exist */
    void modifyOrder(long orderId, long newQuantity);

    /** @throws NoSuchElementException if the order does not exist */
    void deleteOrder(long orderId);
}
