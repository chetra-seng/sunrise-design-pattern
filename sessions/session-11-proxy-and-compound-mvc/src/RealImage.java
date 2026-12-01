/**
 * RealSubject: expensive to create. Loading happens in the constructor,
 * so simply creating a RealImage costs time even if it is never shown.
 * Provided — do not change.
 */
public class RealImage implements Image {
    private final String fileName;

    public RealImage(String fileName) {
        this.fileName = fileName;
        System.out.println("   (loading " + fileName + " from disk... slow)");
    }

    @Override
    public String getName() {
        return fileName;
    }

    @Override
    public void display() {
        System.out.println("Displaying " + fileName);
    }
}
