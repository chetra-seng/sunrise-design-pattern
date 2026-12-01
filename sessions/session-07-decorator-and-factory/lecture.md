# Session 7 — Decorator & the Factory Family

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Sessions 1–6 are prerequisites. The ideas here build on encapsulation, composition, programming to interfaces, the OCP from session 3 and the DIP from session 5.
- The **Open-Closed Principle** from session 3 becomes concrete here, and connects back to the `processOrder` exercise from session 1.

**By the end you'll be able to:**
- Name and apply the Open-Closed Principle.
- Recognize the Decorator Pattern and explain the wrapping mechanism.
- Build a working Decorator hierarchy and compose objects at runtime.
- Explain why Decorator extends through composition, not subclassing.
- Tell Simple Factory, Factory Method and Abstract Factory apart, and pick the right one.
- Say when a factory is *not* worth it.

---

## Starbuzz and the class explosion

Starbuzz Coffee is expanding fast. They have a menu of base beverages — Espresso, HouseBlend, DarkRoast, Decaf — and a growing list of condiments: milk, soy, mocha, whip. A customer can combine any condiment (or several) with any base beverage, and the cashier needs the correct cost.

The inheritance approach looks fine at first: one subclass per drink, each with its own `cost()`. Then the condiments arrive — `HouseBlendWithSteamedMilkAndMocha`, `DarkRoastWithWhipAndSoy`, `DecafWithSoy`... one subclass for every combination:

![Class explosion: dozens of Beverage subclasses, one per combination of drink and condiments](./assets/class-explosion.png)

By the time you support four base beverages and five condiments, you have combinatorial explosion. Dozens of classes before you add a second shot of anything.

> **Pause.** What's the design symptom here — rigidity, fragility, or immobility? Name it, and say what *specifically* it would cost to add a new condiment called "oat milk."

---

## The Open-Closed Principle

Back in session 1's `processOrder` exercise, the hardcoded tax rate was a smell: a stable business rule (apply tax) fused to a volatile detail (8% for New York). The principle that names why that's wrong is:

> **Classes should be open for extension but closed for modification.**

*Open for extension* means you can add new behavior. *Closed for modification* means you do it without touching the class that already works. These aren't opposites — they're achieved together by the same technique: **depend on abstractions, not concretions**.

The beverage problem violates this. Every new condiment requires either a new pile of subclasses (combinatorial explosion) or modifying the existing beverage classes (brittle). Neither approach is closed for modification.

The fix is to wrap.

---

## The Decorator Pattern, defined

![Decorator Pattern — class diagram](./assets/decorator-class-diagram.png)

The key insight: a decorator **is-a** `Component` (it implements the same interface) and **has-a** `Component` (it wraps one). That means decorators can be stacked: you can wrap a decorator in another decorator, and the result still looks like the original component to any caller.

> **The Decorator Pattern** attaches additional responsibilities to an object dynamically. Decorators provide a flexible alternative to subclassing for extending functionality.

Four roles:

| Role | Responsibility |
|---|---|
| `Component` (interface/abstract) | The type shared by all — the base beverage and every wrapper |
| `ConcreteComponent` | The real thing being decorated (e.g., `Espresso`) |
| `Decorator` (abstract) | Holds a reference to a `Component`; passes through calls |
| `ConcreteDecorator` | Adds behavior before/after delegating to the wrapped component |

The critical rule: a decorator's `cost()` calls the wrapped component's `cost()` and adds its own. Stacking three decorators means three additions, evaluated inside-out.

![Decorators stack around the component they wrap](./assets/decorator-wrapping.png)

---

## How wrapping computes cost

![Decorating a drink order](./assets/drink-order.png)

When you call `cost()` on the outermost decorator, it delegates inward — each decorator adds its own cost and returns the total. The computation unwinds from the center out.

```
DarkRoast                  → 0.99
Mocha wraps DarkRoast      → 0.99 + 0.20 = 1.19
Whip wraps Mocha           → 1.19 + 0.10 = 1.29
```

No existing class was opened. Adding `Whip` to the order was just construction.

---

## Building the Starbuzz menu

### The abstract Beverage component

```java
public abstract class Beverage {
    protected String description = "Unknown Beverage";

    public String getDescription() {
        return description;
    }

    public abstract double cost();
}
```

### The abstract Decorator

```java
public abstract class CondimentDecorator extends Beverage {
    protected Beverage beverage;    // HAS-A component

    public CondimentDecorator(Beverage beverage) {
        this.beverage = beverage;
    }

    // force all condiment decorators to re-implement getDescription
    public abstract String getDescription();
}
```

