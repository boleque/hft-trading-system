import org.junit.jupiter.api.Test;

import model.Order;
import model.Side;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
        orderBook.addOrder(orderId, 200L, 100L, Side.BID);


    }
    // Future test cases can cover:
    // - adding bid and ask orders;
    // - modifying an existing order;
    // - deleting an order;
    // - aggregating quantities on the same price level;
    // - rejecting duplicate or invalid orders.
}
