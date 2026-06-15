public class GumballMachine {
    State noCoinState;
    State hasCoinState;
    State soldState;
    State emptyState;
    State state;
    int count = 0;

    public GumballMachine(int gumballCount) {
        noCoinState  = new NoCoinState(this);
        hasCoinState = new HasCoinState(this);
        soldState    = new SoldState(this);
        emptyState   = new EmptyState(this);

        count = gumballCount;
        state = (count > 0) ? noCoinState : emptyState;
    }

    public void insertCoin() { state.insertCoin(); }
    public void ejectCoin()  { state.ejectCoin();  }
    public void turnCrank()  { state.turnCrank();  state.dispense(); }

    void releaseBall() {
        System.out.println("A gumball comes rolling out the slot...");
        if (count != 0) count--;
    }

    void setState(State state)    { this.state = state; }
    State getNoCoinState()        { return noCoinState; }
    State getHasCoinState()       { return hasCoinState; }
    State getSoldState()          { return soldState; }
    State getEmptyState()         { return emptyState; }
    int   getCount()              { return count; }

    @Override
    public String toString() {
        return String.format("%n----- Gumball Machine -----%nGumballs: %d%nState: %s%n",
                count, state.getClass().getSimpleName());
    }
}
