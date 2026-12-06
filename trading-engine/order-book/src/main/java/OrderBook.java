import model.Side;
import model.Order;
import model.PriceLevel;

import java.util.NoSuchElementException;

public interface OrderBook extends OrderBookView {
    void addOrder(long orderId, long price, long quantity, Side side);

    Order getOrder(long orderId) throws NoSuchElementException;

    PriceLevel getPriceLevel(long price, Side side) throws NoSuchElementException;

    void modifyOrder(long orderId, long newQuantity);

    void deleteOrder(long orderId);
}
