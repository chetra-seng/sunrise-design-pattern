# Session 10 — Iterator, Composite & State

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Sessions 1–3 (SRP, OCP) are prerequisites — all three patterns here connect to SRP.
- Session 6 (Strategy) is helpful before the State section, because State and Strategy have the same class structure but different intent.
- The **midterm code review** takes the last 40 minutes of this session.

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
List<MenuItem> breakfastItems = pancakeHouseMenu.getMenuItems();
for (int i = 0; i < breakfastItems.size(); i++) {
    System.out.println(breakfastItems.get(i).getName());
}
```

The `Waitress` must know about both internal representations. Every new menu type means more code changes in `Waitress`.

> **Pause.** Which principle is violated here? The Waitress is responsible for both iteration logic AND menu formatting. What principle says these should be separate?

---

### Encapsulating iteration with an Iterator

What varies is *how each menu is walked through*. So we encapsulate that. Java already has the interface we need, `java.util.Iterator<T>`:

```java
public interface Iterator<T> {     // from java.util — you do not write this
    boolean hasNext();
    T next();
}
```

Both menus agree to hand out one of these:

```java
public interface Menu {
    Iterator<MenuItem> createIterator();
}
```

`PancakeHouseMenu` has nothing to write, because `ArrayList` can already produce an iterator:

```java
public Iterator<MenuItem> createIterator() {
    return menuItems.iterator();
}
```

An array cannot, so `DinerMenu` supplies its own small class:

```java
public class DinerMenuIterator implements Iterator<MenuItem> {
    MenuItem[] items;
    int position = 0;

    public DinerMenuIterator(MenuItem[] items) { this.items = items; }

    public boolean hasNext() {
        return position < items.length && items[position] != null;
    }

    public MenuItem next() {
        MenuItem item = items[position];
        position = position + 1;
        return item;
    }
}
```

Now the `Waitress` needs exactly one loop, for every menu there is or ever will be. Because the iterator is typed (`Iterator<MenuItem>`), there is no cast:

```java
void printMenu(Iterator<MenuItem> iterator) {
    while (iterator.hasNext()) {
        MenuItem item = iterator.next();
        System.out.println(item.getName() + ", " + item.getPrice() + " -- " + item.getDescription());
    }
}
```

---

### The Iterator Pattern defined

> **The Iterator Pattern** provides a way to access the elements of an aggregate object sequentially without exposing its underlying representation.

![Iterator class diagram](./assets/iterator-class-diagram.png)

Key benefit: iteration responsibility moves from the aggregate to the iterator. The aggregate stays focused on managing its collection; the iterator handles the traversal. This is **SRP** in action.

In the class diagram, `Menu` is the *Aggregate*, `PancakeHouseMenu` and `DinerMenu` are *ConcreteAggregates*, and `DinerMenuIterator` is a *ConcreteIterator*. Every Java collection (`ArrayList`, `LinkedList`, `HashSet`...) already plays this game: each one has an `iterator()` method, which is also what makes the `for (MenuItem item : items)` loop work.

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

The whole trick is in `Menu.print()`. It prints its own heading, then asks each child to print itself — without checking what the child is:

```java
public class Menu extends MenuComponent {
    List<MenuComponent> menuComponents = new ArrayList<>();
    // ...
    public void print() {
        System.out.println("\n" + getName() + ", " + getDescription());
        System.out.println("---------------------");

        for (MenuComponent menuComponent : menuComponents) {
            menuComponent.print();   // a MenuItem prints one line; a Menu does this same loop again
        }
    }
}
```

If the child is a `MenuItem`, it prints itself. If the child is another `Menu`, that menu runs the same loop over *its* children. The recursion walks the whole tree, however deep, and the `Waitress` only ever calls `allMenus.print()`.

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

The gumball company sends us this diagram of how the machine should work:

![Gumball machine state diagram: No Quarter, Has Quarter, Gumball Sold and Out of Gumballs, with the actions that move between them](./assets/state-machine-gumball.png)

Four states — *No Quarter*, *Has Quarter*, *Gumball Sold*, *Out of Gumballs* — and four actions: insert quarter, eject quarter, turn crank, dispense. What an action does depends on the state the machine is in. The first approach: one `GumballMachine` class with an `if/else` over the states inside every action method:

```java
// if state == HAS_QUARTER
if (state == HAS_QUARTER) {
    System.out.println("You turned...");
    state = SOLD;
    dispense();
}
// ...and the same four-way branch again in insertQuarter(), ejectQuarter() and dispense()
```

The problem: adding a new state (like a 10% winner state) means reopening `GumballMachine` and touching all the `if/else` blocks. Violates OCP.

> **Pause.** There are 4 states and 4 actions. How many `if/else` branches are in the original design? If you add one more state, how many files change?

---

### State Pattern: encapsulate each state

```java
public interface State {
    void insertQuarter();
    void ejectQuarter();
    void turnCrank();
    void dispense();
}
```

Each state becomes its own class. `GumballMachine` holds a reference to the current state and delegates to it:

```java
public class GumballMachine {
    State soldOutState;
    State noQuarterState;
    State hasQuarterState;
    State soldState;

    State state;   // current state

    public void insertQuarter() { state.insertQuarter(); }
    public void ejectQuarter()  { state.ejectQuarter();  }
    public void turnCrank()  { state.turnCrank();  state.dispense(); }

