package usecases;

import entities.Applicant;

/**
 * GATEWAY INTERFACE — declared here, in the use-case circle, because the use
 * case is the one that needs it. The implementation lives further out (adapters).
 */
public interface LoanRepository {
    Applicant findById(String applicantId);
}
