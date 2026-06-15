// Rectangle — implements Shape directly.
// Width and height are independent — this is the invariant that Square violated
// when it was a subtype of Rectangle.
//
// TODO: make Rectangle implement Shape.
//       Implement area() as width * height.
public class Rectangle implements Shape {
    protected int width;
    protected int height;

    public Rectangle(int width, int height) {
        this.width  = width;
        this.height = height;
    }

    public void setWidth(int w)  { this.width  = w; }
    public void setHeight(int h) { this.height = h; }

    // TODO: implement area() — return width * height
    //       (add @Override once you have declared area() in the Shape interface)
    public int area() {
        // TODO
        return 0;
    }
}
