package quickcommerce.service;

import quickcommerce.models.*;
import quickcommerce.repository.CustomerDBRepo;
import quickcommerce.repository.DeliveryPartnerRepo;
import quickcommerce.repository.OrderDBRepo;

import java.util.*;

public class OrderAssignmentAndRegisterService {
    CustomerDBRepo customerDBRepo;
    DeliveryPartnerRepo deliveryPartnerRepo;
    OrderDBRepo orderDBRepo;
    final List<Order> pendingOrders;
    Long counter = 0L;


    public OrderAssignmentAndRegisterService() {
        this.customerDBRepo = CustomerDBRepo.getInstance();
        this.deliveryPartnerRepo = DeliveryPartnerRepo.getInstance();
        this.orderDBRepo = OrderDBRepo.getInstance();
        pendingOrders = new ArrayList<>();
    }

    public void onboardCustomer(String id, String name) {
        Customer customer = new Customer(id, name);
        if(customerDBRepo.getMap().putIfAbsent(id, customer)==null) {
            System.out.println(id+" customer onboarded.");
        } else {
            System.out.println(id+" customer already exists.");
        }
    }

    public void onboardDeliveryPartner(String id, String name) {
        DeliveryPartner deliveryPartner = new DeliveryPartner(id, name);
        if(deliveryPartnerRepo.getMap().putIfAbsent(id, deliveryPartner) == null) {
            System.out.println(id+" delivery partner onboarded.");
        } else {
            System.out.println(id+" delivery partner already exists.");
        }
    }

    public void showOrderStatus(String orderId) {
        Order order = orderDBRepo.getMap().get(orderId);
        if(order != null) {
            System.out.println(orderId+" -Order status: " +order.getOrderStatus());
        } else {
            System.out.println(orderId+" -Order doesn't exist.");
        }
    }

//    public void cancelOrder(String orderId) {
//        Order order = orderDBRepo.getOrder(orderId);
//        if(order != null) {
//            order.setOrderStatus(OrderStatus.CANCELLED);
//
//            DeliveryPartner deliveryPartner = order.getDeliveryPartner();
//            deliveryPartner.setStatus(Status.AVAILABLE);
//            deliveryPartnerRepo.getMap().put(deliveryPartner.getId(), deliveryPartner);
//
//            orderDBRepo.getMap().put(orderId, order);
//            System.out.println(orderId+" - order cancelled.");
//        }
//    }

    public void cancelOrder(String orderId) {
        orderDBRepo.getMap().compute(orderId, (oId, order)-> {
            if(null != order && OrderStatus.PICKUP != order.getOrderStatus()) {
                order.setOrderStatus(OrderStatus.CANCELLED);
                orderDBRepo.getMap().put(orderId, order);
                System.out.println(orderId+" - order cancelled.");

                DeliveryPartner deliveryPartner = order.getDeliveryPartner();
                deliveryPartner.setStatus(Status.AVAILABLE);
                deliveryPartnerRepo.getMap().put(deliveryPartner.getId(), deliveryPartner);
            } else {
                System.out.println(orderId+" Doesn't exist or has been already picked up.");
            }
            return order;
        });
    }

    public void showDeliveryPartnerStatus(String id) {
        deliveryPartnerRepo.getMap().compute(id, (partnerId, deliveryPartner) -> {
            if(deliveryPartner != null) {
                System.out.println(id+" -delivery partner status:" + deliveryPartner.getStatus());
            } else {
                System.out.println(id+" -delivery partner doesn't exist.");
            }
            return deliveryPartner;
        });
    }

    public void createOrder(String custId, String itemName) {
        customerDBRepo.getMap().compute(custId, (cId, customer) -> {
            if(customer != null) {
                String orderId = "OD"+(++counter);
                Order order = new Order(orderId, customer, Arrays.asList(itemName));
                orderDBRepo.getMap().putIfAbsent(order.getOrderId(), order);
                assignDeliveryPartner(order);
                System.out.println("Order created successfully with orderId: "+order.getOrderId()+"+ with itemName: "+itemName);
            } else {
                System.out.println(custId+" -customer doesn't exist. needs onboarding");
            }
            return customer;
        });
    }

