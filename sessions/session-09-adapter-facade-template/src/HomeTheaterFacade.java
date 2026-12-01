/**
 * Facade: one simple interface in front of six subsystem classes.
 * The subsystem classes are finished. Your work is the two methods below.
 */
public class HomeTheaterFacade {
    Amplifier       amp;
    Projector       projector;
    Screen          screen;
    PopcornPopper   popper;
    StreamingPlayer player;
    TheaterLights   lights;

    public HomeTheaterFacade(Amplifier amp, Projector projector, Screen screen,
                             PopcornPopper popper, StreamingPlayer player,
                             TheaterLights lights) {
        this.amp       = amp;
        this.projector = projector;
        this.screen    = screen;
        this.popper    = popper;
        this.player    = player;
        this.lights    = lights;
    }

    public void watchMovie(String movie) {
        System.out.println("Get ready to watch a movie...");
        // TODO: call the subsystem in this order:
        //   popper: on, pop
        //   lights: dim(10)
        //   screen: down
        //   projector: on, wideScreenMode
        //   amp: on, setStreamingPlayer(player), setSurroundSound, setVolume(5)
        //   player: on, play(movie)
    }

    public void endMovie() {
        System.out.println("Shutting movie theater down...");
        // TODO: call the subsystem in this order:
        //   popper: off
        //   lights: on
        //   screen: up
        //   projector: off
        //   amp: off
        //   player: stop, off
    }
}
