package adapters;

import entities.Applicant;
import usecases.LoanRepository;

import java.util.HashMap;
import java.util.Map;

/**
 * GATEWAY IMPLEMENTATION — adapters circle. Today it is a HashMap. Tomorrow it
 * could be PostgreSQL. The use case would not notice the difference.
 */
public class InMemoryLoanRepository implements LoanRepository {
    private final Map<String, Applicant> applicants = new HashMap<>();

    public InMemoryLoanRepository() {
        applicants.put("A-100", new Applicant("A-100", "Sokha", 2000.00, 0.12));
        applicants.put("A-200", new Applicant("A-200", "Dara",   600.00, 0.12));
    }

    @Override
    public Applicant findById(String applicantId) {
        return applicants.get(applicantId);
    }
}
