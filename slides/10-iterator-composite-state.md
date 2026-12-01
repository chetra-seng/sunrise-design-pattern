---
layout: section
---

# Session 10 — Iterator, Composite & State

---
layout: default
---

# Learning Objectives

<v-click>

- Implement **Iterator** to traverse without exposing internals

</v-click>
<v-click>

- Connect Iterator to the **Single Responsibility Principle**

</v-click>
<v-click>

- Apply **Composite** to treat leaves and groups uniformly

</v-click>
<v-click>

- Build a **State** machine — one class per state

</v-click>
<v-click>

- Distinguish **State** from **Strategy** (same diagram, different intent)

</v-click>

---
layout: default
---

# Iterator — The Problem

Two menus: one uses `Array`, one uses `ArrayList`. Waitress must know both.

```java
// DinerMenu (Array)
for (int i = 0; i < dinerItems.length; i++) { ... }

// PancakeHouseMenu (ArrayList)
for (int i = 0; i < items.size(); i++) { ... }
```

<v-click>

**SRP violation**: Waitress handles both iteration AND display.

**Solution**: each menu returns a `java.util.Iterator<MenuItem>` — same interface, different internals.

```java
while (iterator.hasNext()) {
    MenuItem item = iterator.next();      // typed: no cast
    System.out.println(item.getName());
}
```

</v-click>

---
layout: default
---

# Pause — Discuss

> Which principle is violated here? The Waitress is responsible for both iteration logic AND menu formatting. What principle says these should be separate?

---
layout: default
---

# Iterator — In Java

```java
public interface Menu {
    Iterator<MenuItem> createIterator();          // java.util.Iterator
}

// ArrayList already has one
public Iterator<MenuItem> createIterator() { return menuItems.iterator(); }

// An array does not, so DinerMenu supplies its own
public class DinerMenuIterator implements Iterator<MenuItem> {
    MenuItem[] items;
    int position = 0;

    public boolean hasNext() {
        return position < items.length && items[position] != null;
    }
    public MenuItem next() {
        return items[position++];
    }
}
```

---
layout: image
image: /iterator-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Iterator — Definition

> **The Iterator Pattern** provides a way to access the elements of an aggregate object sequentially without exposing its underlying representation.

- The collection keeps its internals private
- The client gets **one way** to walk through any collection
- Walking through the items is no longer the collection's job: one responsibility each

---
layout: default
---

# Composite — Trees of Menus

What if Dinner has a sub-menu (Dessert)?

Leaf (`MenuItem`) and Composite (`Menu`) both extend `MenuComponent`:

```java
public abstract class MenuComponent {
    public void print() { throw new UnsupportedOperationException(); }
    public void add(MenuComponent c) { throw new UnsupportedOperationException(); }
    // ...
}
```

<v-click>

```java
public void print() {                       // in Menu (the composite)
    System.out.println(getName());
    for (MenuComponent child : menuComponents) {
        child.print();                      // a leaf prints; a Menu loops again
    }
}
```
Client (`Waitress`) works with `MenuComponent` — doesn't know leaf from composite.

</v-click>

---
layout: default
---

# Pause — Discuss

> Why can't you just add a sub-menu as another `MenuItem`? What would change in the Waitress?

---
layout: image
image: /composite-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Composite — Definition

> **The Composite Pattern** composes objects into tree structures to represent part-whole hierarchies. Composite lets clients treat individual objects and compositions of objects uniformly.

| Role | Menu example |
|---|---|
| Component | `MenuComponent` |
| Leaf | `MenuItem` |
| Composite | `Menu` — holds `MenuComponent` children |
| Client | `Waitress` |

The trade-off: a leaf inherits `add()` and `getChild()`, which make no sense for it. We accept that to gain **uniform treatment**.

---
layout: image
image: /state-machine-gumball.png
backgroundSize: contain
---

---
layout: default
---

# State — The Problem

