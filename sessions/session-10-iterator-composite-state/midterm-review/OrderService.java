import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private final MySqlDatabase database = new MySqlDatabase();
    private final ReceiptPrinter printer = new ReceiptPrinter();
    private final List<Order> orders     = new ArrayList<>();

    public double priceFor(Order order) {
        if (order.customerType.equals("STUDENT")) {
            return order.amount * 0.90;
        } else if (order.customerType.equals("VIP")) {
            return order.amount * 0.80;
        } else {
            return order.amount;
        }
    }

    public String shippingFor(Order order) {
        if (order.customerType.equals("STUDENT")) {
            return "standard";
        } else if (order.customerType.equals("VIP")) {
            return "express, free";
        } else {
            return "standard";
        }
    }

    public void place(Order order) {
        orders.add(order);
        database.insert("orders", order.id + "," + order.customerType + "," + priceFor(order));
        System.out.println("Email to customer: order " + order.id + " received");
        System.out.println("Message to warehouse: prepare " + order.id + " (" + shippingFor(order) + ")");
        printer.printReceipt(order);
    }

    public void pay(Order order) {
        if (order.status.equals("NEW")) {
            order.status = "PAID";
        } else if (order.status.equals("PAID")) {
            System.out.println("Already paid");
        } else if (order.status.equals("SHIPPED")) {
            System.out.println("Already paid and shipped");
        } else if (order.status.equals("CANCELLED")) {
            System.out.println("Cannot pay a cancelled order");
        }
    }

    public void ship(Order order) {
        if (order.status.equals("NEW")) {
            System.out.println("Cannot ship: not paid");
        } else if (order.status.equals("PAID")) {
            order.status = "SHIPPED";
        } else if (order.status.equals("SHIPPED")) {
            System.out.println("Already shipped");
        } else if (order.status.equals("CANCELLED")) {
            System.out.println("Cannot ship a cancelled order");
        }
    }

    public void cancel(Order order) {
        if (order.status.equals("NEW") || order.status.equals("PAID")) {
            order.status = "CANCELLED";
        } else if (order.status.equals("SHIPPED")) {
            System.out.println("Cannot cancel: already shipped");
        } else if (order.status.equals("CANCELLED")) {
            System.out.println("Already cancelled");
        }
    }
}
