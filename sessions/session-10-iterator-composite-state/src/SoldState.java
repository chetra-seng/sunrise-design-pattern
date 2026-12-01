public class SoldState implements State {
    GumballMachine gumballMachine;

    public SoldState(GumballMachine gumballMachine) {
        this.gumballMachine = gumballMachine;
    }

    // TODO: print "Please wait, we're already giving you a gumball"
    public void insertQuarter() { /* TODO */ }

    // TODO: print "Sorry, you already turned the crank"
    public void ejectQuarter()  { /* TODO */ }

    // TODO: print "Turning twice doesn't get you another gumball!"
    public void turnCrank()     { /* TODO */ }

    // TODO: call gumballMachine.releaseBall().
    //       Then, if gumballMachine.getCount() > 0, move to NoQuarterState.
    //       Otherwise print "Oops, out of gumballs!" and move to SoldOutState.
    public void dispense()      { /* TODO */ }
}
