# Session 12 — Iterator, Composite & State

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Sessions 1–3 (SRP, OCP) are prerequisites — all three patterns here connect to SRP.
- Session 6 (Strategy) is helpful before the State section, because State and Strategy have the same class structure but different intent.

**By the end you'll be able to:**
- Implement an Iterator to traverse a collection without exposing its internals.
- Explain how Iterator supports the Single Responsibility Principle.
- Apply the Composite Pattern to treat individual items and groups uniformly.
- Build a State machine using the State Pattern.
- Distinguish State from Strategy — same diagram, different intent.

---

## Part 1 — The Iterator Pattern

### Two menus, two representations

Objectville Diner (Array-based menu) just merged with Objectville Pancake House (ArrayList-based menu). The new `Waitress` must print items from both menus. The problem:

```java
// DinerMenu uses an Array of fixed size
MenuItem[] dinerItems = dinerMenu.getMenuItems();
for (int i = 0; i < dinerItems.length; i++) {
    System.out.println(dinerItems[i].getName());
}

// PancakeHouseMenu uses an ArrayList
ArrayList<MenuItem> breakfastItems = pancakeHouseMenu.getMenuItems();
for (int i = 0; i < breakfastItems.size(); i++) {
    System.out.println(breakfastItems.get(i).getName());
}
```

The `Waitress` must know about both internal representations. Every new menu type means more code changes in `Waitress`.

> **Pause.** Which principle is violated here? The Waitress is responsible for both iteration logic AND menu formatting. What principle says these should be separate?

---

### Encapsulating iteration with an Iterator

Both menus implement a common `Iterator` interface:

```java
public interface Iterator {
    boolean hasNext();
    Object  next();
}
```

`DinerMenuIterator` wraps the Array:

```java
public class DinerMenuIterator implements Iterator {
    MenuItem[] items;
    int position = 0;

    public DinerMenuIterator(MenuItem[] items) { this.items = items; }

    public boolean hasNext() { return position < items.length && items[position] != null; }
    public Object  next()    { return items[position++]; }
}
```

Now `Waitress` is the same for both menus:

```java
void printMenu(Iterator iterator) {
    while (iterator.hasNext()) {
        MenuItem item = (MenuItem) iterator.next();
        System.out.println(item.getName() + " -- " + item.getDescription() + " " + item.getPrice());
    }
}
```

---

### The Iterator Pattern defined

> **The Iterator Pattern** provides a way to access the elements of an aggregate object sequentially without exposing its underlying representation.

![Iterator class diagram](./assets/iterator-class-diagram.png)

Key benefit: iteration responsibility moves from the aggregate to the iterator. The aggregate stays focused on managing its collection; the iterator handles the traversal. This is **SRP** in action.

In modern Java, use `java.util.Iterator<T>` — `ArrayList`, `LinkedList`, and any class implementing `Iterable<T>` provide iterators automatically.

---

## Part 2 — The Composite Pattern

### Menus with sub-menus

The diner wants to add a Dessert sub-menu inside the Dinner menu. With the current design, `Waitress` must handle `Menu` objects *and* `MenuItem` objects differently — and if a menu has sub-menus, you need to recurse.

> **Pause.** Why can't you just add a sub-menu as another `MenuItem`? What would change in the Waitress?

The Composite Pattern solves this by making both `Menu` and `MenuItem` implement the same interface, so they can be treated uniformly.

---

### Building the Composite

```java
public abstract class MenuComponent {
    public String getName()        { throw new UnsupportedOperationException(); }
    public String getDescription() { throw new UnsupportedOperationException(); }
    public double getPrice()       { throw new UnsupportedOperationException(); }
    public boolean isVegetarian()  { throw new UnsupportedOperationException(); }
    public void print()            { throw new UnsupportedOperationException(); }
    public void add(MenuComponent c)    { throw new UnsupportedOperationException(); }
    public void remove(MenuComponent c) { throw new UnsupportedOperationException(); }
    public MenuComponent getChild(int i){ throw new UnsupportedOperationException(); }
}
```

`MenuItem` (leaf) and `Menu` (composite) both extend `MenuComponent`. `Menu` holds a list of `MenuComponent` children — which can be either `MenuItem` leaves or nested `Menu` composites.

---

### The Composite Pattern defined

> **The Composite Pattern** composes objects into tree structures to represent part-whole hierarchies. Composite lets clients treat individual objects and compositions of objects uniformly.

![Composite class diagram](./assets/composite-class-diagram.png)

| Role | Menu example |
|---|---|
| **Component** | `MenuComponent` (abstract) |
| **Leaf** | `MenuItem` |
| **Composite** | `Menu` — holds children, delegates `print()` recursively |
| **Client** | `Waitress` — works with `MenuComponent` uniformly |

