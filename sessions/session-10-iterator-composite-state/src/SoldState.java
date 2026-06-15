public class SoldState implements State {
    GumballMachine gumballMachine;

    public SoldState(GumballMachine gumballMachine) {
        this.gumballMachine = gumballMachine;
    }

    // TODO: insertCoin() — print "Please wait, we're already giving you a gumball"
    public void insertCoin() { /* TODO */ }

    // TODO: ejectCoin() — print "Sorry, you already turned the crank"
    public void ejectCoin()  { /* TODO */ }

    // TODO: turnCrank() — print "Turning twice doesn't get you another gumball!"
    public void turnCrank()  { /* TODO */ }

    // TODO: dispense() — call gumballMachine.releaseBall()
    //       If count > 0, transition to NoCoinState; else transition to EmptyState and print message
    public void dispense()   { /* TODO */ }
}
