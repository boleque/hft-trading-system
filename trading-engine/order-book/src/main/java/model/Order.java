import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Order {
    private final long orderId;
    private final long price;
    private final Side side;

    @Setter
    private final long quantity;
}
