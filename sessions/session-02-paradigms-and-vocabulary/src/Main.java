// Main — composition root. Wire up the objects and run the report.
// Do not change this file.
public class Main {
    public static void main(String[] args) {
        ReportWriter writer = new ConsoleReportWriter();
        ReportService service = new ReportService(writer);
        service.generate();
    }
}
