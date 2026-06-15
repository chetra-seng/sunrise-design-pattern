// EmployeeData — a plain data record with no methods.
// Shared by the three actor-specific classes. Do not add methods here.
public class EmployeeData {
    public final String name;
    public final int hoursWorked;
    public final double hourlyRate;

    public EmployeeData(String name, int hoursWorked, double hourlyRate) {
        this.name        = name;
        this.hoursWorked = hoursWorked;
        this.hourlyRate  = hourlyRate;
    }
}
