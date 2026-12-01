public class Order {
    String id;
    String customerType;   // "REGULAR", "STUDENT" or "VIP"
    double amount;
    String status = "NEW"; // "NEW", "PAID", "SHIPPED", "CANCELLED"

    public Order(String id, String customerType, double amount) {
        this.id           = id;
        this.customerType = customerType;
        this.amount       = amount;
    }
}
