/**
 * Adapter: makes the vendor's ThirdPartySmsClient look like our Notifier.
 * This is the only class in our code that knows the vendor exists.
 */
public class SmsNotifierAdapter implements Notifier {
    private final ThirdPartySmsClient client;

    public SmsNotifierAdapter(ThirdPartySmsClient client) {
        this.client = client;
    }

    // TODO: implement notifyUser(phoneNumber, message):
    //   1. Our numbers look like "+855 12345678". Split at the space:
    //        country code = "855" (drop the '+'), local number = "12345678"
    //   2. If the message is longer than 160 characters, cut it to 160.
    //   3. Call client.submitTextMessage(countryCode, localNumber, text).
    //   4. If the returned status is not 200, print "SMS failed with status <status>".
    @Override
    public void notifyUser(String phoneNumber, String message) {
        // TODO
    }
}
