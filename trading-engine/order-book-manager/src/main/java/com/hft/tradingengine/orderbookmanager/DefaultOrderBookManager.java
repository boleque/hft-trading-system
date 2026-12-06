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

    private final Map<Long, OrderBookContext> contextByIntstrumentId;

    public void startSnapshotSync(
        long instrumentId, 
        long sequenceNumber, 
        long expectedOrderCount
    ) {
        if (expectedOrderCount < 0) {
            throw new IllegalArgumentException("Invalid order count");
        }

        OrderBookContext context = OrderBookContext.builder()
            .orderBook(orderBookFactory.create())
            .state(OrderBookState.SYNC_IN_PROGRESS)
            .lastSequenceNumber(sequenceNumber)
            .expectedOrderCount(expectedOrderCount)
            .build();

        contextByIntstrumentId.put(instrumentId, context);
    }

    public void addSnapshotOrder(
        long instrumentId, 
        long orderId, 
        long price, 
        long quantity, 
        Side side
    ) {
            OrderBookContext context = contextByIntstrumentId.get(instrumentId);
            if (Objects.isNull(context)) {
                return;
            }

            if (context.getState() != OrderBookState.SYNC_IN_PROGRESS) {
                if (context.getState() == OrderBookState.LIVE) {
                    context.setState(OrderBookState.OUT_OF_SYNC);
                }
                return;
            }

            try {
                OrderBook orderBook = context.getOrderBook();
                orderBook.addOrder(orderId, price, quantity, side);
            } catch (RuntimeException e) {
                context.setState(OrderBookState.OUT_OF_SYNC);
                throw e;
            }
        }

    @Override
    public void endSnapshotSync(long instrumentId, long sequenceNumber) {
        OrderBookContext context = contextByIntstrumentId.get(instrumentId);
        if (context == null) {
            return;
        }

        if (context.getState() != OrderBookState.SYNC_IN_PROGRESS) {
            if (context.getState() == OrderBookState.LIVE) {
                context.setState(OrderBookState.OUT_OF_SYNC);
            }
            return;
        }

        if (context.getLastSequenceNumber() != sequenceNumber) {
            context.setState(OrderBookState.OUT_OF_SYNC);
            return;
        }


        if (context.getOrderBook().getTotalOrderCount() != context.getExpectedOrderCount()) {
            context.setState(OrderBookState.OUT_OF_SYNC);
            return;
        }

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
        OrderBookContext context = contextByIntstrumentId.get(instrumentId);
        if (Objects.isNull(context)) {
            return;
        }

        if (!canApplyIncrementalUpdate(context, sequenceNumber)) {
            return;
        }

        try {
            OrderBook orderBook = context.getOrderBook();
            orderBook.addOrder(orderId, price, quantity, side);
            context.setLastSequenceNumber(sequenceNumber);
        } catch (RuntimeException e) {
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
        OrderBookContext context = contextByIntstrumentId.get(instrumentId);
        if (Objects.isNull(context)) {
            return;
        }

        if (!canApplyIncrementalUpdate(context, sequenceNumber)) {
            return;
        }

        try {
            OrderBook orderBook = context.getOrderBook();
            orderBook.modifyOrder(orderId, newQuantity);
            context.setLastSequenceNumber(sequenceNumber);
        } catch (RuntimeException e) {
            context.setState(OrderBookState.OUT_OF_SYNC);
            throw e;
        }

    }

    public void deleteOrder(
        long instrumentId,
        long sequenceNumber,
        long orderId
    ) {
        OrderBookContext context = contextByIntstrumentId.get(instrumentId);
        if (Objects.isNull(context)) {
            return;
        }

        if (!canApplyIncrementalUpdate(context, sequenceNumber)) {
            return;
        }

        try {
            OrderBook orderBook = context.getOrderBook();
            orderBook.deleteOrder(orderId);
            context.setLastSequenceNumber(sequenceNumber);
        } catch (RuntimeException e) {
            context.setState(OrderBookState.OUT_OF_SYNC);
            throw e;
        }
    }

    private OrderBookContext getOrderBookContextOrThrow(long instrumentId) throws IllegalArgumentException{
        OrderBookContext context = contextByIntstrumentId.get(instrumentId);
            if (Objects.isNull(context)) {
                throw new IllegalArgumentException("Invalid order instrument id " + instrumentId);
            }

        return context;
    }

    private boolean canApplyIncrementalUpdate(OrderBookContext orderBookContext, long sequenceNumber) {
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
