public class TreeOrderBook implements OrderBook{

    private final NavigableMap<Long, PriceLevel> bidsPriceLevelsMap = new TreeMap<>(Comparator.reverseOrder());

    private final NavigableMap<Long, PriceLevel> asks = new TreeMap<>();

    private final Map<Long, Order> ordersById = new HashMap<>();

    @Override
    public void addOrder(long orderId, long price, long quantity, Side side) {
        if (ordersById.containsKey(orderId)) {
            throw new IllegalArgumentException("Order with ID " + orderId + " already exists.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        
        NavigatableMap<Long, PriceLevel> priceLevels = getPriceLevels(side);
        
        priceLevels.get(price).ifPresentOrElse(
            priceLevel -> {
                priceLevel.setQuantity(priceLevel.getQuantity() + quantity);
            },
            () -> {
                PriceLevel newPriceLevel = new PriceLevel(price, quantity);
                priceLevels.put(price, newPriceLevel);
            }
        );

        ordersById.put(orderId, new Order(orderId, price, side, quantity));
    }

    private NavigableMap<Long, PriceLevel> getPriceLevels(Side side) {
        switch (side) {
            case BID:
                return bids;
            case ASK:
                return asks;
            default:
                throw new IllegalArgumentException("Invalid side: " + side);
        }
    }

}
