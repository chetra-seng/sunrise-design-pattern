package usecases;

import entities.Applicant;
import entities.Loan;

/**
 * USE CASE — application-specific business rule. It orchestrates the entities.
 * Check the imports above: only "entities" and its own package. No adapters, no main.
 */
public class ProcessLoanApplication {
    private final LoanRepository repo;   // interface only — no database
    private final OutputPort output;     // interface only — no console, no web

    public ProcessLoanApplication(LoanRepository repo, OutputPort output) {
        this.repo   = repo;
        this.output = output;
    }

    // TODO: implement apply(request):
    //   1. Applicant applicant = repo.findById(request.applicantId);
    //   2. Create a Loan from request.amount, applicant.getCreditRate(), request.months.
    //   3. If applicant.canAfford(loan.calculateMonthlyPayment()):
    //          output.presentApproval(applicant.getName(), loan);
    //      otherwise:
    //          output.presentRejection(applicant.getName(), "Monthly payment exceeds 40% of income");
    public void apply(LoanRequest request) {
        // TODO
    }
}
