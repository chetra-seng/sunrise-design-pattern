// SmtpMailer — a concrete implementation of Mailer.
// Fully implemented (stub). Do not change this class.
public class SmtpMailer implements Mailer {
    // @Override — uncomment after you have declared sendConfirmation() in Mailer
    public void sendConfirmation(String email, String order) {
        System.out.println("Sending confirmation to " + email + ": " + order);
    }
}
