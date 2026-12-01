/**
 * The Context. It holds one object per state and a reference to the current one.
 * Every action is simply passed on to the current state. There is no if/else here.
 */
public class GumballMachine {
    State soldOutState;
    State noQuarterState;
    State hasQuarterState;
    State soldState;

    State state;
    int count = 0;

    public GumballMachine(int numberGumballs) {
        soldOutState    = new SoldOutState(this);
        noQuarterState  = new NoQuarterState(this);
        hasQuarterState = new HasQuarterState(this);
        soldState       = new SoldState(this);

        this.count = numberGumballs;
        state = (numberGumballs > 0) ? noQuarterState : soldOutState;
    }

    public void insertQuarter() { state.insertQuarter(); }
    public void ejectQuarter()  { state.ejectQuarter();  }

    public void turnCrank() {
        state.turnCrank();
        state.dispense();   // dispense is an internal action, not something the customer does
    }

    void releaseBall() {
        System.out.println("A gumball comes rolling out the slot...");
        if (count > 0) {
            count = count - 1;
        }
    }

    void setState(State state)   { this.state = state; }
    State getSoldOutState()      { return soldOutState; }
    State getNoQuarterState()    { return noQuarterState; }
    State getHasQuarterState()   { return hasQuarterState; }
    State getSoldState()         { return soldState; }
    int   getCount()             { return count; }

    @Override
    public String toString() {
        return String.format("%n----- Gumball Machine -----%nGumballs: %d%nState: %s%n",
                count, state.getClass().getSimpleName());
    }
}
