public abstract class Duck {
    // TODO: declare two protected fields:
    //   FlyBehavior   flyBehavior
    //   QuackBehavior quackBehavior

    public void performFly() {
        // TODO: delegate to flyBehavior
    }

    public void performQuack() {
        // TODO: delegate to quackBehavior
    }

    public void setFlyBehavior(FlyBehavior fb) {
        // TODO: assign fb to flyBehavior
    }

    public void setQuackBehavior(QuackBehavior qb) {
        // TODO: assign qb to quackBehavior
    }

    public void swim() {
        System.out.println("All ducks float, even decoys!");
    }

    public abstract void display();
}
