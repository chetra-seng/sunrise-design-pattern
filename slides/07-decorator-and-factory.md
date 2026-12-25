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

- Explain the **Decorator Pattern** with a cup of coffee

</v-click>
<v-click>

- **Add** something new to an object without editing its class

</v-click>
<v-click>

- Explain why `new` in the wrong place makes code hard to change

</v-click>
<v-click>

- Tell **Simple Factory**, **Factory Method** and **Abstract Factory** apart

</v-click>

---
layout: section
---

# Part 1 — The Decorator Pattern

---
layout: default
---

# The Story — A Coffee Shop

**Starbuzz Coffee** hires us to price their orders. They already have these classes:

<img :src="'/starbuzz-first-design.png'" style="max-height: 330px; margin: 0 auto; display: block;" />

One parent, one class per coffee. **A good design.** Nothing is wrong yet.

---
layout: two-cols
---

# Then Come the Condiments

Customers want extras on their coffee: milk, soy, mocha, whip.

Each extra (a **condiment**) costs a little more.

**Our job:** any coffee, with any condiments, must show the right description and the right price.

::right::

<img :src="'/starbuzz-menu.png'" style="max-height: 400px; margin: 0 auto; display: block;" />

---
layout: default
---

# What Must Happen on Each Order

| The customer says | We add up | The receipt shows |
|---|---|---|
| "An espresso." | 1.99 | `Espresso $1.99` |
| "A house blend with mocha and whip." | 0.89 + 0.20 + 0.10 | `House Blend Coffee, Mocha, Whip $1.19` |
| "A dark roast with milk, mocha and whip." | 0.99 + 0.10 + 0.20 + 0.10 | `Dark Roast Coffee, Milk, Mocha, Whip $1.39` |

<v-click>

**One** coffee, and **any mix** of extras on top.

Where do we put the price of milk?

</v-click>

---
layout: two-cols
---

# First Attempt — One Class for Every Mix

`HouseBlendWithMocha`, `DarkRoastWithMilkAndWhip`...

<v-click>

4 coffees. Each of the 4 condiments is on or off.

4 × 2 × 2 × 2 × 2 = **64 classes**

</v-click>

<v-click>

Add oat milk? **128.**

The book calls this a **class explosion**.

</v-click>

::right::

<img :src="'/class-explosion.png'" style="max-height: 440px; margin: 0 auto; display: block;" />

---
layout: default
---

# Second Attempt — On/Off Switches

"Why all these classes? Put a `true`/`false` switch for each condiment in the parent."

<img :src="'/beverage-with-flags.png'" style="max-height: 360px; margin: 0 auto; display: block;" />

---
layout: default
---

# The Switches in Code

```java
public abstract class Beverage {
    private boolean milk, soy, mocha, whip;              // the switches
    public void setMocha(boolean mocha) { this.mocha = mocha; }   // and three more

    public double cost() {                               // the price of the condiments
        double condiments = 0;
        if (milk)  condiments += 0.10;
        if (soy)   condiments += 0.15;
        if (mocha) condiments += 0.20;
        if (whip)  condiments += 0.10;
        return condiments;
    }
}
public class HouseBlend extends Beverage {
    public double cost() { return 0.89 + super.cost(); }  // my price + the condiments
}
```

<v-click>

**It works!** From 64 classes down to five. The customer is happy. We go home.

</v-click>

---
layout: default
---

# Would You Ship It?

<img :src="'/starbuzz-five-classes.png'" style="max-height: 400px; margin: 0 auto; display: block;" />

---
layout: default
---

# Monday — "Please Add Oat Milk"

We open `Beverage` and change it in **four** places:

<v-click>

1. a new switch
2. a new `setOatMilk(...)` method
3. a new line in `getDescription()`
4. a new line in `cost()`

</v-click>

<v-click>

Every coffee depends on `Beverage`.  
One mistake here, and **every price in the shop** can be wrong.

</v-click>

---
layout: default
---

# Then the Phone Rings Again

**Wednesday:** "Mocha costs more now."

<v-click>

→ Open `Beverage` again. Why does a class about **drinks** change when **chocolate** gets more expensive?

</v-click>

**Friday:** "A customer wants a **double** mocha."

<v-click>

```java
order.setMocha(true);
order.setMocha(true);   // still just "on"
```

