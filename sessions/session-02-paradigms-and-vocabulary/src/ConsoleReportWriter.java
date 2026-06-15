// ConsoleReportWriter — a concrete implementation of ReportWriter.
// Fully implemented. Do not change this class.
public class ConsoleReportWriter implements ReportWriter {
    @Override
    public void write(String content) {
        System.out.println(content);
    }
}
