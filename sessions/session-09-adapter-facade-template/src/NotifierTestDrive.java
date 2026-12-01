public class NotifierTestDrive {

    // Application code: written against OUR interface only.
    static void remindAboutClass(Notifier notifier, String phone) {
        notifier.notifyUser(phone, "Design Patterns class starts at 6pm. Bring your laptop.");
    }

    public static void main(String[] args) {
        Notifier notifier = new SmsNotifierAdapter(new ThirdPartySmsClient());
        remindAboutClass(notifier, "+855 12345678");

        // A message longer than the vendor allows. The adapter must cope; the caller must not care.
        notifier.notifyUser("+855 98765432", "x".repeat(200));
    }
}