→ We can't do it. A switch is on or off. **It can't count.**

</v-click>

---
layout: default
---

# What Went Wrong?

<img :src="'/starbuzz-switch-problems.png'" style="max-height: 300px; margin: 0 auto; display: block;" />

`Beverage` knows every condiment's **name**, its **price**, and **how many** you can have.

So every change to a condiment is a change to `Beverage`. That breaks **Open-Closed**.

---
layout: default
---

# Pause — Discuss

> Starbuzz wants to sell iced tea. `IcedTea` extends `Beverage`. Which methods does it get that make no sense for tea? Where have you seen this mistake before?

---
layout: statement
---

# How can we add things to a drink without the drink knowing that condiments exist?

---
layout: default
---

# You Already Know the Answer — Gift Wrapping

1. You buy a book.
2. You put **paper** around it. It's still a present.
3. You put a **ribbon** around that. It's still a present.
4. Want a second ribbon? Put another one around it.

<v-click>

The book didn't change. The ribbon doesn't know what's inside, only that it's *a present*.

</v-click>

<v-click>

"How much did it cost?" The ribbon says:  
**"Let me ask the thing inside me, then add my own price."**

</v-click>

---
layout: two-cols
---

# Wrapping a Coffee

**1.** Start with the coffee

`Beverage order = new DarkRoast();`

<img :src="'/wrapping-1-dark-roast.png'" style="height: 190px;" />

::right::

# &nbsp;

**2.** Wrap it in mocha

`order = new Mocha(order);`

<img :src="'/wrapping-2-mocha.png'" style="height: 250px;" />

---
layout: default
---

# Wrap It Again

**3.** Wrap that in whip: `order = new Whip(order);`

<img :src="'/decorator-wrapping.png'" style="height: 330px; margin: 0 auto; display: block;" />

---
layout: default
---

# How Much Is It?

**4.** Ask only the outside one: `order.cost()`. Follow the numbers 1 to 6.

<img :src="'/drink-order.png'" style="max-height: 390px; margin: 0 auto; display: block;" />

---
layout: default
---

# Same Story, Different Names

| Present | The pattern | Coffee shop |
|---|---|---|
| Any present, wrapped or not | Component | `Beverage` |
| The book | Concrete component | `DarkRoast`, `HouseBlend` |
| "Something you wrap around it" | Decorator | `CondimentDecorator` |
| Paper, ribbon | Concrete decorator | `Mocha`, `Whip` |
| Ask inside, then add my price | call the wrapped object | `beverage.cost() + 0.20` |

---
layout: default
---

# Back to the Three Phone Calls

<v-click>

**Monday, oat milk** → one new class, `OatMilk`. `Beverage` doesn't change.

</v-click>
<v-click>

**Wednesday, the price of mocha** → open `Mocha`, and nothing else.

</v-click>
<v-click>

**Friday, double mocha** → wrap it twice. No new code at all.

</v-click>

---
layout: default
---

# Pause — Discuss

> `Whip` can go around a plain `DarkRoast`, or around one that already has mocha on it. It can't tell the difference. What must `DarkRoast` and `Mocha` have in common?

---
layout: default
---

# A Wrapper Is a Drink, and Has a Drink

<img :src="'/starbuzz-classes.png'" style="max-height: 370px; margin: 0 auto; display: block;" />

Arrow **up** from `CondimentDecorator`: it **is a** `Beverage`. **Curved** arrow: it **has a** `Beverage`.

---
layout: two-cols
---

# The Drink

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

No switches. No condiments. No prices.

::right::

# The Wrapper

```java
public abstract class CondimentDecorator
        extends Beverage {      // is a

    protected Beverage beverage; // has a

    public CondimentDecorator(
            Beverage beverage) {
        this.beverage = beverage;
    }

    public abstract String getDescription();
}
```

---
layout: default
---

# A Condiment: Mocha

```java
public class Mocha extends CondimentDecorator {

    public Mocha(Beverage beverage) {
        super(beverage);
    }

    public String getDescription() {
        return beverage.getDescription() + ", Mocha";   // ask inside, then add my name
    }

    public double cost() {
        return beverage.cost() + 0.20;                  // ask inside, then add my price
    }
}
```

The coffee stays simple. It knows only its own price: `return 0.99;`

---
layout: default
---

