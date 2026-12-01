// Rectangle — width and height can be changed independently.
// Callers rely on that. It is an invariant of Rectangle.
//
// TODO (Part A, step 2): make Rectangle implement Shape
//     public class Rectangle implements Shape { ... }
public class Rectangle {
    protected int width;
    protected int height;

    public Rectangle(int width, int height) {
        this.width  = width;
        this.height = height;
    }

    public void setWidth(int w)  { this.width  = w; }
    public void setHeight(int h) { this.height = h; }

    public int area() {
        return width * height;
    }
}
