/** MVC — Observer side: anything that wants to hear when the model changes. */
public interface PlayerObserver {
    void modelChanged();
}
