public class Whip extends CondimentDecorator {

    public Whip(Beverage beverage) {
        super(beverage);
    }

    @Override
    public String getDescription() {
        // TODO: return beverage.getDescription() + ", Whip"
        return "";
    }

    @Override
    public double cost() {
        // TODO: return beverage.cost() + 0.10
        return 0;
    }
}
