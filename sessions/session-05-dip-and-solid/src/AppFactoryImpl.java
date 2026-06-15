// AppFactoryImpl — the concrete factory. Lives here in the composition root.
// This is the ONLY class in the whole application that names concrete types
// (MySqlOrderRepo, SmtpMailer) in its source. Everything else stays abstract.
//
// TODO: implement createOrderProcessor():
//   1. Instantiate MySqlOrderRepo and SmtpMailer.
//   2. Return new OrderProcessor(repo, mailer).
public class AppFactoryImpl implements AppFactory {

    // @Override — uncomment after you have declared createOrderProcessor() in AppFactory
    public OrderProcessor createOrderProcessor() {
        // TODO: instantiate MySqlOrderRepo and SmtpMailer, wire into OrderProcessor
        return null;
    }
}
