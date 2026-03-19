package quickcommerce.repository;

import quickcommerce.models.DeliveryPartner;

import java.util.concurrent.ConcurrentHashMap;

public class DeliveryPartnerRepo {
    private final ConcurrentHashMap<String, DeliveryPartner> concurrentHashMap;
    private static volatile DeliveryPartnerRepo instance = null;

    private DeliveryPartnerRepo() {
        this.concurrentHashMap = new ConcurrentHashMap<>();
    }

    public static DeliveryPartnerRepo getInstance() {
        if(instance==null) {
            synchronized (DeliveryPartnerRepo.class) {
                if(instance==null) {
                    instance = new DeliveryPartnerRepo();
                }
            }
        }
        return instance;
    }

    public ConcurrentHashMap<String, DeliveryPartner> getMap() {
        return concurrentHashMap;
    }
}
