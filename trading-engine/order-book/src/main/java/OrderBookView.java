public interface OrderBookView {
    long getBestBid();

    long getBestAsk();

    void forEachPriceLevel(Side side, Consumer<PriceLevel> consumer);
}
