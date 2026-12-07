package com.hft.tradingengine.orderbookmanager;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.hft.tradingengine.orderbook.OrderBook;
import com.hft.tradingengine.orderbook.TreeOrderBook;
import com.hft.tradingengine.orderbook.model.Side;
import com.hft.tradingengine.orderbookmanager.model.OrderBookContext;
import com.hft.tradingengine.orderbookmanager.model.OrderBookState;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DefaultOrderBookManagerTest {

    private static final long INSTRUMENT_ID = 1L;
    private static final long SEQUENCE_NUMBER = 100L;
    private static final long EXPECTED_ORDER_COUNT = 2L;
    private static final long ORDER_ID = 10L;
    private static final long SECOND_ORDER_ID = 11L;
    private static final long NEW_ORDER_ID = 12L;
    private static final long BID_PRICE = 1000L;
    private static final long ASK_PRICE = 1100L;
    private static final long QUANTITY = 20L;

    private Map<Long, OrderBookContext> contextsByInstrumentId;
    private DefaultOrderBookManager orderBookManager;

    @BeforeEach
    void setUp() {
        contextsByInstrumentId = new HashMap<>();
        orderBookManager = new DefaultOrderBookManager(
                TreeOrderBook::new, contextsByInstrumentId);
    }

    @Test
    void shouldSuccessfullyStartSnapshotSync() {
        // Arrange
        long instrumentId = INSTRUMENT_ID;

        // Act
        orderBookManager.startSnapshotSync(
                instrumentId, SEQUENCE_NUMBER, EXPECTED_ORDER_COUNT);

        // Assert
        OrderBookContext context = contextsByInstrumentId.get(instrumentId);
        assertNotNull(context);
        assertAll(
                () -> assertNotNull(context.getOrderBook()),
                () -> assertEquals(OrderBookState.SYNC_IN_PROGRESS, context.getState()),
                () -> assertEquals(SEQUENCE_NUMBER, context.getLastSequenceNumber()),
                () -> assertEquals(EXPECTED_ORDER_COUNT, context.getExpectedOrderCount())
        );
    }

    @Test
    void shouldSuccessfullyAddSnapshot() {
        orderBookManager.startSnapshotSync(
                INSTRUMENT_ID, SEQUENCE_NUMBER, EXPECTED_ORDER_COUNT);

        orderBookManager.addSnapshot(INSTRUMENT_ID, ORDER_ID, BID_PRICE, QUANTITY, Side.BID);

        OrderBookContext context = contextsByInstrumentId.get(INSTRUMENT_ID);
        OrderBook orderBook = context.getOrderBook();
        assertAll(
                () -> assertEquals(OrderBookState.SYNC_IN_PROGRESS, context.getState()),
                () -> assertEquals(SEQUENCE_NUMBER, context.getLastSequenceNumber()),
                () -> assertEquals(EXPECTED_ORDER_COUNT, context.getExpectedOrderCount()),
                () -> assertEquals(1L, orderBook.getTotalOrderCount()),
                () -> assertEquals(ORDER_ID, orderBook.getOrder(ORDER_ID).getOrderId()),
                () -> assertEquals(BID_PRICE, orderBook.getOrder(ORDER_ID).getPrice()),
                () -> assertEquals(QUANTITY, orderBook.getOrder(ORDER_ID).getQuantity()),
                () -> assertEquals(Side.BID, orderBook.getOrder(ORDER_ID).getSide()),
                () -> assertEquals(QUANTITY, orderBook.getPriceLevel(BID_PRICE, Side.BID).getQuantity()),
                () -> assertEquals(BID_PRICE, orderBook.getBestBid()),
                () -> assertEquals(0L, orderBook.getBestAsk())
        );
    }

    @Test
    void shouldSuccessfullyEndSnapshotSync() {
        startSnapshotWithOrders();

        orderBookManager.endSnapshotSync(INSTRUMENT_ID);

        OrderBookContext context = contextsByInstrumentId.get(INSTRUMENT_ID);
        assertAll(
                () -> assertEquals(OrderBookState.LIVE, context.getState()),
                () -> assertEquals(SEQUENCE_NUMBER, context.getLastSequenceNumber()),
                () -> assertEquals(EXPECTED_ORDER_COUNT, context.getExpectedOrderCount()),
                this::assertSnapshotOrdersUnchanged
        );
    }

    @Test
    void shouldSuccessfullyAddOrder() {
        completeSnapshotSync();
        long newPrice = BID_PRICE + 10L;

        orderBookManager.addOrder(
                INSTRUMENT_ID, SEQUENCE_NUMBER + 1, NEW_ORDER_ID, newPrice, QUANTITY, Side.BID);

        OrderBookContext context = contextsByInstrumentId.get(INSTRUMENT_ID);
        OrderBook orderBook = context.getOrderBook();
        assertAll(
                () -> assertEquals(OrderBookState.LIVE, context.getState()),
                () -> assertEquals(SEQUENCE_NUMBER + 1, context.getLastSequenceNumber()),
                () -> assertEquals(3L, orderBook.getTotalOrderCount()),
                () -> assertEquals(NEW_ORDER_ID, orderBook.getOrder(NEW_ORDER_ID).getOrderId()),
                () -> assertEquals(newPrice, orderBook.getOrder(NEW_ORDER_ID).getPrice()),
                () -> assertEquals(QUANTITY, orderBook.getOrder(NEW_ORDER_ID).getQuantity()),
                () -> assertEquals(Side.BID, orderBook.getOrder(NEW_ORDER_ID).getSide()),
                () -> assertEquals(QUANTITY, orderBook.getPriceLevel(newPrice, Side.BID).getQuantity()),
                () -> assertEquals(newPrice, orderBook.getBestBid()),
                () -> assertEquals(ASK_PRICE, orderBook.getBestAsk()),
                () -> assertEquals(QUANTITY, orderBook.getOrder(ORDER_ID).getQuantity()),
                () -> assertEquals(QUANTITY, orderBook.getOrder(SECOND_ORDER_ID).getQuantity())
        );
    }

    @Test
    void shouldSuccessfullyModifyOrder() {
        completeSnapshotSync();
        long newQuantity = 40L;

        orderBookManager.modifyOrder(INSTRUMENT_ID, SEQUENCE_NUMBER + 1, ORDER_ID, newQuantity);

        OrderBookContext context = contextsByInstrumentId.get(INSTRUMENT_ID);
        OrderBook orderBook = context.getOrderBook();
        assertAll(
                () -> assertEquals(OrderBookState.LIVE, context.getState()),
                () -> assertEquals(SEQUENCE_NUMBER + 1, context.getLastSequenceNumber()),
                () -> assertEquals(EXPECTED_ORDER_COUNT, orderBook.getTotalOrderCount()),
                () -> assertEquals(newQuantity, orderBook.getOrder(ORDER_ID).getQuantity()),
                () -> assertEquals(newQuantity, orderBook.getPriceLevel(BID_PRICE, Side.BID).getQuantity()),
                () -> assertEquals(QUANTITY, orderBook.getOrder(SECOND_ORDER_ID).getQuantity()),
                () -> assertEquals(QUANTITY, orderBook.getPriceLevel(ASK_PRICE, Side.ASK).getQuantity()),
                () -> assertEquals(BID_PRICE, orderBook.getBestBid()),
                () -> assertEquals(ASK_PRICE, orderBook.getBestAsk())
        );
    }

    @Test
    void shouldSuccessfullyDeleteOrder() {
        completeSnapshotSync();

        orderBookManager.deleteOrder(INSTRUMENT_ID, SEQUENCE_NUMBER + 1, ORDER_ID);

        OrderBookContext context = contextsByInstrumentId.get(INSTRUMENT_ID);
        OrderBook orderBook = context.getOrderBook();
        assertAll(
                () -> assertEquals(OrderBookState.LIVE, context.getState()),
                () -> assertEquals(SEQUENCE_NUMBER + 1, context.getLastSequenceNumber()),
                () -> assertEquals(1L, orderBook.getTotalOrderCount()),
                () -> assertThrows(NoSuchElementException.class, () -> orderBook.getOrder(ORDER_ID)),
                () -> assertThrows(NoSuchElementException.class,
                        () -> orderBook.getPriceLevel(BID_PRICE, Side.BID)),
                () -> assertEquals(QUANTITY, orderBook.getOrder(SECOND_ORDER_ID).getQuantity()),
                () -> assertEquals(QUANTITY, orderBook.getPriceLevel(ASK_PRICE, Side.ASK).getQuantity()),
                () -> assertEquals(0L, orderBook.getBestBid()),
                () -> assertEquals(ASK_PRICE, orderBook.getBestAsk())
        );
    }

    @Test
    void shouldFailStartSyncBecauseNegativeOrderCount() {
        assertThrows(IllegalArgumentException.class,
                () -> orderBookManager.startSnapshotSync(INSTRUMENT_ID, SEQUENCE_NUMBER, -1L));

        assertTrue(contextsByInstrumentId.isEmpty());
    }

    @Test
    void shouldFailAddSnapShotAndMarkAsOutOfSync() {
        startSnapshotWithOrders();

        assertThrows(IllegalArgumentException.class,
                () -> orderBookManager.addSnapshot(
                        INSTRUMENT_ID, ORDER_ID, BID_PRICE + 10L, QUANTITY + 10L, Side.ASK));

        assertOutOfSyncWithoutApplyingUpdate();
    }

    @Test
    void shouldFailEndSnapShotAndMarkAsOutOfSync() {
        orderBookManager.startSnapshotSync(
                INSTRUMENT_ID, SEQUENCE_NUMBER, EXPECTED_ORDER_COUNT);
        orderBookManager.addSnapshot(INSTRUMENT_ID, ORDER_ID, BID_PRICE, QUANTITY, Side.BID);

        orderBookManager.endSnapshotSync(INSTRUMENT_ID);

        OrderBookContext context = contextsByInstrumentId.get(INSTRUMENT_ID);
        assertAll(
                () -> assertEquals(OrderBookState.OUT_OF_SYNC, context.getState()),
                () -> assertEquals(SEQUENCE_NUMBER, context.getLastSequenceNumber()),
                () -> assertEquals(EXPECTED_ORDER_COUNT, context.getExpectedOrderCount()),
                () -> assertEquals(1L, context.getOrderBook().getTotalOrderCount()),
                () -> assertEquals(QUANTITY, context.getOrderBook().getOrder(ORDER_ID).getQuantity()),
                () -> assertEquals(BID_PRICE, context.getOrderBook().getBestBid())
        );
    }

    @Test
    void shouldFailAddOrderAndMarkAsOutOfSyncSnapshotSyncInProgress() {
        startSnapshotWithOrders();

        orderBookManager.addOrder(
                INSTRUMENT_ID, SEQUENCE_NUMBER + 1, NEW_ORDER_ID, BID_PRICE + 10L, QUANTITY, Side.BID);

        assertOutOfSyncWithoutApplyingUpdate();
        assertThrows(NoSuchElementException.class,
                () -> contextsByInstrumentId.get(INSTRUMENT_ID).getOrderBook().getOrder(NEW_ORDER_ID));
    }

    @Test
    void shouldFailAddOrderAndMarkAsOutOfSyncOrderNotSequential() {
        completeSnapshotSync();

        orderBookManager.addOrder(
                INSTRUMENT_ID, SEQUENCE_NUMBER + 2, NEW_ORDER_ID, BID_PRICE + 10L, QUANTITY, Side.BID);

        assertOutOfSyncWithoutApplyingUpdate();
        assertThrows(NoSuchElementException.class,
                () -> contextsByInstrumentId.get(INSTRUMENT_ID).getOrderBook().getOrder(NEW_ORDER_ID));
    }

    @Test
    void shouldFailModifyOrderAndMarkAsOutOfSyncSnapshotSyncInProgress() {
        startSnapshotWithOrders();

        orderBookManager.modifyOrder(INSTRUMENT_ID, SEQUENCE_NUMBER + 1, ORDER_ID, QUANTITY + 10L);

        assertOutOfSyncWithoutApplyingUpdate();
    }

    @Test
    void shouldFailModifyOrderAndMarkAsOutOfSyncOrderNotSequential() {
        completeSnapshotSync();

        orderBookManager.modifyOrder(INSTRUMENT_ID, SEQUENCE_NUMBER + 2, ORDER_ID, QUANTITY + 10L);

        assertOutOfSyncWithoutApplyingUpdate();
    }

    @Test
    void shouldFailDeleteOrderAndMarkAsOutOfSyncSnapshotSyncInProgress() {
        startSnapshotWithOrders();

        orderBookManager.deleteOrder(INSTRUMENT_ID, SEQUENCE_NUMBER + 1, ORDER_ID);

        assertOutOfSyncWithoutApplyingUpdate();
    }

    @Test
    void shouldFailDeleteOrderAndMarkAsOutOfSyncOrderNotSequential() {
        completeSnapshotSync();

        orderBookManager.deleteOrder(INSTRUMENT_ID, SEQUENCE_NUMBER + 2, ORDER_ID);

        assertOutOfSyncWithoutApplyingUpdate();
    }

    private void startSnapshotWithOrders() {
        orderBookManager.startSnapshotSync(
                INSTRUMENT_ID, SEQUENCE_NUMBER, EXPECTED_ORDER_COUNT);
        orderBookManager.addSnapshot(INSTRUMENT_ID, ORDER_ID, BID_PRICE, QUANTITY, Side.BID);
        orderBookManager.addSnapshot(INSTRUMENT_ID, SECOND_ORDER_ID, ASK_PRICE, QUANTITY, Side.ASK);
    }

    private void completeSnapshotSync() {
        startSnapshotWithOrders();
        orderBookManager.endSnapshotSync(INSTRUMENT_ID);
        assertEquals(OrderBookState.LIVE, contextsByInstrumentId.get(INSTRUMENT_ID).getState());
    }

    private void assertOutOfSyncWithoutApplyingUpdate() {
        OrderBookContext context = contextsByInstrumentId.get(INSTRUMENT_ID);
        assertAll(
                () -> assertEquals(OrderBookState.OUT_OF_SYNC, context.getState()),
                () -> assertEquals(SEQUENCE_NUMBER, context.getLastSequenceNumber()),
                () -> assertEquals(EXPECTED_ORDER_COUNT, context.getExpectedOrderCount()),
                this::assertSnapshotOrdersUnchanged
        );
    }

    private void assertSnapshotOrdersUnchanged() {
        OrderBook orderBook = contextsByInstrumentId.get(INSTRUMENT_ID).getOrderBook();
        assertAll(
                () -> assertEquals(EXPECTED_ORDER_COUNT, orderBook.getTotalOrderCount()),
                () -> assertEquals(ORDER_ID, orderBook.getOrder(ORDER_ID).getOrderId()),
                () -> assertEquals(BID_PRICE, orderBook.getOrder(ORDER_ID).getPrice()),
                () -> assertEquals(QUANTITY, orderBook.getOrder(ORDER_ID).getQuantity()),
                () -> assertEquals(Side.BID, orderBook.getOrder(ORDER_ID).getSide()),
                () -> assertEquals(SECOND_ORDER_ID, orderBook.getOrder(SECOND_ORDER_ID).getOrderId()),
                () -> assertEquals(ASK_PRICE, orderBook.getOrder(SECOND_ORDER_ID).getPrice()),
                () -> assertEquals(QUANTITY, orderBook.getOrder(SECOND_ORDER_ID).getQuantity()),
                () -> assertEquals(Side.ASK, orderBook.getOrder(SECOND_ORDER_ID).getSide()),
                () -> assertEquals(QUANTITY, orderBook.getPriceLevel(BID_PRICE, Side.BID).getQuantity()),
                () -> assertEquals(QUANTITY, orderBook.getPriceLevel(ASK_PRICE, Side.ASK).getQuantity()),
                () -> assertEquals(BID_PRICE, orderBook.getBestBid()),
                () -> assertEquals(ASK_PRICE, orderBook.getBestAsk())
        );
    }
}
