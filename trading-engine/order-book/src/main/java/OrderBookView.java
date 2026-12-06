import java.util.function.Consumer;

import model.PriceLevel;
import model.Side;

public interface OrderBookView {
    long getBestBid();

    long getBestAsk();

    void forEachPriceLevel(Side side, Consumer<PriceLevel> consumer);
}