`CondimentDecorator extends Beverage` makes it IS-A `Beverage` (so it can be used anywhere a Beverage is expected). But the composition reference `Beverage beverage` is how it HAS-A thing to wrap.

### Concrete beverages

```java
public class Espresso extends Beverage {
    public Espresso() { description = "Espresso"; }
    public double cost() { return 1.99; }
}

public class HouseBlend extends Beverage {
    public HouseBlend() { description = "House Blend Coffee"; }
    public double cost() { return 0.89; }
}
```

### Concrete decorators

```java
public class Mocha extends CondimentDecorator {
    public Mocha(Beverage beverage) { super(beverage); }

    public String getDescription() {
        return beverage.getDescription() + ", Mocha";
    }

    public double cost() {
        return beverage.cost() + 0.20;
    }
}

public class Whip extends CondimentDecorator {
    public Whip(Beverage beverage) { super(beverage); }

    public String getDescription() {
        return beverage.getDescription() + ", Whip";
    }

    public double cost() {
        return beverage.cost() + 0.10;
    }
}
```

### Ordering at the counter

```java
public class StarbuzzCoffee {
    public static void main(String[] args) {
        // A plain espresso
        Beverage b1 = new Espresso();
        System.out.println(b1.getDescription() + " $" + b1.cost());
        // "Espresso $1.99"

        // House blend with two mochas and a whip
        Beverage b2 = new HouseBlend();
        b2 = new Mocha(b2);
        b2 = new Mocha(b2);
        b2 = new Whip(b2);
        System.out.println(b2.getDescription() + " $" + b2.cost());
        // "House Blend Coffee, Mocha, Mocha, Whip $1.39"
    }
}
```

Adding a new condiment (say, oat milk) is one new class. `Espresso`, `HouseBlend`, `Beverage`, and every existing decorator are untouched. That's the Open-Closed Principle in action.

> **Pause.** The `CondimentDecorator` class extends `Beverage`. But we said "favor composition over inheritance." Isn't this inheritance? Explain why using inheritance here is justified and why it's different from the anti-pattern in session 1.

---

## The composition / inheritance distinction

The inheritance in Decorator is **type matching**, not **behavior reuse**. We inherit from `Beverage` so that a decorated drink is still a `Beverage` — so it can be wrapped again, passed to anything expecting a `Beverage`, stacked arbitrarily. We do *not* inherit `Beverage` to pick up its behavior. The actual behavior (`cost()`) comes through the composition chain at runtime.

Session 1's anti-pattern inherited behavior: `Duck.fly()` gave `RubberDuck` code it shouldn't have. Decorator doesn't do that — it only borrows the type.

---

## Exercise — Add a condiment

Open the `src/` skeleton files. `Espresso` and `HouseBlend` are provided. `CondimentDecorator`, `Mocha`, and `Whip` are stubbed with `// TODO:` comments.

### Step 1 — complete the skeleton (~15 min)

Fill in `CondimentDecorator`, `Mocha`, and `Whip`, then run it from inside `src/` with `javac -d out *.java && java -cp out StarbuzzCoffee`. It should print (0.89 + 0.20 + 0.20 + 0.10 = 1.39):

```
Espresso $1.99
House Blend Coffee, Mocha, Mocha, Whip $1.39
```

### Step 2 — add Soy (~10 min)

