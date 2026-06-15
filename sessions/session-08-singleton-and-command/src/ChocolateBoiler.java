/**
 * Singleton example: a chocolate boiler that must have exactly one instance.
 *
 * This is provided as a reference implementation.
 * The Singleton logic is already filled in — read it to understand the pattern.
 */
public class ChocolateBoiler {
    private boolean empty;
    private boolean boiled;

    // The single instance, lazily initialised.
    private static ChocolateBoiler uniqueInstance;

    // Private constructor: no one outside this class can call new ChocolateBoiler().
    private ChocolateBoiler() {
        empty  = true;
        boiled = false;
    }

    /**
     * Returns the one and only ChocolateBoiler instance.
     * Creates it on the first call; returns the same object on every subsequent call.
     *
     * NOTE: this simple implementation is NOT thread-safe.
     * For thread safety, either synchronize this method or use eager initialisation.
     */
    public static ChocolateBoiler getInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new ChocolateBoiler();
        }
        return uniqueInstance;
    }

    public void fill() {
        if (isEmpty()) {
            empty  = false;
            boiled = false;
            System.out.println("Filling the boiler with a milk/chocolate mixture.");
        }
    }

    public void drain() {
        if (!isEmpty() && isBoiled()) {
            empty = true;
            System.out.println("Draining the boiled milk and chocolate.");
        }
    }

    public void boil() {
        if (!isEmpty() && !isBoiled()) {
            boiled = true;
            System.out.println("Bringing the mixture to a boil.");
        }
    }

    public boolean isEmpty()  { return empty; }
    public boolean isBoiled() { return boiled; }
}
