/**
 * MVC — Strategy side: the view hands every user action to a controller.
 * The view is written against this interface, so controllers can be swapped.
 */
public interface ControllerInterface {
    void playClicked();
    void stopClicked();
    void nextClicked();
}
