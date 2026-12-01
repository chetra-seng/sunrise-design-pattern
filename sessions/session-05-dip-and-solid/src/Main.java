// Main — the composition root. Knows about AppFactoryImpl (a concrete class)
// and nothing else concrete. Do not change this file.
//
// NOTE: this project does not compile until you finish Steps 1-3 in the lecture.
// That is expected: Main already uses the finished design.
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
