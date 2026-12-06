import org.junit.jupiter.api.Test;

import model.Order;
import model.Side;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.NoSuchElementException;

public class TreeOrderBookTest extends OrderBookContractTest {

    @Override
    protected OrderBook createOrderBook() {
        return new TreeOrderBook();
    }

    @Test
    void shouldReturnZeroBestPricesForEmptyBook() {
        assertAll(
                () -> assertEquals(0L, orderBook.getBestBid()),
                () -> assertEquals(0L, orderBook.getBestAsk())
        );
    }

    @Test
    void shouldSuccessfullyAddBid() {
        long orderId = 1L;
        long price = 1000L;
        long quantity = 20L;
        
        orderBook.addOrder(orderId, price, quantity, Side.BID);
        Order addedOrder = orderBook.getOrder(orderId);

        assertAll(
            () -> assertEquals(orderId, addedOrder.getOrderId()),
            () -> assertEquals(price, addedOrder.getPrice()),
            () -> assertEquals(quantity, addedOrder.getQuantity()),
            () -> assertEquals(Side.BID, addedOrder.getSide()),
            () -> assertEquals(1000L, orderBook.getBestBid()),
            () -> assertEquals(0L, orderBook.getBestAsk())
        );
    }

    @Test
    void shouldSuccessfullyAddAsk() {
        long orderId = 1L;
        long price = 1000L;
        long quantity = 20L;
        
        orderBook.addOrder(orderId, price, quantity, Side.ASK);
        Order addedOrder = orderBook.getOrder(orderId);

        assertAll(
            () -> assertEquals(orderId, addedOrder.getOrderId()),
            () -> assertEquals(price, addedOrder.getPrice()),
            () -> assertEquals(quantity, addedOrder.getQuantity()),
            () -> assertEquals(Side.ASK, addedOrder.getSide()),
            () -> assertEquals(1000L, orderBook.getBestAsk()),
            () -> assertEquals(0L, orderBook.getBestBid())
        );
    }

    @Test
    void shouldSuccessfullyModifyExistingOrder() {
        long orderId = 1L;
        long quantity = 100L;
        long newQuantity = 50L;

        orderBook.addOrder(orderId, 200L, quantity, Side.BID);
        Order addedOrder = orderBook.getOrder(orderId);

        orderBook.modifyOrder(orderId, newQuantity);
        assertAll(
            () -> assertEquals(newQuantity, addedOrder.getQuantity())
        );
    }

    @Test 
    void shouldSuccessfullyDeleteOrder() {
        long orderId = 1L;
        long price = 1000L;
        long quantity = 20L;
        
        orderBook.addOrder(orderId, price, quantity, Side.ASK);
        assertNotNull(orderBook.getOrder(orderId));

        orderBook.deleteOrder(orderId);
        
        assertThrows(NoSuchElementException.class, () -> orderBook.getOrder(orderId));
    }

    
    // Future test cases can cover:
    // - adding bid and ask orders;
    // - modifying an existing order;
    // - deleting an order;
    // - aggregating quantities on the same price level;
    // - rejecting duplicate or invalid orders.
}
