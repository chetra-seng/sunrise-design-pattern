public class HasQuarterState implements State {
    GumballMachine gumballMachine;

    public HasQuarterState(GumballMachine gumballMachine) {
        this.gumballMachine = gumballMachine;
    }

    // TODO: print "You can't insert another quarter"
    public void insertQuarter() { /* TODO */ }

    // TODO: print "Quarter returned", then move the machine to NoQuarterState
    public void ejectQuarter()  { /* TODO */ }

    // TODO: print "You turned...", then move the machine to SoldState
    public void turnCrank()     { /* TODO */ }

    // TODO: print "No gumball dispensed"
    public void dispense()      { /* TODO */ }
}
