public class GumballMachineTestDrive {
    public static void main(String[] args) {
        GumballMachine machine = new GumballMachine(2);
        System.out.println(machine);

        machine.insertQuarter();
        machine.turnCrank();          // one gumball out, one left
        System.out.println(machine);

        machine.insertQuarter();
        machine.ejectQuarter();       // changed our mind
        machine.turnCrank();          // no quarter: nothing happens
        System.out.println(machine);

        machine.insertQuarter();
        machine.turnCrank();          // last gumball: machine sells out
        machine.insertQuarter();      // refused
        System.out.println(machine);
    }
}
