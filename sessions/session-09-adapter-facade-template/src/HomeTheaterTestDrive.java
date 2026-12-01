public class HomeTheaterTestDrive {
    public static void main(String[] args) {
        // The client builds the parts once...
        HomeTheaterFacade homeTheater = new HomeTheaterFacade(
                new Amplifier(), new Projector(), new Screen(),
                new PopcornPopper(), new StreamingPlayer(), new TheaterLights());

        // ...and from then on talks only to the facade.
        homeTheater.watchMovie("Raiders of the Lost Ark");
        System.out.println();
        homeTheater.endMovie();
    }
}