# Follow One Order

```java
Beverage order = new Whip(new Mocha(new DarkRoast()));
```

1. `Whip.cost()` asks the thing inside it: `Mocha`
2. `Mocha.cost()` asks the thing inside it: `DarkRoast`
3. `DarkRoast.cost()` returns **0.99**
4. `Mocha` adds 0.20 and returns **1.19**
5. `Whip` adds 0.10 and returns **1.29**

<v-click>

The outside one is **asked** first. The inside one **answers** first.

</v-click>

---
layout: default
---

# And the Double Mocha?

`new Whip(new Mocha(new Mocha(new Soy(new HouseBlend()))))`

<img :src="'/double-mocha-order.png'" style="max-height: 390px; margin: 0 auto; display: block;" />

---
layout: default
---

# The Same Shape, for Any Program

<img :src="'/decorator-class-diagram.png'" style="max-height: 430px; margin: 0 auto; display: block;" />

---
layout: default
---

# The Decorator Pattern, Defined

> **The Decorator Pattern** attaches additional responsibilities to an object dynamically. Decorators provide a flexible alternative to subclassing for extending functionality.

<v-click>

| Role | Its job | In the coffee shop |
|---|---|---|
| Component | The type everything shares | `Beverage` |
| Concrete component | The real thing we wrap | `DarkRoast` |
| Decorator | Is a component, has a component | `CondimentDecorator` |
| Concrete decorator | Asks inside, then adds something | `Mocha` |

</v-click>

---
layout: default
---

# But Wait, Isn't That Inheritance?

> Session 1: "favor composition over inheritance". But `CondimentDecorator extends Beverage`! Is this the same mistake as `RubberDuck` inheriting `fly()`?

<v-click>

| | What we inherit | Example |
|---|---|---|
| Session 1 | **Behavior** (code) | `RubberDuck` got `fly()`, and didn't want it |
| Decorator | The **type** | `Mocha` can go anywhere a `Beverage` can go |

</v-click>

<v-click>

The price comes from the object **inside** the wrapper. That's composition.

**Inherit the type. Compose the behavior.**

</v-click>

---
layout: section
---

# Exercise
## Refactor the Coffee Shop

---
layout: default
---

# The Coffee Shop

Open the **`decorator`** folder in IntelliJ and follow its `README.md`. The switches already work. **Change the design, not the output.**

**Step 1 (~4 min)** — press ▶ next to `main` in `StarbuzzCoffee.java`. Then try to order a double mocha.

```
Espresso $1.99
House Blend Coffee, Mocha, Whip $1.19
Dark Roast Coffee, Milk, Mocha, Whip $1.39
```

**Step 2 (~20 min)** — README Steps 1 to 4: refactor to Decorator. The test stays green.

**Step 3 (~8 min)** — README Step 5: add `Soy`. **You may not open `Beverage.java`.**

How many lines of `Beverage` did you change to add soy? It should be **zero**.

---
layout: default
class: text-sm
---

# Recap

- **Decorator Pattern**: put a wrapper around an object to add something to it. Ask the inside, then add your own part.

- A decorator **is a** component (so you can wrap it again) and **has a** component (so it can ask the inside).

- **Inherit the type, compose the behavior.**

- A new condiment is one new class and zero changed lines in `Beverage`. That's **Open-Closed**.

---
layout: section
---

# Part 2 — The Factory Family

---
layout: default
---

# One Story in Three Chapters

A **factory** is a place in the code that makes objects.

| Chapter | The problem | The answer |
|---|---|---|
| 1 | The menu keeps changing | Simple Factory |
| 2 | Every city wants its own pizza, but the same steps | Factory Method |
| 3 | The ingredients must match | Abstract Factory |

Each one solves the problem that the one before it left behind.

---
layout: section
---

# Chapter 1
## The Menu Keeps Changing

---
layout: default
---

# The Story — We Open a Pizza Store

```java
public Pizza orderPizza(String type) {
    Pizza pizza = null;

    if (type.equals("cheese"))         pizza = new CheesePizza();
    else if (type.equals("greek"))     pizza = new GreekPizza();
    else if (type.equals("pepperoni")) pizza = new PepperoniPizza();

    pizza.prepare();
    pizza.bake();
    pizza.cut();
    pizza.box();
    return pizza;
}
```

