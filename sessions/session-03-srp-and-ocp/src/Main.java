// Main — runs a quick demo of the refactored SRP design.
// Do not change this file. Make the TODOs in PayCalculator, HourReporter,
// and EmployeeSaver compile and produce the expected output below.
//
// Expected output:
//   Pay for Alice: $80.00
//   Alice: 10h
//   Saving employee: Alice
public class Main {
    public static void main(String[] args) {
        EmployeeData alice = new EmployeeData("Alice", 10, 10.00);

        PayCalculator calc   = new PayCalculator(alice);
        HourReporter  report = new HourReporter(alice);
        EmployeeSaver saver  = new EmployeeSaver(alice);

        System.out.printf("Pay for %s: $%.2f%n", alice.name, calc.calculatePay());
        System.out.println(report.reportHours());
        saver.save();
    }
}
