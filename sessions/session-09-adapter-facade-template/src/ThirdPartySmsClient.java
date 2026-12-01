/**
 * Pretend this class comes from a vendor's JAR. You cannot change it.
 * Its method names, argument order and rules are not ours:
 *   - the country code and the local number are separate arguments
 *   - the text must be 160 characters or fewer, or it throws
 *   - it returns a status code instead of throwing on failure
 */
public final class ThirdPartySmsClient {

    public int submitTextMessage(String countryCode, String localNumber, String text) {
        if (text.length() > 160) {
            throw new IllegalArgumentException("text longer than 160 characters");
        }
        System.out.println("[vendor SMS] +" + countryCode + " " + localNumber + " : " + text);
        return 200;
    }
}
