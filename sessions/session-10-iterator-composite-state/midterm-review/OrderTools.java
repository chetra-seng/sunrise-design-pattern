/** Everything anyone might want to do with an order. */
public interface OrderTools {
    void printReceipt(Order order);
    void exportToCsv(Order order);
    void sendSms(Order order);
}
