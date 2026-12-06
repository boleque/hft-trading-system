import model.Side;

public interface OrderBook extends OrderBookView {
    void addOrder(long orderId, long price, long quantity, Side side);

    void modifyOrder(long orderId, long newQuantity);

    void deleteOrder(long orderId);
}
