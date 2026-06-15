public abstract class CondimentDecorator extends Beverage {

    // TODO: declare a protected Beverage field named beverage

    public CondimentDecorator(Beverage beverage) {
        // TODO: store beverage in the field
    }

    // All concrete decorators must re-implement getDescription()
    public abstract String getDescription();
}