Create `Soy.java` that adds "Soy" to the description and $0.15 to the cost. Test it by adding a soy dark roast (you'll need `DarkRoast.java` too — cost: $0.99) to `StarbuzzCoffee.main`.

The only existing file you touch is `StarbuzzCoffee.java`, to place the order. No beverage and no decorator changes: new behavior, zero modifications to working classes. The new line should print:

```
Dark Roast Coffee, Soy $1.14
```

---

---

## Part 2 — The Factory Patterns

### The problem with `new`

Every time you write `new CheesePizza()` or `new NYStyleCheesePizza()`, you create a **concrete dependency**. The class that calls `new` now knows about a specific implementation. If the menu grows, every caller must be reopened and edited.

```java
Pizza orderPizza(String type) {
    Pizza pizza;
    if (type.equals("cheese"))         pizza = new CheesePizza();
    else if (type.equals("pepperoni")) pizza = new PepperoniPizza();
    // ...menu grows → reopen this method every time

    pizza.prepare();
    pizza.bake();
    pizza.cut();
    pizza.box();
    return pizza;
}
```

**What varies:** which pizza is created (changes with the menu).
**What stays the same:** the ordering process (prepare/bake/cut/box).

The pattern: *encapsulate what varies*. Pull creation out, leave the process alone.

---

### Simple Factory

The simplest move is a dedicated factory class with a creation method. All callers — `PizzaStore`, `PizzaShopMenu`, `HomeDelivery` — share it, so there is exactly one place to update when the menu changes.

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

> **Note:** Simple Factory is not a formal Gang of Four pattern — it is a common idiom. It does not solve the deeper problem of regional variation, but it is a good first step.

![Simple Factory class diagram](./assets/simple-factory-class-diagram.png)

---

### Factory Method Pattern

Starbuzz has one menu. A pizza franchise is different: New York and Chicago each want their own regional style, but the *ordering process* — prepare, bake, cut, box — must be the same everywhere. Simple Factory can't handle this because you'd need a different factory for each region and the store would have to choose which one to use.

The Factory Method solution: move creation into a method that subclasses override.

```java
public abstract class PizzaStore {
    // process locked in the superclass — cannot be changed by subclasses
    public Pizza orderPizza(String type) {
        Pizza pizza = createPizza(type);   // calls the factory method
        pizza.prepare();
        pizza.bake();
        pizza.cut();
        pizza.box();
        return pizza;
    }

    // subclass decides what to make
    abstract Pizza createPizza(String type);
}
```

```java
public class NYPizzaStore extends PizzaStore {
    Pizza createPizza(String item) {
        if (item.equals("cheese")) return new NYStyleCheesePizza();
        // ...
    }
}
```

The superclass (`PizzaStore`) is the **Creator**. `NYPizzaStore` is a **ConcreteCreator**. `Pizza` is the **Product**; `NYStyleCheesePizza` is a **ConcreteProduct**.

![Factory Method: Creator and ConcreteCreator classes](./assets/factory-method-creator-classes.png)

> **The Factory Method Pattern** defines an interface for creating an object, but lets subclasses decide which class to instantiate. Factory Method lets a class defer instantiation to subclasses.

![Factory Method pattern defined](./assets/factory-method-pattern-defined.png)

| Role | Pizza example |
|---|---|
| Creator (abstract) | `PizzaStore` |
| ConcreteCreator | `NYPizzaStore`, `ChicagoPizzaStore` |
| Product (abstract) | `Pizza` |
| ConcreteProduct | `NYStyleCheesePizza`, etc. |

> **Pause.** `PizzaStore.orderPizza()` calls `createPizza()` but never knows which concrete pizza it gets. Where is that decision made? Why does that matter for testing?

---

### Factory Method and the Dependency Inversion Principle

Before Factory Method, `PizzaStore` directly instantiates concrete pizza classes. A high-level component (`PizzaStore`) depends on low-level concretions (`NYStyleCheesePizza`, `ChicagoStyleCheesePizza`, etc.).

After applying Factory Method, both `PizzaStore` and the concrete pizza classes depend on the abstract `Pizza`. The dependency arrow has been inverted — high-level no longer reaches down into low-level.

![Pizza store dependency diagram — before and after Factory Method](./assets/dependent-pizza-store-diagram.png)

![How Factory Method achieves DIP: depend on abstractions](./assets/dip-after-factory-method.png)

The **Dependency Inversion Principle** says: *depend on abstractions, not concretions*. Factory Method achieves this for object creation: the store never names a concrete class; it only calls a factory method that returns the abstract product type.

---

### Abstract Factory Pattern

Franchises now want to enforce *ingredient quality*. New York stores must use thin-crust dough and marinara sauce; Chicago stores use thick crust and plum tomato sauce. You could add parameters to `createPizza()`, but that makes the interface messy and still lets a rogue franchise mix NY dough with Chicago sauce.

The solution: a factory *interface* that creates an entire family of related ingredients.

```java
public interface PizzaIngredientFactory {
    Dough  createDough();
    Sauce  createSauce();
    Cheese createCheese();
    Clams  createClam();
}
```

```java
public class NYPizzaIngredientFactory implements PizzaIngredientFactory {
    public Dough  createDough()  { return new ThinCrustDough(); }
    public Sauce  createSauce()  { return new MarinaraSauce(); }
    public Cheese createCheese() { return new ReggianoCheese(); }
    public Clams  createClam()   { return new FreshClams(); }
}
```

`Pizza` now takes an ingredient factory and uses it to build itself. The concrete pizza classes no longer name any ingredient implementation.

> **The Abstract Factory Pattern** provides an interface for creating families of related or dependent objects without specifying their concrete classes.

![Abstract Factory pattern class diagram](./assets/abstract-factory-pattern-defined.png)

| | Factory Method | Abstract Factory |
|---|---|---|
| Creates | **one product** | **a family of products** |
| Mechanism | subclassing | composition |
| Use when | subclasses decide one type | multiple related objects must stay consistent |

### When *not* to use a factory

A factory is an extra class, an extra hop when reading the code, and one more name to learn. It earns that cost only when creation actually **varies** or actually **hurts**. Skip it when:

- **There is one concrete class and no sign of a second.** `new ArrayList<>()` or `new Order()` is fine. An interface with a single implementation and a factory to build it is ceremony, not design.
- **The class is stable.** The DIP from session 5 warns against depending on *volatile* concretions. `String`, `LocalDate` and your own simple value objects are not volatile.
- **The caller is already the composition root.** `main` is where concrete classes are supposed to be named.
- **Construction is trivial.** If "creating" is one `new` with no decisions around it, there is nothing to encapsulate.

Reach for one when the same `if/else` over types appears in a second place, when a test needs to substitute what gets created, or when a family of objects must stay consistent. The book's own advice applies: use these as guidelines, not rules — if you tried to follow "never write `new`" literally, you could not write a single Java program.

> **Pause.** In the Starbuzz exercise you wrote `new Mocha(new HouseBlend())` directly in `main`. Should that have gone through a factory? Give one reason for and one against.

---

## Exercise — Franchise pizza stores

Open the `src/` skeleton files. `Pizza`, `NYStyleCheesePizza`, `ChicagoStyleCheesePizza`, and `PizzaStore` are provided.

**Step 1 (~15 min):** In `NYPizzaStore.java` and `ChicagoPizzaStore.java`, implement `createPizza()` to return the correct regional pizza for type `"cheese"`. Run `PizzaTestDrive` (`javac -d out *.java && java -cp out PizzaTestDrive`). Expected output:

```
Preparing NY Style Sauce and Cheese Pizza
Tossing dough...
Adding sauce...
Adding toppings: 
   Grated Reggiano Cheese
Bake for 25 minutes at 350
Cutting the pizza into diagonal slices
Place pizza in official PizzaStore box
Ethan ordered a NY Style Sauce and Cheese Pizza

Preparing Chicago Style Deep Dish Cheese Pizza
Tossing dough...
Adding sauce...
Adding toppings: 
   Shredded Mozzarella Cheese
Bake for 25 minutes at 350
Cutting the pizza into square slices
Place pizza in official PizzaStore box
Joel ordered a Chicago Style Deep Dish Cheese Pizza
```

**Step 2 — challenge (~10 min):** Add `NYStyleVeggiePizza` and make `NYPizzaStore` return it for type `"veggie"`. Count the existing classes you change. It should be **one** — `NYPizzaStore`, the class whose whole job is that decision. `PizzaStore`, `Pizza` and the Chicago classes stay untouched.

A finished version of both exercises is in `solution/`.

---

## Recap

- **Decorator Pattern** wraps an object in another object with the same interface, adding behavior without subclassing.
- "Favor composition over inheritance" — Decorator is composition in action. The inheritance is for type matching only, not behavior reuse.
- **Open/Closed Principle:** the component is closed for modification, but open to extension by wrapping it in a decorator.
- **Simple Factory:** not technically a pattern — a class with a static (or instance) method that consolidates object creation. One place to change when options grow.
- **Factory Method Pattern:** defines an interface for creating objects but lets subclasses decide which class to instantiate.
- **Abstract Factory Pattern:** creates families of related objects without specifying concrete classes.
- **Dependency Inversion Principle:** Factory Method inverts the dependency so high-level code depends on the abstract `Pizza`, not on concrete pizza types.

## Glossary

| Term | Meaning |
|---|---|
| Decorator Pattern | Wraps a component in another component with the same interface, adding behavior. |
| Component | The base interface that decorators and concrete components both implement. |
| Concrete Component | The real object being decorated. |
| Concrete Decorator | Adds behavior before or after delegating to the wrapped component. |
| Open-Closed Principle (OCP) | Classes are open for extension, closed for modification. |
| Simple Factory | A helper class with a creation method; not a formal pattern but common. |
| Factory Method | Defines an interface for creation; lets subclasses decide which class to instantiate. |
| Abstract Factory | Creates families of related objects without specifying concrete classes. |
| Creator | In Factory Method: the class that declares the factory method. |
| Product | The object the factory creates. |
| Dependency Inversion | Depend on abstractions, not concretions. Factory Method enables this for object creation. |

## Take it home

**Decorator:** Find a class in a codebase you know that keeps growing new methods when new behavior is needed — logging, authentication, caching, or validation appended to service classes. Write three sentences: what `Component` would be, what one `ConcreteDecorator` would look like, and what you'd stop modifying if you applied the pattern.

**Factory:** Pick any place in a codebase where a `switch` or `if/else` block creates different objects based on a type string. Sketch (in plain text or code) how you would replace it with a Simple Factory. Then ask: if different teams needed different variations of those objects, would Factory Method or Abstract Factory serve better? Explain why in two sentences.
