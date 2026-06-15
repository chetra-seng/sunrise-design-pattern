// Employee — a god-class that violates SRP.
// This class answers to THREE different actors:
//   calculatePay()  → CFO / accounting
//   reportHours()   → COO / HR
//   save()          → CTO / DBA team
//
// Both calculatePay() and reportHours() share the regularHours() helper —
// a ticking time bomb: a change requested by one actor silently affects the other.
//
// Your task: do NOT modify this class. Instead, distribute its responsibilities
// into PayCalculator, HourReporter, and EmployeeSaver (see those files).
public class Employee {
    private String name;
    private int    hoursWorked;
    private double hourlyRate;

    public Employee(String name, int hoursWorked, double hourlyRate) {
        this.name        = name;
        this.hoursWorked = hoursWorked;
        this.hourlyRate  = hourlyRate;
    }

    // CFO-facing: calculate gross pay (overtime ignored for simplicity)
    public double calculatePay() {
        return regularHours() * hourlyRate;
    }

    // COO-facing: produce an hours report
    public String reportHours() {
        return name + ": " + regularHours() + "h";
    }

    // CTO-facing: persist the employee record
    public void save() {
        System.out.println("Saving employee: " + name);
    }

    // Shared helper — the SRP violation's ground zero
    private int regularHours() {
        return Math.min(hoursWorked, 8);
    }
}
