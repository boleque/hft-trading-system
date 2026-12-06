package com.hft.tradingengine.orderbookmanager;

import java.util.Map;
import java.util.Objects;

import com.hft.tradingengine.orderbook.OrderBook;
import com.hft.tradingengine.orderbookmanager.model.OrderBookContext;
import com.hft.tradingengine.orderbookmanager.model.OrderBookState;

import lombok.RequiredArgsConstructor;
import com.hft.tradingengine.orderbook.model.Side;


@RequiredArgsConstructor
public class DefaultOrderBookManager implements OrderBookManager {

    private final OrderBookFactory orderBookFactory;

    private final Map<Long, OrderBookContext> orderBookContextByIntstrumentId;

    public void startSnapshotSync(
        long instrumentId, 
        long sequenceNumber, 
        long expectedOrdersCount
    ) {
        if (expectedOrdersCount < 0) {
            throw new IllegalArgumentException("Invalid order count");
        }

        if (orderBookContextByIntstrumentId.containsKey(instrumentId)) {
            return;
        }

        OrderBookContext context = OrderBookContext.builder()
            .orderBook(orderBookFactory.create())
            .state(OrderBookState.SYNC_IN_PROGRESS)
            .lastSequenceNumber(sequenceNumber)
            .expectedOrdersCounts(expectedOrdersCount)
            .build();

        orderBookContextByIntstrumentId.put(instrumentId, context);
    }

    public void addSnapshotOrder(
        long instrumentId, 
        long orderId, 
        long price, 
        long quantity, 
        Side side
    ) {
            OrderBookContext context = orderBookContextByIntstrumentId.get(instrumentId);
            if (Objects.isNull(context)) {
                return;
            }

            try {
                OrderBook orderBook = context.getOrderBook();
                orderBook.addOrder(orderId, price, quantity, side);
            } catch (Exception e) {
                context.setState(OrderBookState.OUT_OF_SYNC);
                throw e;
            }
        }

    public void endSnapshotSync(long instrumentId, long sequenceNumber) {
        OrderBookContext context = getOrderBookContextOrThrow(instrumentId);
        context.setState(OrderBookState.LIVE);
    }

    // Incremental updates

    public void addOrder(
        long instrumentId, 
        long sequenceNumber, 
        long orderId, 
        long price, 
        long quantity, 
        Side side
    ) {
        OrderBookContext context = orderBookContextByIntstrumentId.get(instrumentId);
        if (Objects.isNull(context)) {
            return;
        }

        if (!validateIncrementalUpdate(context, sequenceNumber)) {
            return;
        }

        try {
            OrderBook orderBook = context.getOrderBook();
            orderBook.addOrder(orderId, price, quantity, side);
            context.setLastSequenceNumber(sequenceNumber);
        } catch (Exception e) {
            context.setState(OrderBookState.OUT_OF_SYNC);
            throw e;
        }
    }

    public void modifyOrder(
        long instrumentId, 
        long sequenceNumber, 
        long orderId, 
        long newQuantity
    ) {
        OrderBookContext context = orderBookContextByIntstrumentId.get(instrumentId);
        if (Objects.isNull(context)) {
            return;
        }

        if (!validateIncrementalUpdate(context, sequenceNumber)) {
            return;
        }

        try {
            OrderBook orderBook = context.getOrderBook();
            orderBook.modifyOrder(orderId, newQuantity);
            context.setLastSequenceNumber(sequenceNumber);
        } catch (Exception e) {
            context.setState(OrderBookState.OUT_OF_SYNC);
            throw e;
        }

    }

    public void deleteOrder(
        long instrumentId,
        long sequenceNumber,
        long orderId
    ) {
        OrderBookContext context = orderBookContextByIntstrumentId.get(instrumentId);
        if (Objects.isNull(context)) {
            return;
        }

        if (!validateIncrementalUpdate(context, sequenceNumber)) {
            return;
        }

        try {
            OrderBook orderBook = context.getOrderBook();
            orderBook.deleteOrder(orderId);
            context.setLastSequenceNumber(sequenceNumber);
        } catch (Exception e) {
            context.setState(OrderBookState.OUT_OF_SYNC);
            throw e;
        }
    }

    private OrderBookContext getOrderBookContextOrThrow(long instrumentId) throws IllegalArgumentException{
        OrderBookContext context = orderBookContextByIntstrumentId.get(instrumentId);
            if (Objects.isNull(context)) {
                throw new IllegalArgumentException("Invalid order instrument id " + instrumentId);
            }

        return context;
    }

    private boolean validateIncrementalUpdate(OrderBookContext orderBookContext, long sequenceNumber) {
        if (orderBookContext.getState() != OrderBookState.LIVE) {
            return false;
        }

        long lastSequenceNumber = orderBookContext.getLastSequenceNumber();

        if (lastSequenceNumber + 1 != sequenceNumber) {
            orderBookContext.setState(OrderBookState.OUT_OF_SYNC);
            return false;
        }

        return true;
    }
}
