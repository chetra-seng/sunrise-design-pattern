import java.util.Iterator;

/**
 * Walks through the DinerMenu's array.
 * It implements Java's own java.util.Iterator, so any code that already
 * understands iterators can use it.
 */
public class DinerMenuIterator implements Iterator<MenuItem> {
    MenuItem[] items;
    int position = 0;

    public DinerMenuIterator(MenuItem[] items) {
        this.items = items;
    }

    // TODO: Implement hasNext().
    //       Return true if 'position' is still inside the array AND the item
    //       at 'position' is not null. (The array has 6 slots but only 4 items.)
    @Override
    public boolean hasNext() {
        // TODO
        return false;
    }

    // TODO: Implement next().
    //       Return the item at 'position', then move 'position' forward by one.
    @Override
    public MenuItem next() {
        // TODO
        return null;
    }
}
