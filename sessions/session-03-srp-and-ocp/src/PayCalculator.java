// PayCalculator — answers to the CFO / accounting actor.
// Owns the pay calculation logic, including its own regularHours() rule.
// Pay rule: regular hours = min(hoursWorked, 8); pay = regularHours * hourlyRate.
public class PayCalculator {

    private EmployeeData data;

    // TODO: implement the constructor — store the EmployeeData
    public PayCalculator(EmployeeData data) {
        // TODO
    }

    // TODO: implement calculatePay()
    //   Returns: data.hourlyRate * regularHours()
    public double calculatePay() {
        // TODO
        return 0;
    }

    // TODO: implement regularHours()
    //   Returns: Math.min(data.hoursWorked, 8)
    //   This is PayCalculator's OWN copy of the rule — not shared with HourReporter.
    private int regularHours() {
        // TODO
        return 0;
    }
}
