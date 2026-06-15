// Main — the composition root. Knows about AppFactoryImpl (a concrete class)
// and nothing else concrete. Do not change this file.
//
// Expected output:
//   Processing order 42 for alice@example.com
//   Found order: Order #42 - Standing Desk
//   Sending confirmation to alice@example.com: Order #42 - Standing Desk
//   Order 42 processed.
public class Main {
    public static void main(String[] args) {
        AppFactory factory    = new AppFactoryImpl();
        OrderProcessor processor = factory.createOrderProcessor();
        processor.process(42, "alice@example.com");
    }
}