Trade-off: Composite gives up some type safety (the `add()`/`remove()` methods on a leaf throw exceptions) in exchange for *transparency* — the client code doesn't need to know whether it has a leaf or a composite.

---

## Part 3 — The State Pattern

### The gumball machine

A gumball machine has four states: `NoCoin`, `HasCoin`, `GumballSold`, `Empty`. Behavior changes with state. Initial approach: one `GumballMachine` class with `if/else` for each state in each method:

```java
// if state == HAS_QUARTER
if (state == HAS_QUARTER) {
    System.out.println("You turned...");
    state = SOLD;
    dispense();
}
// 20+ more branches for the other states...
```

![Gumball machine state machine](./assets/state-machine-gumball.png)

The problem: adding a new state (like a 10% winner state) means reopening `GumballMachine` and touching all the `if/else` blocks. Violates OCP.

> **Pause.** There are 4 states and 4 actions. How many `if/else` branches are in the original design? If you add one more state, how many files change?

---

### State Pattern: encapsulate each state

```java
public interface State {
    void insertCoin();
    void ejectCoin();
    void turnCrank();
    void dispense();
}
```

Each state becomes its own class. `GumballMachine` holds a reference to the current state and delegates to it:

```java
public class GumballMachine {
    State noCoinState;
    State hasCoinState;
    State soldState;
    State emptyState;

    State state;   // current state

    public void insertCoin() { state.insertCoin(); }
    public void ejectCoin()  { state.ejectCoin();  }
    public void turnCrank()  { state.turnCrank();  state.dispense(); }

    void setState(State state) { this.state = state; }
    // getters for each state object
}
```

Adding a `WinnerState` now means writing one new class — no existing class changes (OCP!).

---

### The State Pattern defined

> **The State Pattern** allows an object to alter its behavior when its internal state changes. The object will appear to change its class.

![State class diagram](./assets/state-class-diagram.png)

| Role | Gumball example |
|---|---|
| **Context** | `GumballMachine` — holds reference to current state |
| **State** (interface) | `State` — defines all actions |
| **ConcreteState** | `NoCoinState`, `HasCoinState`, `SoldState`, `EmptyState` |

**State vs. Strategy:** the class diagrams look identical. The difference is intent: Strategy encapsulates interchangeable *algorithms* chosen by the client; State encapsulates *behavior that changes with internal conditions*, transitions are usually driven by the states themselves.

---

## Exercise

**Iterator:**
- `MenuItem.java`, `DinerMenu.java`, `PancakeHouseMenu.java` are provided.
- `DinerMenuIterator.java` is stubbed. Implement `hasNext()` and `next()`.
- In `MenuTestDrive`, use the iterators to print all menu items from both menus with a single `printMenu()` method.

**State:**
- `State.java` interface is provided with four methods.
- `NoCoinState.java` is fully implemented as a reference.
- `HasCoinState.java` and `SoldState.java` are stubbed with `// TODO:`. Fill in the state transitions.
- Run `GumballMachineTestDrive` and confirm the machine's behavior changes correctly.

---

## Recap

- **Iterator** provides a way to access the elements of a collection sequentially without exposing its underlying representation. Separates the traversal from the collection.
- Single Responsibility: by moving iteration into its own class, collection classes no longer manage traversal — one reason to change each.
- **Composite** lets you treat individual objects and compositions of objects uniformly. Trees of objects where leaves and branches share the same interface.
- Composite trade-off: the common interface forces leaves to implement methods that don't apply (e.g., `add()` on a leaf). The benefit — uniform treatment — usually outweighs the cost.
- **State** allows an object to alter its behavior when its internal state changes. It looks like Strategy but the intent differs: Strategy chooses an algorithm; State manages internal transitions.
- Moving state logic into State classes eliminates the conditionals that would otherwise sprawl through the Context.

---

## Glossary

| Term | Meaning |
|---|---|
| Iterator Pattern | Provides sequential access to a collection without exposing its internal structure. |
| Aggregate | The collection that creates and returns an iterator. |
| Composite Pattern | A tree of objects where leaves and branches share the same interface. |
| Component (Composite) | The common interface for both leaves and composites. |
| Leaf | An element with no children in the composite tree. |
| Composite node | An element that holds children and delegates operations to them. |
| State Pattern | Lets an object change behavior when its internal state changes; appears to change its class. |
| Context (State) | The object whose behavior changes — it holds a reference to the current state. |
| ConcreteState | Implements the behavior for one particular state; usually handles transitions too. |
| State vs Strategy | Identical structure; different intent: State manages transitions, Strategy picks an algorithm. |

---

## Take it home

> Find a class in code you know that uses a long `switch` or `if-else` chain on some "mode" or "status" field. Write three sentences: what are the states, what would each ConcreteState class be responsible for, and how would removing the `switch` improve readability?
