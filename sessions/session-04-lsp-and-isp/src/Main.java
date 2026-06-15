// Main — tests both the LSP fix and the ISP refactor.
// Do not change this file. Make the TODOs in Shape, Rectangle, Square,
// Printer, Scanner, Fax, and SimplePrinter produce the expected output.
//
// Expected output:
//   Rectangle area: 10
//   Square area: 25
//   LSP check passed.
//   Printing: Annual Report
//   SimplePrinter does not support scan or fax.
public class Main {
    public static void main(String[] args) {
        // Part A — LSP check
        // Both shapes are used through the Shape interface; no instanceof needed.
        Shape rect   = new Rectangle(5, 2);
        Shape square = new Square(5);

        System.out.println("Rectangle area: " + rect.area());
        System.out.println("Square area: "    + square.area());

        // This assertion verifies substitutability without instanceof.
        if (rect.area() == 10 && square.area() == 25) {
            System.out.println("LSP check passed.");
        }

        // Part B — ISP check
        // SimplePrinter is used through the Printer interface only.
        Printer p = new SimplePrinter();
        p.print("Annual Report");

        try {
            // This would fail to compile once SimplePrinter no longer
            // implements MultiFunctionDevice — remove this block last.
            MultiFunctionDevice mfd = new SimplePrinter();
            mfd.scan("Annual Report");
        } catch (UnsupportedOperationException e) {
            System.out.println("SimplePrinter does not support scan or fax.");
        }
    }
}
