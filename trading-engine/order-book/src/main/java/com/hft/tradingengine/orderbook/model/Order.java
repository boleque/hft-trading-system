package com.hft.tradingengine.orderbook.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@AllArgsConstructor
public class Order {
    private final long orderId;
    private final long price;
    private final Side side;

    @Setter
    private long quantity;
}
