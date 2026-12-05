public interface OrderBookView {
    long getBestBid();
    long getBestAsk();
    Order getBestAskOrder(); 

}
