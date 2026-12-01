/**
 * MVC — the Controller. Turns "the user clicked something" into
 * "this is what it means for the model".
 */
public class PlayerController implements ControllerInterface {
    private final PlayerModel model;

    public PlayerController(PlayerModel model) {
        this.model = model;
    }

    // TODO: tell the model to play
    @Override
    public void playClicked() {
        // TODO
    }

    // TODO: tell the model to stop
    @Override
    public void stopClicked() {
        // TODO
    }

    // TODO: tell the model to go to the next track
    @Override
    public void nextClicked() {
        // TODO
    }
}
