package com.hft.tradingengine.orderbook;

import java.util.function.Consumer;

import com.hft.tradingengine.orderbook.model.PriceLevel;
import com.hft.tradingengine.orderbook.model.Side;

public interface OrderBookView {
    long getBestBid();

    long getBestAsk();

    void forEachPriceLevel(Side side, Consumer<PriceLevel> consumer);
}
