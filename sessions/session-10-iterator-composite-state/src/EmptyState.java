/** Provided as a reference implementation. */
public class EmptyState implements State {
    GumballMachine gumballMachine;

    public EmptyState(GumballMachine gumballMachine) {
        this.gumballMachine = gumballMachine;
    }

    public void insertCoin() { System.out.println("You can't insert a coin, the machine is empty"); }
    public void ejectCoin()  { System.out.println("You can't eject, you haven't inserted a coin yet"); }
    public void turnCrank()  { System.out.println("You turned, but there are no gumballs"); }
    public void dispense()   { System.out.println("No gumball dispensed"); }
}
