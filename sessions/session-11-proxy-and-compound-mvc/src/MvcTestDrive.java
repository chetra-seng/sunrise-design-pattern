public class MvcTestDrive {
    public static void main(String[] args) {
        PlayerModel model = new PlayerModel();
        PlayerView view   = new PlayerView(model);
        view.setController(new PlayerController(model));

        view.userClicksPlay();
        view.userClicksNext();
        view.userClicksStop();
    }
}