    void setState(State state) { this.state = state; }
    // getters for each state object
}
```

Each state class answers all four actions for *its* situation, and decides which state comes next:

```java
public class NoQuarterState implements State {
    GumballMachine gumballMachine;

    public NoQuarterState(GumballMachine gumballMachine) {
        this.gumballMachine = gumballMachine;
    }

    public void insertQuarter() {
        System.out.println("You inserted a quarter");
        gumballMachine.setState(gumballMachine.getHasQuarterState());   // the transition
    }
    public void ejectQuarter() { System.out.println("You haven't inserted a quarter"); }
    public void turnCrank()    { System.out.println("You turned, but there's no quarter"); }
    public void dispense()     { System.out.println("You need to pay first"); }
}
```

Adding a `WinnerState` (one customer in ten gets two gumballs) now means writing one new class and changing the one state that leads into it. The `if/else` blocks are gone, so there is nothing else to reopen.

---

### The State Pattern defined

> **The State Pattern** allows an object to alter its behavior when its internal state changes. The object will appear to change its class.

![State class diagram](./assets/state-class-diagram.png)

| Role | Gumball example |
|---|---|
| **Context** | `GumballMachine` — holds reference to current state |
| **State** (interface) | `State` — defines all actions |
| **ConcreteState** | `NoQuarterState`, `HasQuarterState`, `SoldState`, `SoldOutState` |

**State vs. Strategy:** the class diagrams look identical. The difference is intent: Strategy encapsulates interchangeable *algorithms* chosen by the client; State encapsulates *behavior that changes with internal conditions*, transitions are usually driven by the states themselves.

---

## Exercise

Open one project folder at a time in IntelliJ IDEA. Each project has its own `pom.xml` and Java files under `src/main/java`.

### 1. Iterator (`iterator-and-state`, ~10 min)

- `MenuItem`, `Menu`, `DinerMenu` and `PancakeHouseMenu` are provided.
- `DinerMenuIterator.java` is stubbed. Implement `hasNext()` and `next()`.
- In IntelliJ, press ▶ next to `main` in `MenuTestDrive.java`. Before your change the LUNCH section is empty. After it:

```
--- BREAKFAST ---
K&B's Pancake Breakfast      $2.99  (v)
Regular Pancake Breakfast    $2.99  
Blueberry Pancakes           $3.49  (v)
Waffles                      $3.59  (v)

--- LUNCH ---
Vegetarian BLT               $2.99  (v)
BLT                          $2.99  
Soup of the Day              $3.29  
Hotdog                       $3.05  
```

### 2. State (`iterator-and-state`, ~20 min)

- `State.java`, `GumballMachine.java`, `NoQuarterState.java` and `SoldOutState.java` are complete. Read `NoQuarterState` first.
- `HasQuarterState.java` and `SoldState.java` are stubbed with `// TODO:`. Fill in the messages and the transitions. Keep the state diagram next to you.
- In IntelliJ, press ▶ next to `main` in `GumballMachineTestDrive.java`. The machine starts with two gumballs. Expected output:

```

----- Gumball Machine -----
Gumballs: 2
State: NoQuarterState

You inserted a quarter
You turned...
A gumball comes rolling out the slot...

----- Gumball Machine -----
Gumballs: 1
State: NoQuarterState

You inserted a quarter
Quarter returned
You turned, but there's no quarter
You need to pay first

----- Gumball Machine -----
Gumballs: 1
State: NoQuarterState

You inserted a quarter
You turned...
A gumball comes rolling out the slot...
Oops, out of gumballs!
You can't insert a quarter, the machine is sold out

----- Gumball Machine -----
Gumballs: 0
State: SoldOutState

```

### 3. Composite (`composite`, ~10 min)

This lives in its own folder because its `MenuItem` is a different class from the Iterator one (here it extends `MenuComponent`).

- `MenuComponent`, `MenuItem`, `Waitress` and `MenuTestDrive` are complete.
- `Menu.print()` has one `// TODO:`: loop over the children and call `print()` on each.
- In IntelliJ, press ▶ next to `main` in this project's `MenuTestDrive.java`. Before your change only the "ALL MENUS" heading prints. After it, the pancake menu, the diner menu **and the dessert menu nested inside the diner menu** all print.

The solutions will be handed out after class.

---

## Midterm code review (in class, ~40 min)

No new material. Open the `midterm-review` project in IntelliJ and press ▶ next to `main` in `Main.java`. Review this unfamiliar codebase the way you would review a colleague's pull request. It compiles and runs; do not fix it, review it.

**In pairs, 25 minutes.** Read the code and write down:

1. **Two SOLID violations.** For each: the file and line, which principle, and the *symptom* it will cause (rigidity, fragility or immobility from session 1).
2. **Two pattern opportunities.** For each: the place in the code, the pattern you would apply, and what gets easier afterwards. Use the patterns from sessions 6–10: Strategy, Observer, Decorator, the factories, Singleton, Command, Adapter, Facade, Template Method, Iterator, Composite, State.
3. **One place you would leave alone**, even though a pattern *could* fit, and why.

**Whole class, 15 minutes.** Each pair presents its strongest finding. The rule for the room: disagree with the reasoning, not the person.

You are graded on the quality of the reasoning, not on how many issues you list. "This `switch` on order type appears in three methods, so adding a type means three edits — State or Strategy would make it one new class" is a full-marks answer. "This could use a factory" is not.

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
