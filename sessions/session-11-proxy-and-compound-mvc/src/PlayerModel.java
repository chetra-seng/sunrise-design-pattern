import java.util.ArrayList;
import java.util.List;

/**
 * MVC — the Model. Holds all the state and the logic.
 * It knows NOTHING about views or controllers; it only notifies observers.
 * (Observer Pattern: the model is the Subject.)
 */
public class PlayerModel {
    private final List<PlayerObserver> observers = new ArrayList<>();
    private final String[] playlist = { "Track A", "Track B", "Track C" };
    private int current = 0;
    private boolean playing = false;

    public void registerObserver(PlayerObserver o) {
        observers.add(o);
    }

    // TODO: call modelChanged() on every registered observer
    private void notifyObservers() {
        // TODO
    }

    public void play() {
        playing = true;
        notifyObservers();
    }

    public void stop() {
        playing = false;
        notifyObservers();
    }

    public void nextTrack() {
        current = (current + 1) % playlist.length;
        notifyObservers();
    }

    public boolean isPlaying()      { return playing; }
    public String  getCurrentTrack() { return playlist[current]; }
}
