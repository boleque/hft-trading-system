package com.hft.tradingengine.orderbook;

import java.util.NoSuchElementException;
import java.util.function.Consumer;

import com.hft.tradingengine.orderbook.model.Order;
import com.hft.tradingengine.orderbook.model.PriceLevel;
import com.hft.tradingengine.orderbook.model.Side;

public interface OrderBookView {
    Order getOrder(long orderId) throws NoSuchElementException;

    PriceLevel getPriceLevel(long price, Side side) throws NoSuchElementException;
    
    long getBestBid();

    long getBestAsk();

    long getTotalOrderCount();

    void forEachPriceLevel(Side side, Consumer<PriceLevel> consumer);
}
