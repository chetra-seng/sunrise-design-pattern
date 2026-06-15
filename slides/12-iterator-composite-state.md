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

**Solution**: each menu returns an `Iterator` — same interface, different internals.

```java
while (iterator.hasNext()) {
    MenuItem item = (MenuItem) iterator.next();
    System.out.println(item.getName());
}
```

</v-click>

---
layout: image
image: ./sessions/session-10-iterator-composite-state/assets/iterator-class-diagram.png
backgroundSize: contain
---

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

`Menu.print()` iterates its children and calls `print()` recursively.
Client (`Waitress`) works with `MenuComponent` — doesn't know leaf from composite.

</v-click>

---
layout: image
image: ./sessions/session-10-iterator-composite-state/assets/composite-class-diagram.png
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
layout: image
image: ./sessions/session-10-iterator-composite-state/assets/state-machine-gumball.png
backgroundSize: contain
---

---
layout: default
---

# State — One Class Per State

```java
public interface State {
    void insertCoin(); void ejectCoin();
    void turnCrank();  void dispense();
}
```

<v-click>

```java
public class NoCoinState implements State {
    public void insertCoin() {
        System.out.println("You inserted a coin");
        machine.setState(machine.getHasCoinState()); // transition!
    }
    public void ejectCoin()  { System.out.println("No coin to eject"); }
    public void turnCrank()  { System.out.println("No coin inserted"); }
    public void dispense()   { System.out.println("You need to pay first"); }
}
```

</v-click>

---
layout: image
image: ./sessions/session-10-iterator-composite-state/assets/state-class-diagram.png
backgroundSize: contain
---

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
---

# Exercise

`session-10-iterator-composite-state/src/`

**Iterator:**
- Implement `DinerMenuIterator` (`hasNext()` and `next()`)
- Run `MenuTestDrive` — both menus print with same `printMenu()` method

**State:**
- Study `NoCoinState` as reference
- Implement `HasCoinState` and `SoldState` TODOs
- Run `GumballMachineTestDrive`

**Midterm note:** This session includes the in-class midterm code review — review a small codebase, identify pattern opportunities and SOLID violations.
