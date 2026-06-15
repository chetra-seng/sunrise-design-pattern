/** All gumball machine states implement this interface. */
public interface State {
    void insertCoin();
    void ejectCoin();
    void turnCrank();
    void dispense();
}
