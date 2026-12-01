package entities;

/** ENTITY — innermost circle. No imports from any other circle. */
public class Applicant {
    private final String id;
    private final String name;
    private final double monthlyIncome;
    private final double creditRate;   // the annual rate this applicant qualifies for

    public Applicant(String id, String name, double monthlyIncome, double creditRate) {
        this.id            = id;
        this.name          = name;
        this.monthlyIncome = monthlyIncome;
        this.creditRate    = creditRate;
    }

    /** Business rule: a payment is affordable if it takes at most 40% of monthly income. */
    public boolean canAfford(double monthlyPayment) {
        return monthlyPayment <= monthlyIncome * 0.4;
    }

    public String getId()            { return id; }
    public String getName()          { return name; }
    public double getMonthlyIncome() { return monthlyIncome; }
    public double getCreditRate()    { return creditRate; }
}
