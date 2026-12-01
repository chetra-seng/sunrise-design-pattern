import java.util.Iterator;

/** Stores its items in a fixed-size ARRAY. */
public class DinerMenu implements Menu {
    static final int MAX_ITEMS = 6;
    int numberOfItems = 0;
    MenuItem[] menuItems;

    public DinerMenu() {
        menuItems = new MenuItem[MAX_ITEMS];
        addItem("Vegetarian BLT", "(Fakin') Bacon with Lettuce & Tomato", true,  2.99);
        addItem("BLT",            "Bacon with Lettuce & Tomato",           false, 2.99);
        addItem("Soup of the Day","Cup of the soup of the day",            false, 3.29);
        addItem("Hotdog",         "A hot dog with sauerkraut",             false, 3.05);
    }

    public final void addItem(String name, String desc, boolean vegetarian, double price) {
        if (numberOfItems >= MAX_ITEMS) {
            System.err.println("Sorry, menu is full!");
        } else {
            menuItems[numberOfItems++] = new MenuItem(name, desc, vegetarian, price);
        }
    }

    // An array has no iterator() of its own, so we supply one.
    @Override
    public Iterator<MenuItem> createIterator() {
        return new DinerMenuIterator(menuItems);
    }
}
