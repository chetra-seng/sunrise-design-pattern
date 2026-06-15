public class MenuTestDrive {

    static void printMenu(Iterator iterator) {
        while (iterator.hasNext()) {
            MenuItem item = (MenuItem) iterator.next();
            System.out.printf("%-35s $%.2f  %s%n",
                    item.getName(),
                    item.getPrice(),
                    item.isVegetarian() ? "(v)" : "");
        }
    }

    public static void main(String[] args) {
        PancakeHouseMenu pancakeMenu = new PancakeHouseMenu();
        DinerMenu        dinerMenu   = new DinerMenu();

        System.out.println("--- BREAKFAST ---");
        printMenu(pancakeMenu.createIterator());

        System.out.println("\n--- LUNCH ---");
        printMenu(dinerMenu.createIterator());
    }
}
