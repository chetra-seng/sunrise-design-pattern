package adapters;

import usecases.LoanRequest;
import usecases.ProcessLoanApplication;

/**
 * CONTROLLER — adapters circle. Converts whatever the outside world sends
 * (here: raw strings, as a web form would) into the plain LoanRequest the
 * use case understands.
 */
public class LoanController {
    private final ProcessLoanApplication useCase;
    private final LoanPresenter presenter;
    private final ConsoleView view;

    public LoanController(ProcessLoanApplication useCase, LoanPresenter presenter, ConsoleView view) {
        this.useCase   = useCase;
        this.presenter = presenter;
        this.view      = view;
    }

    public void submit(String applicantId, String amount, String months) {
        LoanRequest request = new LoanRequest(
                applicantId, Double.parseDouble(amount), Integer.parseInt(months));

        useCase.apply(request);                    // control goes IN...
        view.render(presenter.getViewModel());     // ...and what the presenter prepared is shown
    }
}
