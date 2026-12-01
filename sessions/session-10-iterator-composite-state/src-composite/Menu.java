import java.util.ArrayList;
import java.util.List;

/** Composite: holds children, which can be MenuItems or other Menus. */
public class Menu extends MenuComponent {
    List<MenuComponent> menuComponents = new ArrayList<>();
    String name;
    String description;

    public Menu(String name, String description) {
        this.name        = name;
        this.description = description;
    }

    @Override public void add(MenuComponent menuComponent)    { menuComponents.add(menuComponent); }
    @Override public void remove(MenuComponent menuComponent) { menuComponents.remove(menuComponent); }
    @Override public MenuComponent getChild(int i)            { return menuComponents.get(i); }

    @Override public String getName()        { return name; }
    @Override public String getDescription() { return description; }

    @Override
    public void print() {
        System.out.print("\n" + getName());
        System.out.println(", " + getDescription());
        System.out.println("---------------------");

        // TODO: loop over menuComponents and call print() on each child.
        //       Do NOT check whether a child is a Menu or a MenuItem.
        //       If the child is a Menu, its own print() will loop over ITS children.
        //       That is the recursion that walks the whole tree.
    }
}
