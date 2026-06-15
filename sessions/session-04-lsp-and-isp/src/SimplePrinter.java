// SimplePrinter — a printer that can only print.
//
// TODO: Change "implements MultiFunctionDevice" to "implements Printer"
//       so that SimplePrinter is no longer forced to stub out scan and fax.
//       Remove the scan() and fax() stubs after the interface change.
public class SimplePrinter implements MultiFunctionDevice {

    @Override
    public void print(String doc) {
        System.out.println("Printing: " + doc);
    }

    // TODO: remove this method once SimplePrinter implements only Printer
    @Override
    public void scan(String doc) {
        throw new UnsupportedOperationException("SimplePrinter cannot scan");
    }

    // TODO: remove this method once SimplePrinter implements only Printer
    @Override
    public void fax(String doc) {
        throw new UnsupportedOperationException("SimplePrinter cannot fax");
    }
}
