package usecases;

/** Plain data that crosses the boundary INTO the use case. No behavior, no framework types. */
public class LoanRequest {
    public final String applicantId;
    public final double amount;
    public final int months;

    public LoanRequest(String applicantId, double amount, int months) {
        this.applicantId = applicantId;
        this.amount      = amount;
        this.months      = months;
    }
}
