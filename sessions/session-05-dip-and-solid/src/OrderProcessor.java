// OrderProcessor — the business rule component.
// It should name ZERO concrete classes. All dependencies are abstractions.
//
// TODO (Step 2):
//   1. Change the constructor to accept (OrderRepository repo, Mailer mailer).
//   2. Store them as fields of the interface types.
//   3. Implement process(int orderId, String customerEmail):
//        a. Print "Processing order <orderId> for <customerEmail>"
//        b. String order = repo.findById(orderId)
//        c. Print "Found order: <order>"
//        d. mailer.sendConfirmation(customerEmail, order)
//        e. Print "Order <orderId> processed."
//
// After your changes, this file must contain no import of MySqlOrderRepo or SmtpMailer.
public class OrderProcessor {

    // TODO: declare fields of interface types (OrderRepository, Mailer)

    // TODO: implement constructor(OrderRepository repo, Mailer mailer)
    public OrderProcessor() {
        // TODO: replace with (OrderRepository repo, Mailer mailer) signature
    }

    // TODO: implement process(int orderId, String customerEmail)
    public void process(int orderId, String customerEmail) {
        // TODO
    }
}
