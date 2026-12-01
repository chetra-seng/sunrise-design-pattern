import java.util.Iterator;

public class MenuTestDrive {

    // One loop for every kind of menu. No array code, no list code, no casts.
    static void printMenu(Iterator<MenuItem> iterator) {
        while (iterator.hasNext()) {
            MenuItem item = iterator.next();
            System.out.printf("%-28s $%.2f  %s%n",
                    item.getName(),
                    item.getPrice(),
                    item.isVegetarian() ? "(v)" : "");
        }
    }

    public static void main(String[] args) {
        Menu pancakeMenu = new PancakeHouseMenu();
        Menu dinerMenu   = new DinerMenu();

        System.out.println("--- BREAKFAST ---");
        printMenu(pancakeMenu.createIterator());

        System.out.println("\n--- LUNCH ---");
        printMenu(dinerMenu.createIterator());
    }
}
