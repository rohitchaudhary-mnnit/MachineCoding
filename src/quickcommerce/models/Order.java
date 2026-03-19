package quickcommerce.models;

import java.util.List;

public class Order {
    //Long counter = 0L;

    String orderId;
    Customer customer;
    DeliveryPartner deliveryPartner;
    OrderStatus orderStatus;
    List<String> itemList;

    public Order(String orderId, Customer customer, List<String> itemList) {
        //this.orderId = "OD"+(counter);
        //counter++;
        this.orderId = orderId;
        this.customer = customer;
        this.itemList = itemList;
        this.orderStatus = OrderStatus.INPROGRESS;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public DeliveryPartner getDeliveryPartner() {
        return deliveryPartner;
    }

    public void setDeliveryPartner(DeliveryPartner deliveryPartner) {
        this.deliveryPartner = deliveryPartner;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public List<String> getItemList() {
        return itemList;
    }

    public void setItemList(List<String> itemList) {
        this.itemList = itemList;
    }
}
