// ReportWriter — the abstraction that decouples ReportService from any
// specific output channel. ReportService should depend on this interface,
// not on ConsoleReportWriter directly.
//
// This interface is already declared for you. Your work is in ReportService.java:
// change its field and constructor parameter types from ConsoleReportWriter to
// ReportWriter, so the source-code dependency points at the abstraction.
public interface ReportWriter {
    void write(String content);
}
