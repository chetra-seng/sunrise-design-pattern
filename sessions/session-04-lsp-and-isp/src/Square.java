// Square — the BEFORE state. "A square is a rectangle", so it extends Rectangle.
// To stay square it must change width and height together, and that breaks
// the promise Rectangle makes to its callers.
//
// TODO (Part A, step 3): rewrite this class so that it
//     - implements Shape and does NOT extend Rectangle
//     - has a single int field: side
//     - has setSide(int side)
//     - has area() returning side * side
public class Square extends Rectangle {

    public Square(int side) {
        super(side, side);
    }

    @Override
    public void setWidth(int w) {
        this.width  = w;
        this.height = w;
    }

    @Override
    public void setHeight(int h) {
        this.width  = h;
        this.height = h;
    }
}
