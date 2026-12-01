// SimplePrinter — a printer that can only print. This is the BEFORE state.
//
// TODO (Part B, step 2):
//     - change "implements MultiFunctionDevice" to "implements Printer"
//     - delete scan() and fax()
public class SimplePrinter implements MultiFunctionDevice {

    @Override
    public void print(String doc) {
        System.out.println("Printing: " + doc);
    }

    // TODO: delete this method once SimplePrinter implements only Printer
    @Override
    public void scan(String doc) {
        throw new UnsupportedOperationException("SimplePrinter cannot scan");
    }

    // TODO: delete this method once SimplePrinter implements only Printer
    @Override
    public void fax(String doc) {
        throw new UnsupportedOperationException("SimplePrinter cannot fax");
    }
}
