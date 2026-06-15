public class HasCoinState implements State {
    GumballMachine gumballMachine;

    public HasCoinState(GumballMachine gumballMachine) {
        this.gumballMachine = gumballMachine;
    }

    // TODO: insertCoin() — print "You can't insert another coin" (coin already in)
    public void insertCoin() { /* TODO */ }

    // TODO: ejectCoin() — print "Coin returned", transition to NoCoinState
    public void ejectCoin()  { /* TODO */ }

    // TODO: turnCrank() — print "You turned...", transition to SoldState
    public void turnCrank()  { /* TODO */ }

    // TODO: dispense() — this state doesn't dispense; print "No gumball dispensed"
    public void dispense()   { /* TODO */ }
}
