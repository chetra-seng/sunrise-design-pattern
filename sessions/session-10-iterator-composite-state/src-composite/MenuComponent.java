/**
 * Component: the one type the client works with.
 * Both a single MenuItem (leaf) and a whole Menu (composite) are MenuComponents.
 * Each method throws by default; a subclass overrides only the ones that make sense for it.
 */
public abstract class MenuComponent {

    // Methods that make sense for a composite (Menu)
    public void add(MenuComponent menuComponent)    { throw new UnsupportedOperationException(); }
    public void remove(MenuComponent menuComponent) { throw new UnsupportedOperationException(); }
    public MenuComponent getChild(int i)            { throw new UnsupportedOperationException(); }

    // Methods that make sense for a leaf (MenuItem), and partly for a Menu
    public String  getName()        { throw new UnsupportedOperationException(); }
    public String  getDescription() { throw new UnsupportedOperationException(); }
    public double  getPrice()       { throw new UnsupportedOperationException(); }
    public boolean isVegetarian()   { throw new UnsupportedOperationException(); }

    // The operation both must support
    public void print()             { throw new UnsupportedOperationException(); }
}
