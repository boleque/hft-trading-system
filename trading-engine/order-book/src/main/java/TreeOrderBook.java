public class TreeOrderBook implements OrderBook{

    private final NavigableMap<Long, PriceLevel> bids = new TreeMap<>(Comparator.reverseOrder());

    private final NavigableMap<Long, PriceLevel> asks = new TreeMap<>();

    private final Map<Long, Order> orders = new HashMap<>();
}
