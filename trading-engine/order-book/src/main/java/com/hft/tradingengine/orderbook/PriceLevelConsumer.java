package com.hft.tradingengine.orderbook;

import com.hft.tradingengine.orderbook.model.Side;

public interface PriceLevelConsumer {
    void accept(Side side, long price);
}
