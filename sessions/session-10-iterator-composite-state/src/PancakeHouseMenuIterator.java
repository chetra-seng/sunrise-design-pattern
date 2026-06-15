import java.util.ArrayList;

/** Provided as a reference implementation — compare with DinerMenuIterator. */
public class PancakeHouseMenuIterator implements Iterator {
    ArrayList<MenuItem> items;
    int position = 0;

    public PancakeHouseMenuIterator(ArrayList<MenuItem> items) {
        this.items = items;
    }

    public boolean hasNext() { return position < items.size(); }
    public Object  next()    { return items.get(position++); }
}
