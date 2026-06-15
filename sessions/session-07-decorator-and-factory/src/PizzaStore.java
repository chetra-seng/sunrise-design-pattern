public abstract class PizzaStore {

    public Pizza orderPizza(String type) {
        Pizza pizza = createPizza(type);
        pizza.prepare();
        pizza.bake();
        pizza.cut();
        pizza.box();
        return pizza;
    }

    // TODO: Declare the factory method.
    //       It takes a String type and returns a Pizza.
    //       It must be abstract so subclasses are forced to implement it.
    abstract Pizza createPizza(String type);
}
