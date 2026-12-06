import org.junit.jupiter.api.Test;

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

    // Future test cases can cover:
    // - adding bid and ask orders;
    // - modifying an existing order;
    // - deleting an order;
    // - aggregating quantities on the same price level;
    // - rejecting duplicate or invalid orders.
}
