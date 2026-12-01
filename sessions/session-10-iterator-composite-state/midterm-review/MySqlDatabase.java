/** Stands in for a real database driver. */
public class MySqlDatabase {
    public void insert(String table, String row) {
        System.out.println("[mysql] INSERT INTO " + table + ": " + row);
    }
}
