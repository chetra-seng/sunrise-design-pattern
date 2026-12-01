package entities;

/**
 * ENTITY — innermost circle. A business rule that would be true even if this
 * company had no computers. Look at the imports: there are none.
 */
public class Loan {
    private final double principal;
    private final double annualRate;
    private final int termMonths;

    public Loan(double principal, double annualRate, int termMonths) {
        this.principal  = principal;
        this.annualRate = annualRate;
        this.termMonths = termMonths;
    }

    public double calculateMonthlyPayment() {
        double r = annualRate / 12.0;
        return principal * r / (1 - Math.pow(1 + r, -termMonths));
    }

    public double getPrincipal() { return principal; }
    public int getTermMonths()   { return termMonths; }
}
