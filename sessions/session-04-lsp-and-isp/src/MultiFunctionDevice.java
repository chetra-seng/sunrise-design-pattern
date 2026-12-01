// MultiFunctionDevice — a fat interface. This is the BEFORE state.
// A device that can only print is still forced to implement scan() and fax().
// When you finish Part B, nothing should implement this interface any more.
public interface MultiFunctionDevice {
    void print(String doc);
    void scan(String doc);
    void fax(String doc);
}
