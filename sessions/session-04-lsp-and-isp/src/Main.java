// Main — shows both problems first, then checks your fixes.
// This file compiles and runs before you change anything. Run it once to see
// the two violations, then follow the TODO comments.
//
// Output when both parts are done:
//   --- Part A: LSP ---
//   Rectangle area: 10
//   Square area: 25
//   --- Part B: ISP ---
//   Printing: Annual Report
public class Main {

    // A caller written for Rectangle. It relies on width and height being independent.
    static void stretch(Rectangle r) {
        r.setWidth(5);
        r.setHeight(2);
        String note = (r.area() == 10) ? "" : "   <-- LSP violation";
        System.out.println(r.getClass().getSimpleName() + " area: " + r.area() + " (expected 10)" + note);
    }

    public static void main(String[] args) {
        System.out.println("--- Part A: LSP ---");
        stretch(new Rectangle(1, 1));
        stretch(new Square(5));
        // TODO (Part A, step 4): once Square no longer extends Rectangle, the line
        // above stops compiling. Delete the two stretch(...) calls and the stretch
        // method, and use both shapes through the Shape interface instead:
        //
        //     Shape rect   = new Rectangle(5, 2);
        //     Shape square = new Square(5);
        //     System.out.println("Rectangle area: " + rect.area());
        //     System.out.println("Square area: " + square.area());

        System.out.println("--- Part B: ISP ---");
        MultiFunctionDevice device = new SimplePrinter();
        device.print("Annual Report");
        try {
            device.scan("Annual Report");
        } catch (UnsupportedOperationException e) {
            System.out.println(e.getMessage() + "   <-- forced to implement a method it cannot honor");
        }
        // TODO (Part B, step 3): once SimplePrinter implements only Printer, replace
        // everything from "MultiFunctionDevice device" down to the end of the try
        // block with:
        //
        //     Printer printer = new SimplePrinter();
        //     printer.print("Annual Report");
    }
}
