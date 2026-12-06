public final class TreeOrderBook implements OrderBook {

    private final NavigableMap<Long, PriceLevel> bidsPriceLevelsMap = new TreeMap<>(Comparator.reverseOrder());

    private final NavigableMap<Long, PriceLevel> asks = new TreeMap<>();

    private final Map<Long, Order> ordersById = new HashMap<>();

    private PriceLevel bestBidPriceLevel;

    private PriceLevel bestAskPriceLevel;

    @Override
    long getBestBid() {
        return bestBidPriceLevel != null ? bestBidPriceLevel.getPrice() : 0L;
    }

    @Override
    long getBestAsk() {
        return bestAskPriceLevel != null ? bestAskPriceLevel.getPrice() : 0L;
    }

    void forEachPriceLevel(Side side, Consumer<PriceLevel> consumer) {
        
    }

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

    @Override
    public void modifyOrder(long orderId, long newQuantity) {
        if (newQuantity <= 0) {
            throw new IllegalArgumentException("New quantity must be greater than zero.");
        }

        Order order = ordersById.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order with ID " + orderId + " does not exist.");
        }
        
        NavigatableMap<Long, PriceLevel> priceLevels = getPriceLevels(order.getSide());
        priceLevels.get(order.getPrice()).ifPresentOrElse(
            priceLevel -> {
                long oldQuantity = order.getQuantity();
                priceLevel.setQuantity(priceLevel.getQuantity() - oldQuantity + newQuantity);
                order.setQuantity(newQuantity);
            },
            () -> {
                throw new IllegalStateException("Price level not found for existing order.");
            }
        );

        order.setQuantity(newQuantity);
    }

    @Override
    void deleteOrder(long orderId) {
        Order order = ordersById.remove(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order with ID " + orderId + " does not exist.");
        }

        NavigatableMap<Long, PriceLevel> priceLevels = getPriceLevels(order.getSide());
        priceLevels.get(order.getPrice()).ifPresent(priceLevel -> {
            long newQuantity = priceLevel.getQuantity() - order.getQuantity();
            if (newQuantity <= 0) {
                priceLevels.remove(order.getPrice());
            } else {
                priceLevel.setQuantity(newQuantity);
            }
        });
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
