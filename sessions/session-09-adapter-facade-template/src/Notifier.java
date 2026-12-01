/**
 * OUR interface. The rest of our application talks only to this.
 * It says nothing about SMS, vendors or phone-number formats.
 */
public interface Notifier {
    void notifyUser(String phoneNumber, String message);
}
