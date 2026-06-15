/**
 * AbstractClass in the Template Method Pattern.
 * prepareRecipe() is the template method — it defines the algorithm skeleton.
 * brew() and addCondiments() are abstract: subclasses must implement them.
 */
public abstract class CaffeineBeverage {

    // Template method — final so subclasses cannot change the algorithm order
    final void prepareRecipe() {
        boilWater();
        brew();
        pourInCup();
        addCondiments();
    }

    // These steps vary by beverage — subclasses implement them
    abstract void brew();
    abstract void addCondiments();

    // These steps are the same for all beverages
    void boilWater() {
        System.out.println("Boiling water");
    }

    void pourInCup() {
        System.out.println("Pouring into cup");
    }
}
