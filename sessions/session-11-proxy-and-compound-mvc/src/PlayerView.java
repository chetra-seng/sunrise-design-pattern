/**
 * MVC — the View (a console one). It does two things only:
 *   1. passes user actions to its controller  (Strategy)
 *   2. redraws itself when the model says it changed  (Observer)
 * It contains no decisions about what a click means.
 */
public class PlayerView implements PlayerObserver {
    private final PlayerModel model;
    private ControllerInterface controller;

    public PlayerView(PlayerModel model) {
        this.model = model;
        model.registerObserver(this);
    }

    public void setController(ControllerInterface controller) {
        this.controller = controller;
    }

    // These three methods stand in for real buttons.
    public void userClicksPlay() { System.out.println("[user clicks PLAY]"); controller.playClicked(); }
    public void userClicksStop() { System.out.println("[user clicks STOP]"); controller.stopClicked(); }
    public void userClicksNext() { System.out.println("[user clicks NEXT]"); controller.nextClicked(); }

    // Called by the model. The view PULLS the state it needs and redraws.
    @Override
    public void modelChanged() {
        String status = model.isPlaying() ? "PLAYING" : "STOPPED";
        System.out.println("  View shows: " + status + " - " + model.getCurrentTrack());
    }
}
