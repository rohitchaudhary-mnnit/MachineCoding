import quickcommerce.service.OrderAssignmentAndRegisterService;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        System.out.printf("Hello and welcome!");

        OrderAssignmentAndRegisterService service = new OrderAssignmentAndRegisterService();
        ExecutorService executorService = Executors.newFixedThreadPool(5);

        for (int i = 1; i <= 5; i++) {

            System.out.println("i = " + i);
            executorService.submit(()-> {
                service.onboardCustomer("C2026", "Rohit");
                service.onboardDeliveryPartner("D2025", "FlipkartAgent1");
                service.onboardDeliveryPartner("D2024", "FlipkartAgent2");
                service.createOrder("C2026", "Salad");
                service.createOrder("C2026", "Khichdi");
                service.showOrderStatus("OD1");
                service.showDeliveryPartnerStatus("D2025");
                service.rateDeliveryPartner("D2025", 4);
                service.rateDeliveryPartner("D2025", 5);
                service.cancelOrder("OD1");
                service.showOrderStatus("OD1");
                service.pickupOrder("D2025", "OD1");
                service.pickupOrder("D2024", "OD2");
                service.showOrderStatus("OD1");
                service.completeOrder("D2025", "OD2");
                service.completeOrder("D2025", "OD1");

                service.showOrderStatus("OD2");
                service.assignOrdersToAvailableDeliveryPartners();
                service.rateDeliveryPartner("D2025", 6);
                service.rateDeliveryPartner("D2025", 0);
            });
        }
    }
}