The customer chooses the type. Then every pizza goes through the same four steps.

<v-click>

**It works!** Pizzas go out of the door.

</v-click>

---
layout: default
---

# Then the Phone Rings

**Monday:** "Everybody sells clam and veggie pizza now. Add them."

<v-click>

→ Open `orderPizza()` and add two more `else if` parts.

</v-click>

**Wednesday:** "Nobody buys the Greek pizza. Take it off the menu."

<v-click>

→ Open it again. One wrong `}` and **nobody** can order **any** pizza.

</v-click>

**Friday:** "We're starting home delivery."

<v-click>

→ `HomeDelivery` needs pizzas too, so we **copy** the `if`/`else`. Now every new pizza means two edits.

</v-click>

---
layout: default
---

# What Went Wrong? Two Jobs in One Method

| Part of `orderPizza()` | Does it change? |
|---|---|
| Choose **which** pizza to create | All the time |
| Do the **steps**: prepare, bake, cut, box | Almost never |

<v-click>

And the trouble starts at the word `new`:

<img :src="'/new-is-concrete.png'" style="max-height: 170px; margin: 0 auto; display: block;" />

</v-click>

---
layout: default
---

# Pause — Discuss

> Somebody must write `new CheesePizza()` somewhere, or there are no pizzas. If not in `orderPizza()`, then where?

---
layout: default
---

# Ask the Kitchen — a Simple Factory

The waiter doesn't make the pizza. The waiter asks the **kitchen**. Let's build a kitchen:

```java
public class SimplePizzaFactory {
    public Pizza createPizza(String type) {
        if (type.equals("cheese"))         return new CheesePizza();
        else if (type.equals("pepperoni")) return new PepperoniPizza();
        else if (type.equals("clam"))      return new ClamPizza();
        else if (type.equals("veggie"))    return new VeggiePizza();
        return null;
    }
}
```

<v-click>

```java
public Pizza orderPizza(String type) {
    Pizza pizza = factory.createPizza(type);   // no pizza names here at all
    pizza.prepare(); pizza.bake(); pizza.cut(); pizza.box();
    return pizza;
}
```

</v-click>

---
layout: default
---

# Simple Factory — All the Classes

<img :src="'/simple-factory-class-diagram.png'" style="max-height: 380px; margin: 0 auto; display: block;" />

Only the factory knows the concrete pizzas.

---
layout: default
---

# Back to the Three Phone Calls

**The menu changes** → open `SimplePizzaFactory`. The four steps are safe.

**Home delivery** → it asks the same factory. Nothing is copied.

<v-click>

We didn't remove the `new`. We put it **in one place**.

</v-click>

<v-click>

> Simple Factory isn't one of the formal patterns. It's a common habit (an *idiom*), and a good warm-up for the next two.

</v-click>

---
layout: section
---

# Chapter 2
## New York and Chicago

---
layout: default
---

# The Story — Everybody Wants Our Store

<img :src="'/ethan-and-joel.png'" style="max-height: 330px; margin: 0 auto; display: block;" />

**Different:** each city makes its own style of pizza.  
**The same:** every store does our four steps.

---
layout: default
---

# First Attempt — a Factory for Each City

<img :src="'/franchise-factories.png'" style="max-height: 250px; margin: 0 auto; display: block;" />

```java
PizzaStore nyStore      = new PizzaStore(new NYPizzaFactory());        // thin crust
PizzaStore chicagoStore = new PizzaStore(new ChicagoPizzaFactory());   // deep dish
```

<v-click>

**It works!** Ethan is happy, and Joel is happy.

</v-click>

---
layout: two-cols
---

# Then We Visit the Stores

He uses our factory. But he wrote the steps himself:

```java
// somewhere in Chicago
Pizza pizza =
    chicagoFactory.createPizza("cheese");
pizza.prepare();
pizza.bake();
pizza.bake();   // "extra crispy"
pizza.box();    // forgot to cut it!
```

<v-click>

Java doesn't complain. **Joel does.**

</v-click>

::right::

<img :src="'/franchise-chef.png'" style="max-height: 420px; margin: 0 auto; display: block;" />

---
layout: statement
---

# How can a city choose its own pizza, but not its own steps?

---
layout: default
---

# A Form With One Empty Line

