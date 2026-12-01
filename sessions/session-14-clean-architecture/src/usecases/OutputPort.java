package usecases;

import entities.Loan;

/**
 * OUTPUT PORT — declared in the use-case circle, implemented by a presenter in
 * the adapters circle. This is how control flows OUT while the source-code
 * dependency still points IN.
 */
public interface OutputPort {
    void presentApproval(String applicantName, Loan loan);
    void presentRejection(String applicantName, String reason);
}
