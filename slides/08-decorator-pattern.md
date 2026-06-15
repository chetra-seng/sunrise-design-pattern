---
layout: section
---

# Session 8 — The Decorator Pattern

---
layout: default
---

# Learning Objectives

After this session you should be able to:

<v-click>

- Name and apply the **Open-Closed Principle**

</v-click>
<v-click>

- Explain the Decorator Pattern's wrapping mechanism

</v-click>
<v-click>

- Build a Decorator hierarchy and compose objects at runtime

</v-click>
<v-click>

- Distinguish type-matching inheritance from behavior-reuse inheritance

</v-click>

---
layout: default
---

# Starbuzz and the Class Explosion

Four base beverages × five condiments × multiple quantities:

```
Beverage
├── Espresso
├── EspressoWithMocha
├── EspressoWithMochaAndWhip
├── HouseBlendWithMilk
├── HouseBlendWithMilkAndSoy
└── ... (dozens more)
```

<v-click>

Add a new condiment "oat milk" → how many new classes?

</v-click>

<v-click>

**Every combination.** That's combinatorial explosion. The hierarchy becomes unmaintainable before you add a second shot of anything.

</v-click>

---
layout: statement
---

# "Classes should be open for extension but closed for modification."

The Open-Closed Principle

---
layout: default
---

# The Open-Closed Principle

Remember session 1's `processOrder`?

```javascript
// APPLY TAX (currently hardcoded for New York)
total = total * 1.08;
```

The stable rule: *apply tax*. The volatile detail: *8%, New York*.

<v-click>

When tax rules change → you open `processOrder` and edit it.  
That's a violation. OCP says: extend the behavior, don't modify the class.

</v-click>

<v-click>

**How?** By depending on abstractions — so new behavior arrives as new classes, not edits.

</v-click>

---
layout: default
---

# The Decorator Pattern, Defined

> **The Decorator Pattern** attaches additional responsibilities to an object dynamically. Decorators provide a flexible alternative to subclassing for extending functionality.

<img :src="'/decorator-class-diagram.png'" style="max-height: 360px; margin: 0 auto; display: block;" />

---
layout: default
---

# Four Roles

| Role | Responsibility |
|---|---|
| `Component` | Shared type — base object and every wrapper |
| `ConcreteComponent` | The real thing being decorated (`Espresso`) |
| `Decorator` (abstract) | Holds a `Component` reference; passes through calls |
| `ConcreteDecorator` | Adds behavior before/after delegating |

<v-click>

Key insight: a decorator **IS-A** `Component` (type match) and **HAS-A** `Component` (wraps one).  
So decorators can be **stacked** — each layer is still a `Component`.

</v-click>

---
layout: default
---

# How Wrapping Computes Cost

<img :src="'/drink-order.png'" style="max-height: 300px; margin: 0 auto; display: block;" />

```
DarkRoast              → $0.99
Mocha wraps DarkRoast  → $0.99 + $0.20 = $1.19
Whip  wraps Mocha      → $1.19 + $0.10 = $1.29
```

Computation unwinds from the center out. No existing class was opened.

---
layout: two-cols
---

# Abstract Beverage

```java
public abstract class Beverage {
    protected String description =
        "Unknown Beverage";

    public String getDescription() {
        return description;
    }

    public abstract double cost();
}
```

::right::

# Abstract Decorator

```java
public abstract class CondimentDecorator
        extends Beverage {

    protected Beverage beverage; // HAS-A

    public CondimentDecorator(Beverage b) {
        this.beverage = b;
    }

    public abstract String getDescription();
}
```

---
layout: default
---

# Concrete Decorator: Mocha

```java
public class Mocha extends CondimentDecorator {

    public Mocha(Beverage beverage) {
        super(beverage);
    }

    public String getDescription() {
        return beverage.getDescription() + ", Mocha";
    }

    public double cost() {
        return beverage.cost() + 0.20;
    }
}
```

`beverage.cost()` delegates down the chain.  
`+ 0.20` adds Mocha's contribution.

---
layout: default
---

# Ordering at the Counter

```java
Beverage b = new HouseBlend();
b = new Mocha(b);
b = new Mocha(b);   // double mocha
b = new Whip(b);

System.out.println(b.getDescription() + " $" + b.cost());
// "House Blend Coffee, Mocha, Mocha, Whip $1.39"
```

<v-click>

Adding oat milk:
1. Create `Soy.java` — one new class
2. No edits to `Beverage`, `HouseBlend`, `Mocha`, `Whip`

That's OCP.

</v-click>

---
layout: default
---

# Inheritance for Type-Matching, Not Behavior

> "Favor composition over inheritance" — but Decorator uses inheritance!

<v-click>

The inheritance in `CondimentDecorator extends Beverage` is **type matching only**.

- We inherit the type so a decorated drink is still a `Beverage` — stackable, passable anywhere a `Beverage` is expected.
- We do **not** inherit behavior. The actual `cost()` comes through the composition chain at runtime.

</v-click>

<v-click>

Session 1's anti-pattern: `RubberDuck` **inherited behavior** (`fly()`) it should never have.  
Decorator: only borrows the type. Behavior is always delegated.

</v-click>

---
layout: section
---

# Exercise
## Add a Condiment

---
layout: default
---

# Step 1 — Complete the Skeleton (~15 min)

Open the `src/` files. `Espresso` and `HouseBlend` are complete.  
`CondimentDecorator`, `Mocha`, and `Whip` have `// TODO:` comments.

Fill them in so `StarbuzzCoffee.main` prints:

```
Espresso $1.99
House Blend Coffee, Mocha, Mocha, Whip $1.39
```

**Do not** modify `Beverage`, `Espresso`, or `HouseBlend`.

---
layout: default
---

# Step 2 — Add Soy (~10 min)

Create `Soy.java`:
- Adds ", Soy" to the description
- Adds $0.15 to the cost

Also create `DarkRoast.java` (cost: $0.99), then add a soy dark roast order to `StarbuzzCoffee.main`.

**Rule**: zero changes to any existing file. New behavior = new classes only.

---
layout: default
class: text-sm
---

# Recap

- **Open-Closed Principle**: open for extension, closed for modification. Depend on abstractions so new behavior arrives as new classes.

- **Decorator Pattern**: wrap an object in another of the same type to add behavior without subclassing. Stack arbitrarily; the result is always the same type.

- The inheritance in Decorator is for **type matching only** — behavior is added through composition, not inheritance.

- Adding a new condiment costs one new class. Every existing class stays untouched.
