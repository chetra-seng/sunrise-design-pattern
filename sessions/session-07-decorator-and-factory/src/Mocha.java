public class Mocha extends CondimentDecorator {

    public Mocha(Beverage beverage) {
        super(beverage);
    }

    @Override
    public String getDescription() {
        // TODO: return beverage.getDescription() + ", Mocha"
        return "";
    }

    @Override
    public double cost() {
        // TODO: return beverage.cost() + 0.20
        return 0;
    }
}
