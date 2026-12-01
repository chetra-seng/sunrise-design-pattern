import java.util.Iterator;

/**
 * What the client needs from any menu: a way to walk through its items.
 * It says nothing about arrays or lists.
 */
public interface Menu {
    Iterator<MenuItem> createIterator();
}
