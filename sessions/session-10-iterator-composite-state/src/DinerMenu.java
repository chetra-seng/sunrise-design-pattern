public class DinerMenu {
    static final int MAX_ITEMS = 6;
    int numberOfItems = 0;
    MenuItem[] menuItems;

    public DinerMenu() {
        menuItems = new MenuItem[MAX_ITEMS];
        addItem("Vegetarian BLT", "(Fakin') Bacon with Lettuce & Tomato", true,  2.99);
        addItem("BLT",            "Bacon with Lettuce & Tomato",           false, 2.99);
        addItem("Soup of the Day","Cup of the soup of the day",            false, 3.29);
        addItem("Hotdog",         "A hot dog with saurkraut",              false, 3.05);
    }

    public void addItem(String name, String desc, boolean vegetarian, double price) {
        if (numberOfItems >= MAX_ITEMS) {
            System.err.println("Sorry, menu is full!");
        } else {
            menuItems[numberOfItems++] = new MenuItem(name, desc, vegetarian, price);
        }
    }

    public MenuItem[] getMenuItems() { return menuItems; }

    public Iterator createIterator() {
        return new DinerMenuIterator(menuItems);
    }
}
