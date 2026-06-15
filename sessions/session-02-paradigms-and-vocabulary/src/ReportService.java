// ReportService — builds a monthly report and delegates output to a ReportWriter.
//
// TODO: Change this class so that it depends on the ReportWriter *interface*,
//       not on ConsoleReportWriter directly.
//
//       Steps:
//         1. Change the field type from ConsoleReportWriter to ReportWriter.
//         2. Change the constructor parameter type to match.
//         3. Verify: ReportService.java should have zero imports of ConsoleReportWriter.
public class ReportService {

    // TODO: change this field type to ReportWriter
    private ConsoleReportWriter writer;

    // TODO: change this constructor parameter type to ReportWriter
    public ReportService(ConsoleReportWriter writer) {
        this.writer = writer;
    }

    public void generate() {
        String report = "=== Monthly Report ===\n"
                      + "Revenue: $12,400\n"
                      + "Expenses: $8,200\n"
                      + "Net: $4,200";
        writer.write(report);
    }
}
