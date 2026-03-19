package quickcommerce.repository;

import quickcommerce.models.Order;

import java.util.concurrent.ConcurrentHashMap;

public class OrderDBRepo {
    private final ConcurrentHashMap<String, Order> concurrentHashMap;
    private static volatile OrderDBRepo instance = null;

    private OrderDBRepo() {
        concurrentHashMap = new ConcurrentHashMap<>();
    }

    public static OrderDBRepo getInstance() {
        if(instance==null) {
            synchronized (OrderDBRepo.class) {
                if(instance==null) {
                    instance = new OrderDBRepo();
                }
            }
        }
        return instance;
    }

    public void saveOrder(Order order) {
        concurrentHashMap.put(order.getOrderId(), order);
    }

    public Order getOrder(String id) {
        return concurrentHashMap.get(id);
    }

    public ConcurrentHashMap<String, Order> getMap() {
        return concurrentHashMap;
    }
}
