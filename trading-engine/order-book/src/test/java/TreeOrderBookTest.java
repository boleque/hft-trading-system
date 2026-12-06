import org.junit.jupiter.api.Test;

import model.Order;
import model.PriceLevel;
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
        long price = 100L;
        long quantity = 100L;
        long newQuantity = 50L;

        orderBook.addOrder(orderId, price, quantity, Side.BID);
        Order order = orderBook.getOrder(orderId);

        orderBook.modifyOrder(orderId, newQuantity);
        PriceLevel modifiedPriceLevel = orderBook.getPriceLevel(price, Side.BID);

        assertAll(
            () -> assertEquals(newQuantity, order.getQuantity()),
            () -> assertEquals(newQuantity, modifiedPriceLevel.getQuantity())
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

    @Test
    void shouldThrowExceptionThenOrderAlreadyExists() {
        long orderId = 1L;
        long price = 1000L;
        long quantity = 20L;
        
        orderBook.addOrder(orderId, price, quantity, Side.ASK);
        assertThrows(IllegalArgumentException.class, () -> orderBook.addOrder(orderId, price, quantity, Side.ASK));
    }

        @Test
    void shouldThrowExceptionThenOrderQuantityIsNegative() {
        long orderId = 1L;
        long price = 1000L;
        long quantity = -20L;
        
        assertThrows(IllegalArgumentException.class, () -> orderBook.addOrder(orderId, price, quantity, Side.BID));
    }
}
