/**
 * Our own Iterator interface (before java.util.Iterator).
 * In production code, use java.util.Iterator<T>.
 */
public interface Iterator {
    boolean hasNext();
    Object  next();
}
