// MultiFunctionDevice — a fat interface that a simple printer cannot honor.
// This is the BEFORE state. Do not use this interface in your refactored code.
// It exists to illustrate the ISP problem.
public interface MultiFunctionDevice {
    void print(String doc);
    void scan(String doc);
    void fax(String doc);
}
