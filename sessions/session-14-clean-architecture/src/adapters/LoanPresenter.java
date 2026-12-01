package adapters;

import entities.Loan;
import usecases.OutputPort;

/**
 * PRESENTER — adapters circle. All the formatting decisions live here, which
 * makes them testable without any screen. It implements the use case's OutputPort.
 */
public class LoanPresenter implements OutputPort {
    private final LoanViewModel viewModel = new LoanViewModel();

    // TODO: fill the view model:
    //   headline = "Loan APPROVED for <applicantName>"
    //   detail   = "Monthly payment: $<payment with 2 decimals> for <termMonths> months"
    //   Hint: String.format("%.2f", loan.calculateMonthlyPayment())
    @Override
    public void presentApproval(String applicantName, Loan loan) {
        // TODO
    }

    // TODO: fill the view model:
    //   headline = "Loan REJECTED for <applicantName>"
    //   detail   = "Reason: <reason>"
    @Override
    public void presentRejection(String applicantName, String reason) {
        // TODO
    }

    public LoanViewModel getViewModel() {
        return viewModel;
    }
}
