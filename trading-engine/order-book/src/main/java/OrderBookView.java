public interface OrderBookView {
    long getBestBid();

    long getBestAsk();

    Order getBestAskOrder();

    PriceLevel getPriceLevel(long price, Side side);

    void forEachPriceLevel(Side side, Consumer<PriceLevel> consumer);
}
