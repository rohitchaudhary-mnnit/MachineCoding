package quickcommerce.repository;

import quickcommerce.models.Customer;

import java.util.concurrent.ConcurrentHashMap;

public class CustomerDBRepo {
    private final ConcurrentHashMap<String, Customer> concurrentHashMap;
    private static volatile CustomerDBRepo instance = null;

    private CustomerDBRepo() {
        this.concurrentHashMap = new ConcurrentHashMap<>();
    }

    public static CustomerDBRepo getInstance() {
        if(instance==null) {
            synchronized (CustomerDBRepo.class) {
                if(instance==null) {
                    instance = new CustomerDBRepo();
                }
            }
        }
        return instance;
    }

    public void saveCustomer(Customer customer) {
        concurrentHashMap.put(customer.getId(), customer);
    }

    public Customer getCustomer(String id) {
        return concurrentHashMap.get(id);
    }

    public ConcurrentHashMap<String, Customer> getMap() {
        return concurrentHashMap;
    }
}
