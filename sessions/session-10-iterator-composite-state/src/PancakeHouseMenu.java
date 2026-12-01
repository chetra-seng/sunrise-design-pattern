import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Stores its items in an ARRAYLIST. */
public class PancakeHouseMenu implements Menu {
    List<MenuItem> menuItems = new ArrayList<>();

    public PancakeHouseMenu() {
        addItem("K&B's Pancake Breakfast", "Pancakes with scrambled eggs and toast", true,  2.99);
        addItem("Regular Pancake Breakfast","Pancakes with fried eggs, sausage",     false, 2.99);
        addItem("Blueberry Pancakes",       "Pancakes made with fresh blueberries",  true,  3.49);
        addItem("Waffles",                  "Waffles with your choice of blueberries or strawberries", true, 3.59);
    }

    public final void addItem(String name, String desc, boolean vegetarian, double price) {
        menuItems.add(new MenuItem(name, desc, vegetarian, price));
    }

    // ArrayList already knows how to make an iterator. Nothing to write.
    @Override
    public Iterator<MenuItem> createIterator() {
        return menuItems.iterator();
    }
}
