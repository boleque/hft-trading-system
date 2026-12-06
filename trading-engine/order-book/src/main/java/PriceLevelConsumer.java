import model.Side;

public interface PriceLevelConsumer {
    void accept(Side side, long price);
}
