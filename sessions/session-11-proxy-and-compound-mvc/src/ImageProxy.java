/**
 * Virtual Proxy: looks exactly like an Image to the client, but creates the
 * expensive RealImage only when display() is first called.
 */
public class ImageProxy implements Image {
    private final String fileName;
    private RealImage realImage;   // stays null until someone really needs it

    public ImageProxy(String fileName) {
        this.fileName = fileName;  // cheap: nothing is loaded here
    }

    @Override
    public String getName() {
        return fileName;           // answering this does not need the real image
    }

    // TODO: implement display():
    //   1. If realImage is null, create it: realImage = new RealImage(fileName);
    //   2. Forward the call: realImage.display();
    @Override
    public void display() {
        // TODO
    }
}