Gumball machine: 4 states × 4 actions = 16+ `if/else` branches in ONE class.

```java
if (state == HAS_QUARTER) {
    if (action == TURN) { state = SOLD; dispense(); }
} else if (state == NO_QUARTER) { ... }
```

<v-click>

**Adding a new state** → reopen the class, touch all branches. Violates OCP.

</v-click>

---
layout: default
---

# Pause — Discuss

> There are 4 states and 4 actions. How many `if/else` branches are in the original design? If you add one more state, how many files change?

---
layout: default
---

# State — One Class Per State

```java
public interface State {
    void insertQuarter(); void ejectQuarter();
    void turnCrank();     void dispense();
}
```

<v-click>

```java
public class NoQuarterState implements State {
    public void insertQuarter() {
        System.out.println("You inserted a quarter");
        gumballMachine.setState(gumballMachine.getHasQuarterState()); // transition!
    }
    public void ejectQuarter() { System.out.println("You haven't inserted a quarter"); }
    public void turnCrank()    { System.out.println("You turned, but there's no quarter"); }
    public void dispense()     { System.out.println("You need to pay first"); }
}
```

</v-click>

---
layout: image
image: /state-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# State — Definition

> **The State Pattern** allows an object to alter its behavior when its internal state changes. The object will appear to change its class.

```java
public class GumballMachine {
    State state;                                    // the current state object

    public void insertQuarter() { state.insertQuarter(); }
    public void ejectQuarter()  { state.ejectQuarter();  }
    public void turnCrank()     { state.turnCrank(); state.dispense(); }

    void setState(State state)  { this.state = state; }
}
```

No `if/else` in the machine. It just passes each action to whatever state it is in.

---
layout: default
---

# State vs. Strategy

| | State | Strategy |
|---|---|---|
| Class diagram | Identical | Identical |
| Who picks the "state/strategy"? | Context transitions automatically | Client usually picks |
| Intent | Behaviour changes with **internal conditions** | Swap **algorithms** flexibly |

---
layout: default
class: text-sm
---

# Recap

- **Iterator** provides a way to access the elements of a collection sequentially without exposing its underlying representation. Separates the traversal from the collection.
- Single Responsibility: by moving iteration into its own class, collection classes no longer manage traversal — one reason to change each.
- **Composite** lets you treat individual objects and compositions of objects uniformly. Trees of objects where leaves and branches share the same interface.
- Composite trade-off: the common interface forces leaves to implement methods that don't apply (e.g., `add()` on a leaf). The benefit — uniform treatment — usually outweighs the cost.
- **State** allows an object to alter its behavior when its internal state changes. It looks like Strategy but the intent differs: Strategy chooses an algorithm; State manages internal transitions.
- Moving state logic into State classes eliminates the conditionals that would otherwise sprawl through the Context.

---
layout: default
---

# Exercise

Open one project at a time in IntelliJ. Press ▶ next to `main` in the file named below.

**Iterator** (`iterator-and-state`): implement `DinerMenuIterator` (`hasNext()`, `next()`). Run `MenuTestDrive.java` — before, LUNCH is empty.

**State** (`iterator-and-state`): read `NoQuarterState`, then implement `HasQuarterState` and `SoldState`. Run `GumballMachineTestDrive.java`. Keep the state diagram open.

**Composite** (`composite`): one TODO in `Menu.print()`. Run its `MenuTestDrive.java` — the dessert menu nested in the diner menu must print.

---
layout: default
---

# Midterm Code Review (~40 min)

Open the `midterm-review` project in IntelliJ. Press ▶ next to `main` in `Main.java`. **Review it, do not fix it.**

In pairs, 25 minutes. Write down:

1. **Two SOLID violations** — file and line, which principle, which symptom
2. **Two pattern opportunities** — where, which pattern, what gets easier
3. **One place you would leave alone**, and why

Then each pair presents its strongest finding.

> Graded on reasoning, not on the number of issues.
