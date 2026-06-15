public class MiniDuckSimulator {
    public static void main(String[] args) {
        Duck mallard = new MallardDuck();
        mallard.display();
        mallard.performFly();
        mallard.performQuack();

        System.out.println();

        Duck rubber = new RubberDuck();
        rubber.display();
        rubber.performFly();    // should do nothing (FlyNoWay)
        rubber.performQuack();  // should print "Squeak"

        System.out.println();

        // TODO: demonstrate runtime strategy swap —
        //   give the mallard a MuteQuack and call performQuack() again
    }
}