The head office prints a form. Every city gets the same one:

> 1. Create the pizza: `__________________` ← *each city fills this in*
> 2. Prepare it.
> 3. Bake it.
> 4. Cut it.
> 5. Box it.

<v-click>

| The form | The pattern | Pizza store |
|---|---|---|
| The form | Creator | `PizzaStore` |
| The empty line | Factory method | `abstract createPizza(...)` |
| Filled in by one city | Concrete creator | `NYPizzaStore` |
| What comes out | Product | `Pizza` |

</v-click>

---
layout: default
---

# The Parent Has the Steps

```java
public abstract class PizzaStore {

    public Pizza orderPizza(String type) {
        Pizza pizza = createPizza(type);       // the empty line

        pizza.prepare();
        pizza.bake();
        pizza.cut();
        pizza.box();
        return pizza;
    }

    // the factory method: each store decides which pizza to create
    abstract Pizza createPizza(String type);
}
```

---
layout: default
---

# The Child Chooses the Pizza

```java
public class NYPizzaStore extends PizzaStore {

    Pizza createPizza(String type) {
        if (type.equals("cheese")) {
            return new NYStyleCheesePizza();
        } else if (type.equals("veggie")) {
            return new NYStyleVeggiePizza();
        }
        return null;
    }
}
```

`ChicagoPizzaStore` looks the same, with Chicago pizzas. There are **no steps** here, so there's nothing to forget.

---
layout: default
---

# Pause — So Who *Does* Decide?

<img :src="'/who-decides.png'" style="max-height: 330px; margin: 0 auto; display: block;" />

---
layout: two-cols
---

# Follow Ethan's Order

**You** decide, when you write `new NYPizzaStore()`.

1. Create the New York store
2. `orderPizza("cheese")` runs in the **parent**
3. `createPizza("cheese")` runs in the **child**
4. The parent does the four steps

The parent only knows that it has *a* `Pizza`.

::right::

<img :src="'/ethan-order.png'" style="max-height: 450px; margin: 0 auto; display: block;" />

---
layout: image
image: /factory-method-creator-classes.png
backgroundSize: contain
---

---
layout: default
---

# The Same Shape, for Any Program

<img :src="'/factory-method-pattern-defined.png'" style="max-height: 420px; margin: 0 auto; display: block;" />

---
layout: default
---

# The Factory Method Pattern, Defined

In plain words: **the parent does the steps, and the child chooses what to create.**

> **The Factory Method Pattern** defines an interface for creating an object, but lets subclasses decide which class to instantiate. Factory Method lets a class defer instantiation to subclasses.

<v-click>

California wants a store too? Write `CaliforniaPizzaStore` and its pizzas.  
`PizzaStore`, New York and Chicago **don't change**. That's Open-Closed.

</v-click>

---
layout: two-cols
---

# No Factory: Count the Arrows

One `PizzaStore` creates every pizza for every city. **Eight** arrows leave it.

<img :src="'/dependent-pizza-store-diagram.png'" style="max-height: 330px;" />

::right::

# With the Factory Method

**One** arrow leaves it, to the abstract `Pizza`. That's Dependency Inversion.

<img :src="'/dip-after-factory-method.png'" style="max-height: 330px;" />

---
layout: section
---

# Chapter 3
## The Wrong Sauce

---
layout: default
---

# The Story — "My New York Pizza Tastes Wrong"

The store did every step. But it used **Chicago's sauce**, because it was cheaper.

<img :src="'/region-menus.png'" style="max-height: 350px; margin: 0 auto; display: block;" />

---
layout: default
---

# The Code Lets It Happen

```java
public class NYStyleCheesePizza extends Pizza {
    void prepare() {
        dough  = new ThinCrustDough();
        sauce  = new PlumTomatoSauce();   // oops! That's Chicago's sauce
        cheese = new ReggianoCheese();
    }
}
```

<v-click>

`PlumTomatoSauce` is a `Sauce`, so Java is happy. Only Ethan isn't.

</v-click>

<v-click>

Each pizza picks its ingredients **one by one**. Nothing says that they must match.

</v-click>

---
layout: two-cols
---

# Ingredients Come in Families

Each grey shape is one **family**. They belong together.

<v-click>

**The idea:** one **supplier** for each city.

The New York store calls the New York supplier for everything. That supplier *has no* plum tomato sauce.

