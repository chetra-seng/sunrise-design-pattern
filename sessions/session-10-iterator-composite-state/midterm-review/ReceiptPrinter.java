public class ReceiptPrinter implements OrderTools {

    public void printReceipt(Order order) {
        System.out.println("Receipt " + order.id + ": $" + order.amount + " (" + order.status + ")");
    }

    public void exportToCsv(Order order) {
        throw new UnsupportedOperationException("a printer cannot export");
    }

    public void sendSms(Order order) {
        throw new UnsupportedOperationException("a printer cannot send SMS");
    }
}
