# 7. Decorator & the Factory Family

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Complete session 6. This lesson works the same way: first a story, then the problem, then the pattern.
- Remember two ideas: **Open-Closed** from session 3 (add new code, don't edit old code) and **Dependency Inversion** from session 5 (depend on abstractions, not on concrete classes).

**By the end you'll be able to:**
- Explain the Decorator Pattern with a cup of coffee: a wrapper **is a** drink and **has a** drink.
- Add something new to an object without editing its class.
- Explain why `new` in the wrong place makes code hard to change.
- Tell Simple Factory, Factory Method and Abstract Factory apart, and pick the right one.
- Say when a factory is *not* worth it.

---

## Part 1 — The Decorator Pattern

### The story: a coffee shop

**Starbuzz Coffee** sells four coffees. They hire us to write the program that prices each order. They already have a few classes:

![Beverage is an abstract class with description, getDescription() and cost(); HouseBlend, DarkRoast, Decaf and Espresso extend it](./assets/starbuzz-first-design.png)

`Beverage` is the parent. Every coffee is a child class with its own `cost()`. This is a good design. Nothing is wrong yet.

### Then come the condiments

Customers don't only want coffee. They want milk, soy, mocha (chocolate) or whip (whipped cream) on it. These extras are called **condiments**, and each one costs a little more. Here is the full menu:

![The Starbuzz menu: House Blend .89, Dark Roast .99, Decaf 1.05, Espresso 1.99; Steamed Milk .10, Mocha .20, Soy .15, Whip .10](./assets/starbuzz-menu.png)

So our job is: **for any coffee, with any condiments, print the right description and the right price.**

### Three orders, from counter to receipt

Before any design, let's be clear about what must *happen*:

| The customer says | We add up | The receipt shows |
|---|---|---|
| "An espresso." | 1.99 | `Espresso $1.99` |
| "A house blend with mocha and whip." | 0.89 + 0.20 + 0.10 | `House Blend Coffee, Mocha, Whip $1.19` |
| "A dark roast with milk, mocha and whip." | 0.99 + 0.10 + 0.20 + 0.10 | `Dark Roast Coffee, Milk, Mocha, Whip $1.39` |

**One** coffee, and **any mix** of extras on top. That's the whole problem.

### First attempt: one class for every mix

Every coffee has its own class, so let's give every *mix* its own class too: `HouseBlendWithMocha`, `HouseBlendWithMochaAndWhip`, `DarkRoastWithMilkAndMochaAndWhip`...

![Beverage with dozens of subclasses, one for each combination of drink and condiments](./assets/class-explosion.png)

Let's count. There are four coffees. Each of the four condiments is either on the coffee or not. That's 4 × 2 × 2 × 2 × 2 = **64 classes**, for a shop that sells four coffees. The book calls this a **class explosion**.

> **Pause.** Starbuzz adds one more condiment, oat milk. How many classes do we have now? Is this rigidity, fragility or immobility (session 1)?

Nobody wants to write that. We need a better idea.

### Second attempt: on/off switches

Somebody says: "Why do we need all these classes? Put a `true`/`false` switch for each condiment in the parent."

![Beverage with a true/false value for each condiment, and cost() in the parent class](./assets/beverage-with-flags.png)

```java
public abstract class Beverage {
    protected String description = "Unknown Beverage";

    private boolean milk, soy, mocha, whip;          // the switches

    public void setMilk(boolean milk)   { this.milk = milk; }
    public void setSoy(boolean soy)     { this.soy = soy; }
    public void setMocha(boolean mocha) { this.mocha = mocha; }
    public void setWhip(boolean whip)   { this.whip = whip; }

    public String getDescription() {
        String text = description;
        if (milk)  text += ", Milk";
        if (soy)   text += ", Soy";
        if (mocha) text += ", Mocha";
        if (whip)  text += ", Whip";
        return text;
    }

    public double cost() {                           // the price of the condiments
        double condiments = 0;
        if (milk)  condiments += 0.10;
        if (soy)   condiments += 0.15;
        if (mocha) condiments += 0.20;
        if (whip)  condiments += 0.10;
        return condiments;
    }
}

public class HouseBlend extends Beverage {
    public HouseBlend() { description = "House Blend Coffee"; }

    public double cost() { return 0.89 + super.cost(); }   // my price + the condiments
}
```

An order turns on the switches it needs:

```java
Beverage order = new HouseBlend();
order.setMocha(true);
order.setWhip(true);
// House Blend Coffee, Mocha, Whip $1.19
```

**This works.** From 64 classes down to five: `Beverage` and the four coffees. Every price on the receipt is right. The customer is happy, and we go home.

![One person says "five classes total, this is definitely the way to go"; another says "I'm not so sure, how might the design need to change in the future?"](./assets/starbuzz-five-classes.png)

### Then the phone rings

**Monday. "Please add oat milk."** We open `Beverage` and change it in four places: a new switch, a new `set...` method, a new line in `getDescription()` and a new line in `cost()`. Every coffee depends on `Beverage`. If we make a mistake here, **every** price in the shop can be wrong.

**Wednesday. "Mocha costs more now."** The price of mocha is inside `Beverage` too. We open it again. Why does a class about *drinks* change when *chocolate* gets more expensive?

**Friday. "A customer wants a double mocha."** Easy, we say `setMocha(true)` twice:

```java
order.setMocha(true);
order.setMocha(true);   // still just "on". The customer pays for one mocha.
```

A switch is on or off. **It can't count.**

| Day | Request | What goes wrong | Symptom (session 1) |
|---|---|---|---|
| Monday | Add oat milk | Edit `Beverage` in four places, and risk every price in the shop | Rigidity, fragility |
| Wednesday | Change the price of mocha | Edit `Beverage`, the class every coffee depends on | Fragility |
| Friday | Double mocha | A switch can't count; the design can't do it | Rigidity |

### What went wrong

The code did work. The problem is what `Beverage` **knows**. The book makes almost the same list as our phone calls:

![The book's list: price changes force us to alter existing code; new condiments force us to add methods and alter cost; iced tea would inherit hasWhip; what about a double mocha?](./assets/starbuzz-switch-problems.png)

`Beverage` knows the **name** of each condiment, the **price** of each one, and **how many** you can have. So every change to the condiments becomes a change to `Beverage`. Ask the session 1 question, *"what varies?"* Here it's **the condiments**. And that's exactly the part we wrote into the parent class.

This breaks Open-Closed (session 3). The book says it like this:

> **Classes should be open for extension, but closed for modification.**

> **Pause.** Starbuzz wants to sell iced tea. `IcedTea` extends `Beverage`. Which methods does it get that make no sense for tea? Where have you seen this mistake before? (Think of a duck made of rubber.)

So we need something that sounds impossible: **we must add things to a drink, without the drink knowing that condiments exist.** How?

---

### An idea from gift wrapping

You already know something that works this way. Think of a birthday present:

1. You buy a book.
2. You put **paper** around it. It's still a present.
3. You put a **ribbon** around the paper. It's still a present.
4. You want a second ribbon? Put another one around it.

The book didn't change. It doesn't know that it's wrapped. And the ribbon doesn't know what's inside. It only knows there's *a present* in there.

Now ask, "How much did this present cost?" The ribbon says: "I don't know, let me **ask the thing inside me**, and then **add my own price**."

### Wrapping one coffee, step by step

Now do the same with a coffee. A customer orders a **dark roast with mocha and whip**.

**1. Start with the coffee.** In code: `Beverage order = new DarkRoast();`

![A circle: DarkRoast, with a cost() method](./assets/wrapping-1-dark-roast.png)

**2. Wrap it in mocha.** In code: `order = new Mocha(order);`

The mocha goes *around* the coffee. Mocha has a `cost()` method too, just like the coffee inside.

![Mocha is a bigger circle around DarkRoast; both have cost()](./assets/wrapping-2-mocha.png)

**3. Wrap that in whip.** In code: `order = new Whip(order);`

![Whip is a circle around Mocha, which is around DarkRoast; each has cost()](./assets/decorator-wrapping.png)

**4. Ask for the price.** In code: `order.cost()`. We only ask the outside one, `Whip`. Follow the numbers 1 to 6:

![cost() is called on Whip, which calls Mocha, which calls DarkRoast; .99, .20 and .10 come back and add up to $1.29](./assets/drink-order.png)

You can read the picture as a conversation:

> "Whip, how much?" "Let me ask Mocha." "Mocha, how much?" "Let me ask Dark Roast." "**0.99**."
> Mocha: "Plus 0.20. That's **1.19**." Whip: "Plus 0.10. That's **1.29**."

Whip and Mocha did the adding, and **the code of `DarkRoast` never changed**.

### Back to the coffee shop

It's the same story with different names:

| Present | The pattern | Coffee shop |
|---|---|---|
| Any present, wrapped or not | Component | `Beverage` |
| The book | Concrete component | `DarkRoast`, `HouseBlend`, ... |
| "Something you wrap around a present" | Decorator | `CondimentDecorator` |
| Paper, ribbon | Concrete decorator | `Mocha`, `Whip`, ... |
| "Ask inside, then add my price" | the decorator calls the wrapped object | `beverage.cost() + 0.20` |

To **decorate** means to add something on top to make it nicer. That's where the name comes from.

And the three phone calls?

- **Monday, oat milk:** write one new class, `OatMilk`. `Beverage` doesn't change.
- **Wednesday, the price of mocha:** open `Mocha`, and nothing else.
- **Friday, double mocha:** wrap it twice. **No new code at all.**

> **Pause.** `Whip` can go around a plain `DarkRoast`, or around a `DarkRoast` that already has mocha on it. `Whip` can't tell the difference. What must `DarkRoast` and `Mocha` have in common to make that possible?

---

### The solution — a wrapper is a drink, and has a drink

The answer to the Pause: they must have **the same type**. `Mocha` must be a `Beverage` too. Then a wrapped coffee can go anywhere a coffee can go, even inside another wrapper. So every wrapper follows two rules:

- It **is a** `Beverage` (it extends `Beverage`).
- It **has a** `Beverage` (a field that holds the drink inside it).

Here are all the classes. Find the two rules in the picture: the straight arrow up from `CondimentDecorator` is **is a**, and the curved arrow is **has a**.

![Beverage with HouseBlend, DarkRoast, Espresso and Decaf on one side; CondimentDecorator with Milk, Mocha, Soy and Whip on the other](./assets/starbuzz-classes.png)

---

### The coffee shop implementation

**1. `Beverage` gets small again.** No switches, no condiments, no prices.

```java
public abstract class Beverage {
    protected String description = "Unknown Beverage";

    public String getDescription() {
        return description;
    }

    public abstract double cost();
}
```

**2. A coffee knows only its own price.**

```java
public class HouseBlend extends Beverage {
    public HouseBlend() { description = "House Blend Coffee"; }

    public double cost() { return 0.89; }
}

public class DarkRoast extends Beverage {
    public DarkRoast() { description = "Dark Roast Coffee"; }

    public double cost() { return 0.99; }
}
```

**3. The wrapper: is a `Beverage`, has a `Beverage`.**

```java
public abstract class CondimentDecorator extends Beverage {   // is a Beverage
    protected Beverage beverage;                              // has a Beverage

    public CondimentDecorator(Beverage beverage) {
        this.beverage = beverage;
    }

    // every condiment must write its own version
    public abstract String getDescription();
}
```

**4. Each condiment asks the inside, then adds its own part.**

```java
public class Mocha extends CondimentDecorator {
    public Mocha(Beverage beverage) { super(beverage); }

    public String getDescription() {
        return beverage.getDescription() + ", Mocha";   // ask inside, then add my name
    }

    public double cost() {
        return beverage.cost() + 0.20;                  // ask inside, then add my price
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

**5. An order is a coffee with wrappers around it.**

```java
Beverage order = new DarkRoast();
order = new Mocha(order);
order = new Whip(order);
System.out.printf("%s $%.2f%n", order.getDescription(), order.cost());
// Dark Roast Coffee, Mocha, Whip $1.29
```

### Follow one order through the code

Here is everything that happens when we call `order.cost()`:

1. `order` is the `Whip` object. `Whip.cost()` calls `beverage.cost()` on the thing inside it.
2. The thing inside is `Mocha`. `Mocha.cost()` also calls `beverage.cost()` on the thing inside it.
3. The thing inside is `DarkRoast`. There's nothing inside it, so it returns `0.99`.
4. `Mocha` adds `0.20` and returns `1.19`.
5. `Whip` adds `0.10` and returns `1.29`.

`getDescription()` works the same way. The inside answers first, so the text reads `Dark Roast Coffee`, then `, Mocha`, then `, Whip`.

### And the double mocha?

Friday's customer gets it with the classes we already have:

```java
Beverage order = new HouseBlend();
order = new Soy(order);
order = new Mocha(order);
order = new Mocha(order);   // a second mocha: just wrap again
order = new Whip(order);
// House Blend Coffee, Soy, Mocha, Mocha, Whip $1.54
```

![Whip around Mocha around Mocha around Soy around HouseBlend; the prices add up to $1.54](./assets/double-mocha-order.png)

---

### The pattern defined

Here is the general picture, for any program and not just coffee. Compare it with the coffee shop classes above: it's the same shape.

![Component, ConcreteComponent, Decorator with a wrapped Component, and two ConcreteDecorators](./assets/decorator-class-diagram.png)

| Role | Its job | In the coffee shop |
|---|---|---|
| Component | The type that everything shares | `Beverage` |
| Concrete component | The real thing we wrap | `HouseBlend`, `DarkRoast`, `Espresso`, `Decaf` |
| Decorator | Is a component, and has a component | `CondimentDecorator` |
| Concrete decorator | Asks the inside, then adds something | `Milk`, `Mocha`, `Soy`, `Whip` |

Now the formal definition should be easy to read. "Additional responsibilities" means the extras, and "dynamically" means while the program is running:

> **The Decorator Pattern** attaches additional responsibilities to an object dynamically. Decorators provide a flexible alternative to subclassing for extending functionality.

---

### But wait, isn't that inheritance?

In session 1 we said *favor composition over inheritance*. And now `CondimentDecorator extends Beverage`!

> **Pause.** Is this the same mistake as `RubberDuck` inheriting `fly()`? Try to explain the difference before you read on.

There are two reasons to inherit:

| | What we inherit | Example |
|---|---|---|
| Session 1 | **Behavior** (code) | `RubberDuck` got the code of `fly()`, and didn't want it |
| Decorator | The **type** | `Mocha` can go anywhere a `Beverage` can go |

The *behavior*, adding up the price, doesn't come from the parent. It comes from the object **inside** the wrapper. That's composition. In short: **inherit the type, compose the behavior.**

### You've already used one

Java's own file classes are decorators:

```java
InputStream in = new BufferedInputStream(new FileInputStream("menu.txt"));
```

`FileInputStream` is the coffee: it reads a file. `BufferedInputStream` is the mocha: it wraps around and makes the reading faster. Both are an `InputStream`.

---

## Exercise — Refactor the coffee shop

Unzip `session-07-decorator-and-factory.zip`. In IntelliJ, choose **File → Open…** and open the **`decorator`** folder. Follow the `README.md` inside it; this is a summary.

The program starts at our **second attempt**, with the switches (milk, mocha and whip; soy isn't there yet). It works. Your job is to refactor it to the Decorator Pattern **without changing what it prints**. A test, `OutputTest`, checks that for you.

### Step 1 — see the problem (~4 min)

Press ▶ next to `main` in `StarbuzzCoffee.java`:

```
Espresso $1.99
House Blend Coffee, Mocha, Whip $1.19
Dark Roast Coffee, Milk, Mocha, Whip $1.39
```

Then try to order a double mocha with the switches. Look at the price, and remove the line again.

### Step 2 — refactor (~20 min)

README Steps 1 to 4. Create `CondimentDecorator`, then `Milk`, `Mocha` and `Whip`. Wrap the orders in `StarbuzzCoffee`. Then delete the switches from `Beverage`. Run the test after every step. The output must stay the same.

### Step 3 — prove it was worth it (~8 min)

README Step 5. Add `Soy` (it costs `0.15`), with one rule: **you may not open `Beverage.java`**.

Count the lines you changed in `Beverage` to add soy. It should be **zero**.

---

## Part 2 — The Factory Family

A **factory** is a place that makes things. In code, it's a place that makes *objects*. There are three kinds, and each one solves the problem that the one before it left behind. So this part is one long story in three chapters:

| Chapter | The problem | The answer |
|---|---|---|
| 1 | The menu keeps changing | Simple Factory |
| 2 | Every city wants its own pizza, but the same steps | Factory Method |
| 3 | The ingredients must match | Abstract Factory |

---

### Chapter 1 — The menu keeps changing

#### The story: we open a pizza store

We own a pizza store in a town called Objectville. Every order goes through the same four steps: **prepare, bake, cut, box**. The customer only chooses the type:

```java
public class PizzaStore {
    public Pizza orderPizza(String type) {
        Pizza pizza = null;

        if (type.equals("cheese")) {
            pizza = new CheesePizza();
        } else if (type.equals("greek")) {
            pizza = new GreekPizza();
        } else if (type.equals("pepperoni")) {
            pizza = new PepperoniPizza();
        }

        pizza.prepare();
        pizza.bake();
        pizza.cut();
        pizza.box();
        return pizza;
    }
}
```

`Pizza` is an abstract class, and each pizza is a child class. **This works.** Pizzas go out of the door.

#### Then the phone rings

**Monday. "Everybody sells clam and veggie pizza now. Add them."** We open `orderPizza()` and add two more `else if` parts.

**Wednesday. "Nobody buys the Greek pizza. Take it off the menu."** We open `orderPizza()` again. The four steps are in the same method. One wrong `}` and *nobody* can order *any* pizza.

**Friday. "We're starting home delivery."** A new class, `HomeDelivery`, needs pizzas too. So we **copy** the whole `if`/`else` into it. From now on, every new pizza means two edits. If we forget one, people can buy a clam pizza in the store but not at home.

| Day | Request | What goes wrong | Symptom (session 1) |
|---|---|---|---|
| Monday | Add two pizzas | Must edit `orderPizza()` | Rigidity |
| Wednesday | Remove a pizza | Edit it again, and risk the four steps that work | Fragility |
| Friday | Make pizzas somewhere else too | Can't reuse the choice, so we copy it | Immobility |

#### What went wrong

Look at the method again. It has **two jobs**:

| Part of `orderPizza()` | Does it change? |
|---|---|
| Choose **which** pizza to create (the `if`/`else` with all the `new`) | All the time |
| Do the **steps**: prepare, bake, cut, box | Almost never |

*What varies?* **Which pizza we create.** And the trouble starts at the word `new`:

![Duck duck = new MallardDuck(): we want to use abstract types to keep code flexible, but we have to create an instance of a concrete class](./assets/new-is-concrete.png)

The left side can be abstract (`Duck`, `Pizza`). The right side can't: after `new` you must write the name of a concrete class. So the class that says `new` **knows** every concrete class. There's nothing wrong with `new` itself. The problem is `new` on things that change, in the middle of code that shouldn't change.

> **Pause.** Somebody must write `new CheesePizza()` somewhere, or there are no pizzas. If not in `orderPizza()`, then where?

#### The idea: ask the kitchen

In a restaurant, the waiter doesn't make the pizza. The waiter asks the **kitchen** for one, and brings it to you. When the menu changes, the kitchen learns a new recipe. The waiter's job stays the same.

So let's build a kitchen: one class whose only job is to create pizzas.

#### The fix: a Simple Factory

```java
public class SimplePizzaFactory {
    public Pizza createPizza(String type) {
        if (type.equals("cheese")) {
            return new CheesePizza();
        } else if (type.equals("pepperoni")) {
            return new PepperoniPizza();
        } else if (type.equals("clam")) {
            return new ClamPizza();
        } else if (type.equals("veggie")) {
            return new VeggiePizza();
        }
        return null;
    }
}
```

The store asks the factory, and keeps only the steps:

```java
public class PizzaStore {
    private SimplePizzaFactory factory;

    public PizzaStore(SimplePizzaFactory factory) {
        this.factory = factory;
    }

    public Pizza orderPizza(String type) {
        Pizza pizza = factory.createPizza(type);   // ← no pizza names here at all

        pizza.prepare();
        pizza.bake();
        pizza.cut();
        pizza.box();
        return pizza;
    }
}
```

Here are all the classes together. `PizzaStore` has one arrow, to the factory. Only the factory knows the concrete pizzas.

![PizzaStore uses SimplePizzaFactory, which creates the concrete pizzas; all of them extend Pizza](./assets/simple-factory-class-diagram.png)

And the three phone calls?

- **Monday and Wednesday, the menu changes:** open `SimplePizzaFactory`. The four steps are safe.
- **Friday, home delivery:** `HomeDelivery` asks the same factory. Nothing is copied.

We didn't remove the `new`. We put it **in one place**.

> **Note:** The book says Simple Factory isn't a real design pattern, only a common habit (an *idiom*). It's still useful, and it's a good warm-up for the next two.

---

### Chapter 2 — New York and Chicago

#### The story: everybody wants our store

Our pizza store is a success. Now people in other cities want to open one too. But pizza isn't the same everywhere. Meet Ethan and Joel:

![Ethan likes New York style pizza with a thin crust; Joel likes Chicago style deep dish pizza with a thick crust](./assets/ethan-and-joel.png)

So we need two things at the same time:

- **Different:** each city makes its own style of pizza.
- **The same:** every store does our four steps. That's why our pizza is good.

#### First attempt: a factory for each city

We already have a tool for this. We make two factories, and give each store the one it needs:

![PizzaStore can use a NYPizzaFactory or a ChicagoPizzaFactory](./assets/franchise-factories.png)

```java
PizzaStore nyStore = new PizzaStore(new NYPizzaFactory());
nyStore.orderPizza("cheese");        // thin crust

PizzaStore chicagoStore = new PizzaStore(new ChicagoPizzaFactory());
chicagoStore.orderPizza("cheese");   // deep dish
```

**This works.** Ethan is happy, and Joel is happy.

#### Then we visit the stores

The Chicago store has a new chef:

![A chef thinks: "I've been making pizza for years, so I thought I'd add my own improvements to the PizzaStore procedures..."](./assets/franchise-chef.png)

He uses our factory. But he wrote the steps himself:

```java
// somewhere in Chicago
Pizza pizza = chicagoFactory.createPizza("cheese");
pizza.prepare();
pizza.bake();
pizza.bake();       // "I like it extra crispy"
pizza.box();        // he forgot to cut it!
```

Java doesn't complain. Joel opens the box, and the pizza isn't cut. In another store they use somebody else's boxes.

#### What went wrong

The factory gives you a pizza, and then you can do **anything** with it. The *creating* and the *steps* are in two separate classes, and nothing ties them together.

*What varies?* Which pizza each city makes. *What must stay the same?* The steps. So the question is: **how can a city choose its own pizza, but not its own steps?**

#### The idea: a form with one empty line

Think of a form from the head office. Everything is already printed on it, except one line:

> 1. Create the pizza: `__________________`  ← *each city fills this in*
> 2. Prepare it.
> 3. Bake it.
> 4. Cut it.
> 5. Box it.

A city **must** fill in the empty line, or the form isn't complete. The other lines are already printed.

In Java, the form is an **abstract class**, and the empty line is an **abstract method**:

| The form | The pattern | Pizza store |
|---|---|---|
| The form from the head office | Creator | `PizzaStore` |
| The empty line | Factory method | `abstract Pizza createPizza(String type)` |
| A form filled in by one city | Concrete creator | `NYPizzaStore`, `ChicagoPizzaStore` |
| What comes out | Product | `Pizza` |

#### The fix: the Factory Method Pattern

**1. The parent has the steps, and one empty line.**

```java
public abstract class PizzaStore {
    public Pizza orderPizza(String type) {
        Pizza pizza = createPizza(type);   // the empty line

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

**2. Each city fills in the empty line.**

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

`ChicagoPizzaStore` looks the same, with Chicago pizzas.

> **Pause.** The book asks this question about our code. `orderPizza()` calls `createPizza()`, but it doesn't know which pizza it will get. So who *does* decide?

![orderPizza() calls createPizza() to get a pizza, but it can't decide which kind; so who does decide?](./assets/who-decides.png)

#### Follow Ethan's order

The answer to the Pause: **you** decide, when you write `new NYPizzaStore()`. After that, Java always runs the `createPizza()` of that store. Follow the four steps:

![Four steps: create a NYPizzaStore, call orderPizza, which calls createPizza in the subclass, then prepare, bake, cut and box](./assets/ethan-order.png)

1. We create a `NYPizzaStore`. This is the decision.
2. We call `orderPizza("cheese")`. `NYPizzaStore` doesn't have that method, so the one in the parent runs.
3. The parent calls `createPizza("cheese")`. The object is a `NYPizzaStore`, so the New York version runs, and returns a `NYStyleCheesePizza`.
4. The parent does the four steps. It only knows that it has *a* `Pizza`.

#### Back to our chef

- **Chicago forgets to cut the pizza:** `ChicagoPizzaStore` doesn't contain the steps anymore. It gets them from the parent, so there's nothing to forget. (To be very strict, write `final` in front of `orderPizza()`. Then no city can replace it.)
- **California wants a store too:** write `CaliforniaPizzaStore` and its pizzas. `PizzaStore`, New York and Chicago don't change. That's Open-Closed.

#### The pattern defined

Here are our classes. The stores are on top (the **creators**), and the pizzas are below (the **products**):

![PizzaStore with NYPizzaStore and ChicagoPizzaStore; Pizza with the New York and Chicago pizzas](./assets/factory-method-creator-classes.png)

And the same shape in general:

![Creator with an abstract factoryMethod(); ConcreteCreator implements it and creates a ConcreteProduct](./assets/factory-method-pattern-defined.png)

In plain words: **the parent does the steps, and the child chooses what to create.** The book's definition says the same thing. "Instantiate" means "create with `new`":

> **The Factory Method Pattern** defines an interface for creating an object, but lets subclasses decide which class to instantiate. Factory Method lets a class defer instantiation to subclasses.

#### Count the arrows: Dependency Inversion

What if we had never heard of factories? Then one `PizzaStore` would create all the pizzas for all the cities by itself, with one very long `if`/`else`. Count the arrows that leave `PizzaStore`:

![PizzaStore has an arrow to each of the eight concrete pizza classes](./assets/dependent-pizza-store-diagram.png)

Eight. And California adds more. Now look at our store, with the factory method:

![PizzaStore points at Pizza, and all the concrete pizzas point up at Pizza](./assets/dip-after-factory-method.png)

**One** arrow leaves `PizzaStore`, and it goes to the abstract `Pizza`. The concrete pizzas now point *up* at `Pizza` too. This is Dependency Inversion from session 5: *depend on abstractions, not on concrete classes.*

---

### Chapter 3 — The wrong sauce

#### The story: a customer complains

All the stores follow our steps now. Then Ethan calls: **"My New York pizza tastes wrong."**

We check. The store did every step. But it used Chicago's sauce, because it was cheaper. Our cities use different ingredients for the same pizza. Compare the two menus:

![The Chicago menu uses plum tomato sauce and mozzarella; the New York menu uses marinara sauce and Reggiano cheese](./assets/region-menus.png)

The ingredients of one city belong together. They're a **family**. Each grey shape in this picture is one family:

![Three families of ingredients: Chicago, New York and California, each with its own clams, sauce, dough and cheese](./assets/ingredient-families.png)

#### First attempt: each pizza creates its own ingredients

```java
public class NYStyleCheesePizza extends Pizza {
    void prepare() {
        dough  = new ThinCrustDough();
        sauce  = new PlumTomatoSauce();   // oops! That's Chicago's sauce
        cheese = new ReggianoCheese();
    }
}
```

**This compiles, and it runs.** `PlumTomatoSauce` is a `Sauce`, so Java is happy. Only Ethan isn't. And every New York pizza class has these lines, so there are many places to make this mistake.

#### What went wrong

Each pizza picks its ingredients **one by one**. Nothing says that the three must match. *What varies?* **The whole family of ingredients.** So we should choose the family **once**, and not every ingredient separately.

#### The idea: one supplier for each city

Give each city one **supplier**. The New York store calls the New York supplier for everything: dough, sauce, cheese and clams. That supplier *has no* plum tomato sauce. You can't mix, because you only call one place.

#### The fix: the Abstract Factory Pattern

**1. What every supplier must be able to make:**

```java
public interface PizzaIngredientFactory {
    Dough  createDough();
    Sauce  createSauce();
    Cheese createCheese();
    Clams  createClam();
}
```

**2. The New York supplier. The whole family is in one class:**

```java
public class NYPizzaIngredientFactory implements PizzaIngredientFactory {
    public Dough  createDough()  { return new ThinCrustDough(); }
    public Sauce  createSauce()  { return new MarinaraSauce(); }
    public Cheese createCheese() { return new ReggianoCheese(); }
    public Clams  createClam()   { return new FreshClams(); }
}
```

**3. The pizza gets a supplier, and asks it for everything:**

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

**4. The store chooses the supplier, once:**

```java
public class NYPizzaStore extends PizzaStore {
    private PizzaIngredientFactory ingredientFactory = new NYPizzaIngredientFactory();

    Pizza createPizza(String type) {
        if (type.equals("cheese")) {
            return new CheesePizza(ingredientFactory);
        } else if (type.equals("clam")) {
            return new ClamPizza(ingredientFactory);
        }
        return null;
    }
}
```

We don't need `NYStyleCheesePizza` and `ChicagoStyleCheesePizza` anymore. There's one `CheesePizza`, and the supplier makes the difference.

#### Follow Ethan's order again

Steps 1 to 3 are the same as before: a New York store, `orderPizza("cheese")`, and `createPizza("cheese")`. The new part starts at step 4:

![Step 4: a CheesePizza is created with the New York ingredient factory; step 5: prepare() asks the factory for thin crust, marinara and Reggiano](./assets/ingredient-factory-order.png)

The pizza says "give me sauce". It doesn't know which sauce it will get. The New York supplier gives marinara, always.

#### The pattern defined

Here are the two suppliers with everything they make. White is New York, and grey is Chicago:

![PizzaIngredientFactory with a New York and a Chicago factory; each creates its own dough, clams, sauce and cheese](./assets/ingredient-factory-classes.png)

And the general picture. It has many lines, so follow only one factory: `ConcreteFactory1` makes `ProductA1` and `ProductB1`, and never a mix.

![A Client uses AbstractFactory; two concrete factories each create their own ProductA and ProductB](./assets/abstract-factory-pattern-defined.png)

In plain words: **one object that makes a whole matching set.** The book's definition:

> **The Abstract Factory Pattern** provides an interface for creating families of related or dependent objects without specifying their concrete classes.

There's a price. A new *city* is easy: one new factory class. A new *ingredient* is expensive: we must change the interface, and then every factory.

---

### The three factories side by side

| | Simple Factory | Factory Method | Abstract Factory |
|---|---|---|---|
| The problem | The menu keeps changing | Each city's own pizza, the same steps | The ingredients must match |
| In plain words | One helper class with all the `new` lines | The parent does the steps, the child chooses what to create | One object that makes a whole matching set |
| In our story | `SimplePizzaFactory` | `createPizza()` in `NYPizzaStore` | `NYPizzaIngredientFactory` |
| Creates | one product | one product | a family of products |
| How | you call a helper object | you extend a class (inheritance) | you pass in a factory object (composition) |
| Real pattern? | No, an idiom | Yes | Yes |

### When *not* to use a factory

A factory is one more class to write and one more place to look when you read the code. It must be worth it. Just write `new` when:

- **There's only one class to choose from**, and no sign of a second one. No choice, no factory.
- **The class almost never changes.** `new ArrayList<>()` is fine. So are `String` and `LocalDate`.
- **You're in `main`.** `main` is where the concrete names belong.

Think about a factory when:

- the same `if`/`else` that creates objects shows up in a **second place**;
- a test needs to use a **fake** object instead of the real one;
- several objects **must match**.

The book says the same: "never write `new`" is a guideline, not a rule. If you followed it all the time, you couldn't write a single program.

> **Pause.** In the coffee shop we wrote `new Mocha(new HouseBlend())` directly. Should that go through a factory? Give one reason for and one against.

---

## Exercise — Refactor the pizza store

In IntelliJ, choose **File → Open…** and open the **`factory`** folder. Follow the `README.md` inside it; this is a summary.

The program starts with the "eight arrows" kind of store: one `PizzaStore` that makes the pizzas for New York *and* Chicago. It works. Your job is to refactor it to the **Factory Method Pattern** without changing what it prints. `OutputTest` checks that for you.

### Step 1 — see the problem (~3 min)

Press ▶ next to `main` in `PizzaTestDrive.java`. Ethan orders two New York pizzas and Joel orders two Chicago pizzas. The first order prints:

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
```

Then change the first `"NY"` to `"Boston"` and run it again. Java doesn't complain, and the program crashes. Change it back.

### Step 2 — separate the two jobs (~9 min, in class)

README Steps 1 and 2. Move the `if`/`else` out of `orderPizza()` into its own method. Then create `NYPizzaStore` and `ChicagoPizzaStore`. The test stays green the whole time.

### Step 3 — let the stores decide (homework, ~20 min)

README Step 3. Make `PizzaStore` abstract, and turn `createPizza()` into the factory method. The code has errors until all four parts of this step are done. That's expected.

### Step 4 — open a store in California (homework, ~10 min)

README Step 4, with one rule: **you may not open `PizzaStore.java`**.

Count the lines you changed in `PizzaStore` to open the new store. It should be **zero**.

The solutions for both projects will be handed out after class.

---

## Recap

- **The Decorator Pattern** puts a wrapper around an object to add something to it. The wrapper asks the object inside, then adds its own part.
- A decorator **is a** component, so you can use it anywhere and wrap it again. It **has a** component, so it can ask the inside.
- Inherit the **type**, compose the **behavior**. That's why this inheritance is fine.
- A new condiment is one new class, and zero changed lines in `Beverage`. That's Open-Closed.
- `new` always names a concrete class. Keep it away from code that shouldn't change.
- **Simple Factory** moves all the `new` lines into one helper class.
- **The Factory Method Pattern**: the parent does the steps, and the child chooses what to create.
- **The Abstract Factory Pattern**: one object that makes a whole matching set.
- With a factory, the high-level code depends only on the abstract `Pizza`. That's Dependency Inversion.

## Glossary

| Term | Meaning |
|---|---|
| Decorator Pattern | Wrap an object in another object of the same type, to add something to it. |
| Component | The type that the wrapped objects and the wrappers share (`Beverage`). |
| Concrete component | The real object in the middle (`DarkRoast`). |
| Decorator | A wrapper: it is a component, and it has a component. |
| Concrete decorator | A wrapper that adds one specific thing (`Mocha`). |
| Class explosion | One class for every combination, so the number of classes grows out of control. |
| Open-Closed Principle | Classes are open for extension, closed for modification. |
| Factory | A place in the code whose job is to create objects. |
| Simple Factory | A helper class with all the `new` lines. A common idiom, not a formal pattern. |
| Factory Method Pattern | The parent class has the steps; an abstract method lets each child class choose what to create. |
| Abstract Factory Pattern | An interface for creating a whole family of objects that belong together. |
| Creator | In Factory Method: the class with the factory method (`PizzaStore`). |
| Product | The object that a factory creates (`Pizza`). |
| Product family | Objects that must be used together (New York dough, sauce, cheese and clams). |
| Dependency Inversion Principle | Depend on abstractions, not on concrete classes. |

## Take it home

**First, finish the `factory` project** (Steps 3 and 4 above).

**Decorator:** find a class in code you know that keeps growing because people add *extras* to it, such as logging, caching or validation. Write three sentences: what the component is, what one concrete decorator would add, and which class you could stop editing.

**Factory:** find a `switch` or `if`/`else` that creates different objects from a string. Sketch how you would move it into a Simple Factory. Then imagine that different teams need different versions of those objects. Would you use Factory Method or Abstract Factory? Explain why in two sentences.
