public class Main {
    public static void main(String[] args) {
        OrderService service = new OrderService();

        Order order = new Order("ORD-1", "STUDENT", 100.00);
        service.place(order);
        service.ship(order);     // refused: not paid
        service.pay(order);
        service.ship(order);
        service.cancel(order);   // refused: already shipped
    }
}
