public class GumballMachineTestDrive {
    public static void main(String[] args) {
        GumballMachine machine = new GumballMachine(5);
        System.out.println(machine);

        machine.insertCoin();
        machine.turnCrank();
        System.out.println(machine);

        machine.insertCoin();
        machine.ejectCoin();
        machine.turnCrank();
        System.out.println(machine);

        machine.insertCoin();
        machine.turnCrank();
        machine.insertCoin();
        machine.turnCrank();
        machine.ejectCoin();
        System.out.println(machine);
    }
}