You can't mix, because you only call one place.

</v-click>

::right::

<img :src="'/ingredient-families.png'" style="max-height: 450px; margin: 0 auto; display: block;" />

---
layout: default
---

# The Supplier — an Abstract Factory

```java
public interface PizzaIngredientFactory {
    Dough  createDough();
    Sauce  createSauce();
    Cheese createCheese();
    Clams  createClam();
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

The whole family is in one class.

</v-click>

---
layout: default
---

# The Pizza Asks Its Supplier

```java
public class CheesePizza extends Pizza {
    private PizzaIngredientFactory ingredientFactory;

    public CheesePizza(PizzaIngredientFactory ingredientFactory) {
        this.ingredientFactory = ingredientFactory;
    }

    void prepare() {
        dough  = ingredientFactory.createDough();    // no ingredient names here at all
        sauce  = ingredientFactory.createSauce();
        cheese = ingredientFactory.createCheese();
    }
}
```

`NYPizzaStore` chooses the supplier **once**: `new CheesePizza(ingredientFactory)`

---
layout: default
---

# Follow Ethan's Order Again

<img :src="'/ingredient-factory-order.png'" style="max-height: 430px; margin: 0 auto; display: block;" />

---
layout: image
image: /ingredient-factory-classes.png
backgroundSize: contain
---

---
layout: image
image: /abstract-factory-pattern-defined.png
backgroundSize: contain
---

---
layout: default
---

# The Abstract Factory Pattern, Defined

In plain words: **one object that makes a whole matching set.**

> **The Abstract Factory Pattern** provides an interface for creating families of related or dependent objects without specifying their concrete classes.

<v-click>

- A new **city** is easy: one new factory class.
- A new **ingredient** is expensive: change the interface, and then every factory.

</v-click>

---
layout: default
class: text-sm
---

# The Three Factories Side by Side

| | Simple Factory | Factory Method | Abstract Factory |
|---|---|---|---|
| The problem | The menu keeps changing | Own pizza, same steps | Ingredients must match |
| In plain words | One helper class with all the `new` lines | The parent does the steps, the child chooses | One object that makes a matching set |
| In our story | `SimplePizzaFactory` | `createPizza()` in `NYPizzaStore` | `NYPizzaIngredientFactory` |
| Creates | one product | one product | a family of products |
| How | call a helper object | extend a class | pass in a factory object |
| Real pattern? | No, an idiom | Yes | Yes |

---
layout: two-cols
---

# Just Write `new` When...

- there's only **one class**, and no choice to make
- the class **almost never changes**: `ArrayList`, `String`, `LocalDate`
- you're in **`main`**, where concrete names belong

::right::

# Think About a Factory When...

- the same `if`/`else` shows up in a **second place**
- a test needs a **fake** object
- several objects **must match**

---
layout: default
---

# Pause — Discuss

> In the coffee shop we wrote `new Mocha(new HouseBlend())` directly. Should that go through a factory? Give one reason for and one against.

---
layout: section
---

# Exercise
## Refactor the Pizza Store

---
layout: default
---

# The Pizza Store

Open the **`factory`** folder in IntelliJ and follow its `README.md`. One `PizzaStore` makes the pizzas for both cities. **Change the design, not the output.**

**Step 1 (~3 min)** — press ▶ next to `main` in `PizzaTestDrive.java`. Then change the first `"NY"` to `"Boston"`. What happens? Change it back.

**Step 2 (~9 min)** — README Steps 1 and 2: separate the two jobs, then create `NYPizzaStore` and `ChicagoPizzaStore`. The test stays green.

**Homework** — README Steps 3 and 4: make `PizzaStore` abstract, then open a store in California. **You may not open `PizzaStore.java` for California.**

How many lines of `PizzaStore` did you change for California? It should be **zero**.

---
layout: default
class: text-sm
---

# Recap

- `new` always names a concrete class. Keep it away from code that shouldn't change.

- **Simple Factory**: one helper class with all the `new` lines.

- **Factory Method Pattern**: the parent does the steps, and the child chooses what to create.

- **Abstract Factory Pattern**: one object that makes a whole matching set.

- `PizzaStore` depends only on the abstract `Pizza`. That's **Dependency Inversion**.

- **Decorator adds. Factories create.**