    public void assignDeliveryPartner(Order order) {
        Optional<DeliveryPartner> deliveryPartner = deliveryPartnerRepo.getMap().values().stream()
                .filter(deliveryPartner1 -> Status.AVAILABLE == deliveryPartner1.getStatus())
                .findFirst();

        if(deliveryPartner.isPresent()) {
            DeliveryPartner deliveryPartner1 = deliveryPartner.get();
            deliveryPartner1.setStatus(Status.BUSY);
            order.setDeliveryPartner(deliveryPartner1);
            orderDBRepo.getMap().putIfAbsent(order.getOrderId(), order);
            deliveryPartnerRepo.getMap().put(deliveryPartner1.getId(), deliveryPartner1);
            System.out.println("delivery partner assigned for order" + order.getOrderId());
        } else {
            pendingOrders.add(order);
            System.out.println("No delivery partners are available.");
        }
    }

    public void pickupOrder(String partnerId, String orderId) {
        orderDBRepo.getMap().compute(orderId, (oId, order)-> {
            if(null != order) {

                DeliveryPartner deliveryPartner = deliveryPartnerRepo.getMap().get(partnerId);
                if(null == deliveryPartner) {
                    System.out.println(partnerId+" -delivery partner doesn't exist");
                    return order;
                }

                if(order.getDeliveryPartner().getId().equalsIgnoreCase(partnerId)) {
                    order.setOrderStatus(OrderStatus.PICKUP);
                    orderDBRepo.getMap().put(orderId, order);
                    pendingOrders.remove(order);
                    System.out.println(orderId+" - order picked up.");

                    deliveryPartner.setStatus(Status.BUSY);
                    deliveryPartnerRepo.getMap().put(deliveryPartner.getId(), deliveryPartner);
                }
                else if(Status.AVAILABLE != deliveryPartner.getStatus()) {
                    System.out.println(partnerId+" -partnerId is busy");
                } else {
                    order.setOrderStatus(OrderStatus.PICKUP);
                    orderDBRepo.getMap().put(orderId, order);
                    System.out.println(orderId+" - order picked up.");

                    deliveryPartner.setStatus(Status.BUSY);
                    deliveryPartnerRepo.getMap().put(deliveryPartner.getId(), deliveryPartner);
                }
            } else {
                System.out.println(orderId+" -order doesn't exist");
            }
            return order;
        });
    }

    public void completeOrder(String partnerId, String orderId) {
        orderDBRepo.getMap().compute(orderId, (oId, order)-> {

            if(null != order) {
                DeliveryPartner deliveryPartner = deliveryPartnerRepo.getMap().get(partnerId);

                if(null == deliveryPartner) {
                    System.out.println(partnerId+" -delivery partner doesn't exist");
                    return order;
                }
                if(order.getDeliveryPartner().getId().equalsIgnoreCase(partnerId)) {
                    order.setOrderStatus(OrderStatus.COMPLETED);
                    orderDBRepo.getMap().put(orderId, order);
                    System.out.println(orderId+" - order completed.");

                    deliveryPartner.setStatus(Status.AVAILABLE);
                    deliveryPartnerRepo.getMap().put(deliveryPartner.getId(), deliveryPartner);
                }
                else if(Status.AVAILABLE != deliveryPartner.getStatus()) {
                    System.out.println(partnerId+" -partnerId is busy");
                }

//                else {
//                    order.setOrderStatus(OrderStatus.COMPLETED);
//                    orderDBRepo.getMap().put(orderId, order);
//                    System.out.println(orderId+" - order completed.");
//
//                    deliveryPartner.setStatus(Status.AVAILABLE);
//                    deliveryPartnerRepo.getMap().put(deliveryPartner.getId(), deliveryPartner);
//                }
            } else {
                System.out.println(orderId+" -order doesn't exist");
            }
            return order;
        });
    }

    public void assignOrdersToAvailableDeliveryPartners() {
        pendingOrders.forEach(this::assignDeliveryPartner);
    }

    public void rateDeliveryPartner(String partnerId, Integer rating) {
        System.out.println("Inside delivery partner rating method");
        if(rating > 5 || rating < 1) {
            System.out.println("Rating between 1 to 5 is only allowed");
            return;
        }
        deliveryPartnerRepo.getMap().computeIfPresent(partnerId, (pId, deliveryPartner) -> {
            Rating r = deliveryPartner.getRating();
            r.value = (r.value * r.users + rating)/(r.users+1);
            r.users = r.users+1;
            deliveryPartner.setRating(r);
            return deliveryPartner;
        });
        System.out.println(partnerId+" partner has rating: "+ String.format("%.2f" ,deliveryPartnerRepo.getMap().get(partnerId).getRating().value));
    }
}
