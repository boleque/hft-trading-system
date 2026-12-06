import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import model.Order;
import model.PriceLevel;
import model.Side;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TreeOrderBookTest extends OrderBookContractTest {

    private static final long ORDER_ID = 1L;
    private static final long PRICE = 1000L;
    private static final long QUANTITY = 20L;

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

    @ParameterizedTest(name = "should successfully add {0} order")
    @EnumSource(Side.class)
    void shouldSuccessfullyAddOrder(Side side) {
        orderBook.addOrder(ORDER_ID, PRICE, QUANTITY, side);
        Order addedOrder = orderBook.getOrder(ORDER_ID);

        assertAll(
                () -> assertEquals(ORDER_ID, addedOrder.getOrderId()),
                () -> assertEquals(PRICE, addedOrder.getPrice()),
                () -> assertEquals(QUANTITY, addedOrder.getQuantity()),
                () -> assertEquals(side, addedOrder.getSide()),
                () -> assertEquals(side == Side.BID ? PRICE : 0L, orderBook.getBestBid()),
                () -> assertEquals(side == Side.ASK ? PRICE : 0L, orderBook.getBestAsk())
        );
    }

    @Test
    void shouldSuccessfullyModifyExistingOrder() {
        long price = 100L;
        long quantity = 100L;
        long newQuantity = 50L;

        orderBook.addOrder(ORDER_ID, price, quantity, Side.BID);
        Order order = orderBook.getOrder(ORDER_ID);

        orderBook.modifyOrder(ORDER_ID, newQuantity);
        PriceLevel modifiedPriceLevel = orderBook.getPriceLevel(price, Side.BID);

        assertAll(
                () -> assertEquals(newQuantity, order.getQuantity()),
                () -> assertEquals(newQuantity, modifiedPriceLevel.getQuantity())
        );
    }

    @Test
    void shouldSuccessfullyDeleteOrder() {
        orderBook.addOrder(ORDER_ID, PRICE, QUANTITY, Side.ASK);
        assertNotNull(orderBook.getOrder(ORDER_ID));

        orderBook.deleteOrder(ORDER_ID);

        assertThrows(NoSuchElementException.class, () -> orderBook.getOrder(ORDER_ID));
    }

    @Test
    void shouldThrowExceptionWhenOrderAlreadyExists() {
        orderBook.addOrder(ORDER_ID, PRICE, QUANTITY, Side.ASK);

        assertThrows(IllegalArgumentException.class,
                () -> orderBook.addOrder(ORDER_ID, PRICE, QUANTITY, Side.ASK));
    }

    @Test
    void shouldThrowExceptionWhenOrderQuantityIsNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> orderBook.addOrder(ORDER_ID, PRICE, -QUANTITY, Side.BID));
    }
}
