import java.util.List;

public class ProxyTestDrive {
    public static void main(String[] args) {
        // An album with three covers. The client code only knows the Image interface.
        List<Image> album = List.of(
                new ImageProxy("cover-1.png"),
                new ImageProxy("cover-2.png"),
                new ImageProxy("cover-3.png"));

        System.out.println("Album opened. Covers in the list:");
        for (Image image : album) {
            System.out.println(" - " + image.getName());
        }

        System.out.println("\nUser clicks the second cover:");
        album.get(1).display();

        System.out.println("\nUser clicks the second cover again:");
        album.get(1).display();
    }
}
