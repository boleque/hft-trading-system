package com.hft.tradingengine.orderbookmanager;

import java.util.Map;
import com.hft.tradingengine.orderbookmanager.model.OrderBookContext;
import lombok.RequiredArgsConstructor;
import com.hft.tradingengine.orderbook.model.Side;


@RequiredArgsConstructor
public class DefaultOrderBookManager implements OrderBookManager {

    private final OrderBookFactory orderBookFactory;

    private final Map<Long, OrderBookContext> orderBookContextByIntstrumentId;

    public void startSnapshotSync(long instrumentId, long sequenceNumber, long expectedOrdersCount) {
        if (expectedOrdersCount < 0) {
            throw new IllegalArgumentException("Invalid order count");
        }

        OrderBookContext context = new OrderBookContext(

        );

    }

    public void addSnapshotOrder(long instrumentId, long sequenceNumber, long price, long quantity, Side side) {}

    public void endSnapshotSync(long instrumentId, long sequenceNumber) {}

    // Incremental updates

    public void addOrder(long instrumentId, long sequenceNumber, long orderId, long price, long quantity, Side side) {}

    public void modifyOrder(long instrumentId, long sequenceNumber, long orderId, long newQuantity) {}

    public void deleteOrder(
        long instrumentId,
        long sequenceNumber,
        long orderId
    ) {}
}
