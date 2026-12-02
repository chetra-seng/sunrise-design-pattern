---
layout: section
---

# 7. Decorator & the Factory Family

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

<img :src="'/class-explosion.png'" style="max-height: 270px; margin: 0 auto; display: block;" />

One subclass for every combination of drink and condiments.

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

```java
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

Open this exercise project in IntelliJ. `Espresso` and `HouseBlend` are complete.  
`CondimentDecorator`, `Mocha`, and `Whip` have `// TODO:` comments.

Fill them in, then press ▶ next to `main` in `StarbuzzCoffee.java`. Expected output:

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

**Rule**: no beverage and no decorator changes. Only `StarbuzzCoffee.main` gains the new order.

```
Dark Roast Coffee, Soy $1.14
```

---
layout: default
class: text-sm
---

# Recap

- **Open-Closed Principle**: open for extension, closed for modification. Depend on abstractions so new behavior arrives as new classes.

- **Decorator Pattern**: wrap an object in another of the same type to add behavior without subclassing. Stack arbitrarily; the result is always the same type.

- The inheritance in Decorator is for **type matching only** — behavior is added through composition, not inheritance.

- Adding a new condiment costs one new class. Every existing class stays untouched.

---
layout: section
---

# Part 2 — The Factory Family

---
layout: default
---

# Learning Objectives

After this session you should be able to:

<v-click>

- Explain why `new` is a source of coupling

</v-click>
<v-click>

- Build a **Simple Factory** to consolidate object creation

</v-click>
<v-click>

- Apply the **Factory Method Pattern** (subclasses decide what to create)

</v-click>
<v-click>

- Apply the **Abstract Factory Pattern** (families of related objects)

</v-click>
<v-click>

- Connect both patterns to the **Dependency Inversion Principle**

</v-click>

---
layout: default
---

# The Problem: `new` = concrete dependency

```java
Pizza orderPizza(String type) {
    Pizza pizza;
    if (type.equals("cheese"))     pizza = new CheesePizza();
    else if (type.equals("pepperoni")) pizza = new PepperoniPizza();
    // ...menu grows → reopen this method every time

    pizza.prepare();
    pizza.bake();
    pizza.cut();
    pizza.box();
    return pizza;
}
```

<v-click>

**What varies:** which pizza is created (changes with the menu)

**What stays the same:** the ordering process (prepare/bake/cut/box)

→ Violates OCP. Scattered `if/else` blocks = maintenance nightmare.

</v-click>

---
layout: default
---

# Step 1 — Simple Factory

Move creation code to a dedicated object:

```java
public class SimplePizzaFactory {
    public Pizza createPizza(String type) {
        if (type.equals("cheese"))     return new CheesePizza();
        else if (type.equals("veggie")) return new VeggiePizza();
        else if (type.equals("clam"))   return new ClamPizza();
        return null;
    }
}
```

<v-click>

One place to change when the menu grows. All clients (`PizzaStore`, `PizzaShopMenu`, `HomeDelivery`) share it.

</v-click>

---
layout: image
image: /simple-factory-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Step 2 — Factory Method

Franchises need regional style, but the *ordering process* must stay uniform.

```java
public abstract class PizzaStore {
    public Pizza orderPizza(String type) {  // process locked in superclass
        Pizza pizza = createPizza(type);
        pizza.prepare(); pizza.bake(); pizza.cut(); pizza.box();
        return pizza;
    }
    abstract Pizza createPizza(String type); // subclass decides what to make
}
```

<v-click>

```java
public class NYPizzaStore extends PizzaStore {
    Pizza createPizza(String item) {
        if (item.equals("cheese")) return new NYStyleCheesePizza();
        // ...
    }
}
```

</v-click>

---
layout: image
image: /factory-method-creator-classes.png
backgroundSize: contain
---

---
layout: image
image: /factory-method-pattern-defined.png
backgroundSize: contain
---

---
layout: default
---

# Factory Method — Pattern Definition

> **The Factory Method Pattern** defines an interface for creating an object, but lets subclasses decide which class to instantiate.

| Role | Pizza example |
|---|---|
| Creator (abstract) | `PizzaStore` |
| ConcreteCreator | `NYPizzaStore`, `ChicagoPizzaStore` |
| Product (abstract) | `Pizza` |
| ConcreteProduct | `NYStyleCheesePizza`, etc. |

---
layout: default
---

# Factory Method + DIP

Before (dependent store — high-level depends on low-level concretes):

<img :src="'/dependent-pizza-store-diagram.png'" style="height: 180px; object-fit: contain;" />

After Factory Method (both depend on `Pizza` abstraction):

<img :src="'/dip-after-factory-method.png'" style="height: 180px; object-fit: contain;" />

---
layout: default
---

# Step 3 — Abstract Factory

Enforce **ingredient quality** across franchises by creating a *family* of ingredients:

```java
public interface PizzaIngredientFactory {
    Dough    createDough();
    Sauce    createSauce();
    Cheese   createCheese();
    Clams    createClam();
    // ...
}
```

<v-click>

```java
public class NYPizzaIngredientFactory implements PizzaIngredientFactory {
    public Dough  createDough()  { return new ThinCrustDough(); }
    public Sauce  createSauce()  { return new MarinaraSauce(); }
    public Cheese createCheese() { return new ReggianoCheese(); }
    public Clams  createClam()   { return new FreshClams(); }
}
```

</v-click>

---
layout: image
image: /abstract-factory-pattern-defined.png
backgroundSize: contain
---

---
layout: default
---

# Abstract Factory — Pattern Definition

> **The Abstract Factory Pattern** provides an interface for creating families of related or dependent objects without specifying their concrete classes.

| | Factory Method | Abstract Factory |
|---|---|---|
| Creates | **one product** | **a family of products** |
| Mechanism | subclassing | composition |
| Use when | subclasses decide one type | multiple related objects must stay consistent |

---
layout: default
---

# When NOT to Use a Factory

A factory is one more class and one more hop when reading. Skip it when:

- There is **one concrete class** and no sign of a second
- The class is **stable** — `String`, `LocalDate`, your own value objects
- The caller is already the **composition root** (`main`)
- Creation is **one `new`** with no decision around it

Reach for one when:

- the same `if/else` over types shows up in a second place
- a test needs to substitute what gets created
- a family of objects must stay consistent

---
layout: default
---

# Exercise

Open this exercise project in IntelliJ. The `Pizza`, `NYStyleCheesePizza`, `ChicagoStyleCheesePizza`, and `PizzaStore` are provided.

**TODO** in `NYPizzaStore.java` and `ChicagoPizzaStore.java`:
- Implement `createPizza()` to return the correct regional pizza for type `"cheese"`

Press ▶ next to `main` in `PizzaTestDrive.java`. Last line for each store:

```
Ethan ordered a NY Style Sauce and Cheese Pizza
Joel ordered a Chicago Style Deep Dish Cheese Pizza
```

**Challenge:** Add `NYStyleVeggiePizza` and make `NYPizzaStore` return it for type `"veggie"`. Count the existing classes you change — it should be **one**: `NYPizzaStore`. `PizzaStore` and `Pizza` stay untouched.
