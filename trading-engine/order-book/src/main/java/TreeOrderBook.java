import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.TreeMap;
import java.util.Comparator;
import java.util.function.Consumer;

import model.Order;
import model.PriceLevel;
import model.Side;

public final class TreeOrderBook implements OrderBook {

    private final NavigableMap<Long, PriceLevel> bidsPriceLevelsMap = new TreeMap<>(Comparator.reverseOrder());

    private final NavigableMap<Long, PriceLevel> asksPriceLevelsMap = new TreeMap<>();

    private final Map<Long, Order> ordersById = new HashMap<>();

    public Order getOrderById(long orderId) {
        return null;
    }

    @Override
    public long getBestBid() {
        return bidsPriceLevelsMap.isEmpty() ? 0L : bidsPriceLevelsMap.firstKey();
    }

    @Override
    public long getBestAsk() {
        return asksPriceLevelsMap.isEmpty() ? 0L : asksPriceLevelsMap.firstKey();
    }

    @Override
    public Order getOrder(long orderId) throws NoSuchElementException {
        Order order = ordersById.get(orderId);
        if (Objects.isNull(order)) {
            throw new NoSuchElementException("Order with ID " + orderId + " does not exist.");
        }
        return order;
    }

    public PriceLevel getPriceLevel(long price, Side side) throws NoSuchElementException {
        NavigableMap<Long, PriceLevel> priceLevelsMap = getPriceLevels(side);
        PriceLevel priceLevel = priceLevelsMap.get(price);
        if (Objects.isNull(priceLevel)) {
            throw new NoSuchElementException("Price level for price " + price + " does not exist.");
        }

        return priceLevel;
    }

    @Override
    public void forEachPriceLevel(Side side, Consumer<PriceLevel> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
    }

    @Override
    public void addOrder(long orderId, long price, long quantity, Side side) {
        if (Objects.isNull(side)) {
            throw new IllegalArgumentException("Side must be null");
        }
        
        if (ordersById.containsKey(orderId)) {
            throw new IllegalArgumentException("Order with ID " + orderId + " already exists.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        
        NavigableMap<Long, PriceLevel> priceLevels = getPriceLevels(side);
        PriceLevel priceLevel = priceLevels.get(price);
        if (priceLevel == null) {
            priceLevels.put(price, new PriceLevel(price, quantity));
        } else {
            priceLevel.setQuantity(priceLevel.getQuantity() + quantity);
        }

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
        
        NavigableMap<Long, PriceLevel> priceLevels = getPriceLevels(order.getSide());
        PriceLevel priceLevel = priceLevels.get(order.getPrice());
        if (priceLevel == null) {
            throw new IllegalStateException("Price level not found for existing order.");
        }

        long oldQuantity = order.getQuantity();
        priceLevel.setQuantity(priceLevel.getQuantity() - oldQuantity + newQuantity);
        order.setQuantity(newQuantity);
    }

    @Override
    public void deleteOrder(long orderId) {
        Order order = ordersById.remove(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order with ID " + orderId + " does not exist.");
        }

        NavigableMap<Long, PriceLevel> priceLevels = getPriceLevels(order.getSide());
        PriceLevel priceLevel = priceLevels.get(order.getPrice());
        if (priceLevel == null) {
            throw new IllegalStateException("Price level not found for existing order.");
        }

        long newQuantity = priceLevel.getQuantity() - order.getQuantity();
        if (newQuantity <= 0) {
            priceLevels.remove(order.getPrice());
        } else {
            priceLevel.setQuantity(newQuantity);
        }
    }

    private NavigableMap<Long, PriceLevel> getPriceLevels(Side side) {
        switch (side) {
            case BID:
                return bidsPriceLevelsMap;
            case ASK:
                return asksPriceLevelsMap;
            default:
                throw new IllegalArgumentException("Invalid side: " + side);
        }
    }
}
