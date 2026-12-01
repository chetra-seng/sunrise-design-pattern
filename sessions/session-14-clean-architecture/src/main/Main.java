package main;

import adapters.ConsoleView;
import adapters.InMemoryLoanRepository;
import adapters.LoanController;
import adapters.LoanPresenter;
import usecases.ProcessLoanApplication;

/**
 * MAIN — the outermost circle, and the only class that knows every concrete
 * type. It wires the object graph and gets out of the way.
 *
 * Expected output when the TODOs are done:
 *   Loan APPROVED for Sokha
 *   Monthly payment: $470.73 for 24 months
 *
 *   Loan REJECTED for Dara
 *   Reason: Monthly payment exceeds 40% of income
 */
public class Main {
    public static void main(String[] args) {
        InMemoryLoanRepository repo = new InMemoryLoanRepository();
        LoanPresenter presenter     = new LoanPresenter();
        ConsoleView view            = new ConsoleView();

        ProcessLoanApplication useCase = new ProcessLoanApplication(repo, presenter);
        LoanController controller      = new LoanController(useCase, presenter, view);

        controller.submit("A-100", "10000", "24");   // Sokha: income 2000 -> affordable
        controller.submit("A-200", "10000", "24");   // Dara:  income  600 -> too expensive
    }
}
