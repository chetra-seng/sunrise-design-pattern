public class StarbuzzCoffee {
    public static void main(String[] args) {
        // Order 1: a plain espresso
        Beverage b1 = new Espresso();
        System.out.println(b1.getDescription() + " $" + String.format("%.2f", b1.cost()));
        // Expected: "Espresso $1.99"

        // Order 2: house blend with double mocha and whip
        Beverage b2 = new HouseBlend();
        b2 = new Mocha(b2);
        b2 = new Mocha(b2);
        b2 = new Whip(b2);
        System.out.println(b2.getDescription() + " $" + String.format("%.2f", b2.cost()));
        // Expected: "House Blend Coffee, Mocha, Mocha, Whip $1.39"

        // TODO: Exercise Step 2 — add a DarkRoast with Soy order here
    }
}
