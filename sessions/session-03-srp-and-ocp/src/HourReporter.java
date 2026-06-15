// HourReporter — answers to the COO / HR actor.
// Owns the hours-reporting format. HR wants total hours worked (no overtime split).
public class HourReporter {

    private EmployeeData data;

    // TODO: implement the constructor — store the EmployeeData
    public HourReporter(EmployeeData data) {
        // TODO
    }

    // TODO: implement reportHours()
    //   Returns a String: data.name + ": " + data.hoursWorked + "h"
    //   Note: HR uses total hours, not just regular hours. That is a deliberate
    //   difference from PayCalculator's regularHours() — exactly the kind of
    //   divergence that the SRP protects each actor from causing in the other.
    public String reportHours() {
        // TODO
        return "";
    }
}
