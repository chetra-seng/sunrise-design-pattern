# Session 6 — Strategy & Observer

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Complete session 1. This lesson pays off the cliffhanger at the end.
- Have session 1's `Duck.java`, `FlyBehavior.java`, `FlyWithWings.java`, and `FlyNoWay.java` open for reference — you'll extend them here.

**By the end you'll be able to:**
- Name and define the Strategy Pattern, and recognize when you've applied it.
- Extend the SimUDuck design to a second varying behavior (quacking).
- Explain why a shared vocabulary of pattern names is valuable beyond the code itself.
- Distinguish a design pattern from a library or framework.
- Build a Subject that notifies any number of Observers without knowing their concrete types.
- Explain the difference between *pushing* data to observers and letting them *pull* it.

---

## Part 1 — The Strategy Pattern

### The shape you already built

At the end of session 1 you refactored SimUDuck so that flying behavior lives in its own family of interchangeable classes and a `Duck` simply holds whichever one it needs. You got there by asking *"what varies?"* and then encapsulating the answer.

Let's look at the full picture now that quacking is also encapsulated:

![SimUDuck — full design with two encapsulated behavior families](./assets/simuduck-design.png)

The left box is the `Duck` client. It holds two references — `flyBehavior` and `quackBehavior` — both typed as interfaces, so `Duck` has no idea what's behind them. The right side shows two independent "algorithm families": one for flying, one for quacking. Each family can grow without touching the other.

That shape — *a client delegates a family of interchangeable algorithms to separate classes through a common interface* — has a name.

> **Pause.** Before reading on: the last session asked you to jot down what you thought the fix was. Did your prediction match what you built? What surprised you?

---

## The Strategy Pattern, defined

> **The Strategy Pattern** defines a family of algorithms, encapsulates each one, and makes them interchangeable. Strategy lets the algorithm vary independently from clients that use it.

The diagram above — the one you looked at a moment ago — *is* the pattern structure. Look at it again now with this frame: the left box is the **Context** (`Duck`), the two boxes on the right are the **Strategy** families (`FlyBehavior`, `QuackBehavior`), and each concrete implementation is a **ConcreteStrategy**. The arrows show HAS-A (composition) and implements.

Map the parts explicitly onto SimUDuck:

| Generic term | SimUDuck equivalent |
|---|---|
| Context | `Duck` |
| Strategy | `FlyBehavior` / `QuackBehavior` |
| ConcreteStrategyA | `FlyWithWings` / `Quack` |
| ConcreteStrategyB | `FlyNoWay` / `Squeak` |

Notice: `Duck` is not abstract in the pattern sense — it IS the context. The strategy objects are what get swapped.

---

## A second axis: quacking

Session 1 left `quack()` hardcoded on the `Duck` base class (or overridden in subclasses). That's the same smell all over again: fixed in the type hierarchy, not encapsulatable, not swappable. Let's fix it the same way.

### Step 1 — pull quacking out

```java
interface QuackBehavior {
    void quack();
}

class Quack implements QuackBehavior {
    public void quack() { System.out.println("Quack"); }
}

class Squeak implements QuackBehavior {
    public void quack() { System.out.println("Squeak"); }
}

class MuteQuack implements QuackBehavior {
    public void quack() { /* silence */ }
}
```

### Step 2 — wire it into Duck

```java
abstract class Duck {
    protected FlyBehavior   flyBehavior;
    protected QuackBehavior quackBehavior;    // second strategy slot

    public void performFly()   { flyBehavior.fly(); }
    public void performQuack() { quackBehavior.quack(); }

    public void setFlyBehavior(FlyBehavior fb)     { flyBehavior = fb; }
    public void setQuackBehavior(QuackBehavior qb) { quackBehavior = qb; }

    public void swim() { System.out.println("All ducks float, even decoys!"); }
    public abstract void display();
}
```

### Step 3 — concrete ducks select their strategies in the constructor

```java
class MallardDuck extends Duck {
    public MallardDuck() {
        flyBehavior   = new FlyWithWings();
        quackBehavior = new Quack();
    }
    public void display() { System.out.println("I'm a real mallard duck!"); }
}
```

The rubber duck picks `FlyNoWay` + `Squeak`. A decoy duck picks `FlyNoWay` + `MuteQuack`. Adding a new kind of duck — or a new kind of flying or quacking — never touches existing code. It's just a new class.

> **Pause.** How many classes would you need to add to support a remote-controlled duck that flies like a mallard but can be silenced on command? Think about it before reading the runtime-swap demo below.

### Runtime strategy swap

```java
Duck mallard = new MallardDuck();
mallard.performFly();           // FlyWithWings  → "I'm flying with wings!"
mallard.performQuack();         // Quack         → "Quack"

mallard.setQuackBehavior(new MuteQuack());
mallard.performQuack();         // MuteQuack     → (silence)
```

The answer to the Pause above: **zero new classes**. You compose behaviors you already have. That's the payoff of programming to interfaces and favoring composition.

---

## Why a pattern has a name

When someone says "use Strategy here," they communicate in one word:

- There's a varying family of algorithms.
- Each is encapsulated behind an interface.
- The context delegates to whichever one it holds.
- The behavior can be swapped, possibly at runtime.
- The context and its strategies are independently extensible.

You'd need a paragraph to say all that. The name collapses it. That's why pattern vocabularies exist — not as a prestige signal, but as precision shorthand that lets a team reason about design without starting from scratch each time.

---

## What a design pattern actually is

A design pattern is not a library you import and not a framework you build on. It's a **solution template** — a description of a recurring problem and a proven approach to solving it, independent of any language or platform.

Three things a pattern captures:

1. **The context** — which recurring situation it applies to.
2. **The problem** — what specific tension the situation creates.
3. **The solution** — the relationships and responsibilities that resolve it.

What a pattern does *not* give you is finished code. Every application of a pattern looks slightly different because it's always adapted to the specific problem at hand. What's reused is the *experience* embedded in the template, not the implementation.

---

## Exercise — Design your own strategy

You're building a text formatter for a reporting tool. The formatter needs to produce the same data in multiple output formats: plain text, HTML, and Markdown. The format rules vary; the data is the same.

### Step 1 — identify the structure (~10 min)

Without writing any code, answer these questions:

1. What is the **context** (the class that delegates)?
2. What is the **strategy interface** (what method signature does every formatter implement)?
3. Name at least three **concrete strategies**.
4. What does the context hold — and what does it *not* need to know about the strategies?

### Step 2 — sketch the relationships (~10 min)

Draw a rough class diagram (boxes and arrows on paper is fine) showing:
- The context class and its strategy field.
- The strategy interface.
- Two or three concrete strategy classes.
- Which arrows are "HAS-A" (composition) and which are "implements."

You do not need to fill in method bodies. The goal is the *shape*, not the code.

---

## Part 2 — The Observer Pattern

### The problem

Every time your weather station takes a new reading, four different displays need to update: the current conditions display, the stats display, the forecast display, and a mobile alert. If you hardcode all four into `WeatherData.measurementsChanged()`, what happens when a fifth display appears? You open WeatherData and add a line. A sixth? Another line. Now you can't add a display without touching the core sensor code.

```java
// BAD — measurementsChanged hardcodes every display
public void measurementsChanged() {
    float temp     = getTemperature();
    float humidity = getHumidity();
    float pressure = getPressure();

    // Every new display requires opening this class:
    currentConditionsDisplay.update(temp, humidity, pressure);
    statisticsDisplay.update(temp, humidity, pressure);
    forecastDisplay.update(temp, humidity, pressure);
    // ← add new display here? Must modify WeatherData!
}
```

> **Pause.** This violates OCP (from session 3). Which principle does it also violate — and which symptom (rigidity, fragility, immobility) would you feel when a new display type arrives?

---

### The solution — Subject and Observer interfaces

```java
// Subject: anything that notifies observers of state changes
interface Subject {
    void registerObserver(Observer o);
    void removeObserver(Observer o);
    void notifyObservers();
}

// Observer: anything that wants to be notified
interface Observer {
    void update(float temp, float humidity, float pressure);
}

// DisplayElement: optional marker interface for displays
interface DisplayElement {
    void display();
}
```

---

### The Weather Station implementation

```java
public class WeatherData implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private float temperature, humidity, pressure;

    public void registerObserver(Observer o)   { observers.add(o); }
    public void removeObserver(Observer o)     { observers.remove(o); }

    public void notifyObservers() {
        for (Observer o : observers) {
            o.update(temperature, humidity, pressure);
        }
    }

    public void measurementsChanged() {
        notifyObservers();  // ← no display names here at all
    }

    public void setMeasurements(float temp, float humidity, float pressure) {
        this.temperature = temp;
        this.humidity    = humidity;
        this.pressure    = pressure;
        measurementsChanged();
    }
}

// A display that registers itself
public class CurrentConditionsDisplay implements Observer, DisplayElement {
    private float temperature, humidity;
    private Subject weatherData;

    public CurrentConditionsDisplay(Subject weatherData) {
        this.weatherData = weatherData;
        weatherData.registerObserver(this);  // self-registration
    }

    public void update(float temp, float humidity, float pressure) {
        this.temperature = temp;
        this.humidity    = humidity;
        display();
    }

    public void display() {
        System.out.printf("Current conditions: %.1f C and %.1f%% humidity%n",
                temperature, humidity);
    }
}
```

---

### The pattern defined

Now adding a FifthDisplay means: create a class that implements Observer, register it with WeatherData, done. No code in WeatherData changes. This is OCP in action.

![Observer Pattern class diagram](./assets/observer-class-diagram.png)

The conceptual model is a **newspaper subscription**: the weather station (Publisher/Subject) sends out weather data to everyone who subscribed (Observers). Observers join and leave at runtime — the Subject never cares who's on the list.

![Publishers (Subject) push to Subscribers (Observers)](./assets/publishers-subscribers.png)

> **The Observer Pattern** defines a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically.

---

### Loose coupling

Observer achieves **loose coupling**: the Subject and Observers are connected only through the Observer interface. The Subject doesn't know the concrete type of any observer. Observers can be added, removed, or changed without touching the Subject at all. The two sides can vary independently.

> **Pause.** What would happen if the WeatherData class stored a direct reference to `CurrentConditionsDisplay` (typed as the concrete class, not the `Observer` interface)? Name two things that break.

---

### Push vs. pull

Look again at `update(float temp, float humidity, float pressure)`. The Subject **pushes** all three values to every observer, whether the observer wants them or not. `CurrentConditionsDisplay` ignores pressure. And the day the station adds wind speed, the `update` signature changes — and so does every observer.

The alternative is to let observers **pull** what they need. The Subject only says "something changed"; each observer then asks for the values it cares about through getters:

```java
interface Observer {
    void update();                     // no data pushed
}

public class WeatherData implements Subject {
    // ...
    public void notifyObservers() {
        for (Observer o : observers) {
            o.update();
        }
    }
    public float getTemperature() { return temperature; }
    public float getHumidity()    { return humidity; }
    public float getPressure()    { return pressure; }
}

public class CurrentConditionsDisplay implements Observer, DisplayElement {
    private float temperature, humidity;
    private WeatherData weatherData;   // needs the getters, so it holds the concrete type

    public void update() {
        this.temperature = weatherData.getTemperature();   // pull only what we use
        this.humidity    = weatherData.getHumidity();
        display();
    }
    // ...
}
```

| | Push | Pull |
|---|---|---|
| Who decides what data travels | the Subject | each Observer |
| Adding a new measurement | changes `update()` and every observer | adds one getter; existing observers untouched |
| Cost | observers receive data they ignore | observers must know the Subject's getters |

*Head First Design Patterns* ends on the pull version for exactly that second row. The exercise below uses push because it is shorter to write; the last step asks you to convert it.

> **Pause.** With pull, `CurrentConditionsDisplay` holds a `WeatherData`, not a `Subject`. Is that tighter coupling than before? What did you gain in exchange?

---

## Exercise — Build the weather notification system

Open the exercise project (this folder) in IntelliJ. The duck classes are there too (press ▶ next to `main` in `MiniDuckSimulator.java` to check your Part 1 work); this exercise uses the weather classes.

### Step 1 — complete the skeleton (~20 min)

Fill in the `// TODO:` comments in `WeatherData.java` and `CurrentConditionsDisplay.java`, then press ▶ next to `main` in `WeatherStation.java` in IntelliJ.

Expected output:

```
Current conditions: 28.5 C and 65.0% humidity
Current conditions: 27.2 C and 70.4% humidity
Current conditions: 26.0 C and 75.0% humidity
```

### Step 2 — add a second observer (~15 min)

Create `StatisticsDisplay.java`. It implements `Observer` and `DisplayElement`, and keeps the average, highest and lowest temperature it has seen.

In `WeatherStation.main`, follow the `// TODO:` comment: create a `StatisticsDisplay`, push `(25.0f, 80.0f, 1010.0f)` and `(24.0f, 82.0f, 1009.5f)`, remove the display with `removeObserver`, then push `(23.5f, 85.0f, 1009.0f)`. The program should now print five more lines after the first three:

```
Current conditions: 25.0 C and 80.0% humidity
Avg/Max/Min temperature = 25.0/25.0/25.0
Current conditions: 24.0 C and 82.0% humidity
Avg/Max/Min temperature = 24.5/25.0/24.0
Current conditions: 23.5 C and 85.0% humidity
```

The last measurement prints only the current-conditions line, because the statistics display has left.

Count the lines you changed in `WeatherData` to add the new display. It should be **zero**.

### Step 3 — challenge: convert to pull (~15 min)

Change `Observer.update()` to take no arguments, add the three getters to `WeatherData`, and make both displays pull what they need. The output must not change.

The solution for Steps 1 and 2 will be handed out after class.

---

## Recap

- **The Strategy Pattern** encapsulates a family of algorithms behind an interface and lets a context hold and swap them at runtime.
- The three design principles from session 1 are all doing the work here: *encapsulate what varies*, *program to an interface*, *favor composition over inheritance*.
- Strategy is applicable any time a class has a behavior that needs to vary independently of the class itself — payment methods, sorting algorithms, output formats, compression strategies.
- Pattern names are precision shorthand for design vocabulary. A name lets you communicate a solution, not just a symptom.
- **The Observer Pattern** defines a one-to-many dependency so that when one object changes state, all dependents are notified automatically.
- Subject and Observer are loosely coupled: the Subject knows only that its observers implement `Observer`, nothing else.
- Observers can be added and removed at runtime without changing the Subject code.
- **Push** sends the data inside `update(...)`; **pull** sends only the signal and lets each observer fetch what it needs.

## Glossary

| Term | Meaning |
|---|---|
| Strategy Pattern | Encapsulate a family of algorithms and make them interchangeable. |
| Context | The class that holds a strategy reference and delegates to it. |
| Strategy interface | The common interface all concrete strategies implement. |
| Concrete strategy | A specific algorithm that implements the strategy interface. |
| Algorithm family | A group of interchangeable implementations of the same behavior. |
| Observer Pattern | One-to-many dependency: when Subject changes, all Observers are notified. |
| Subject | The object that holds state and notifies observers when it changes. |
| Observer | Any object that wants to be notified when the Subject changes. |
| Loose coupling | Two objects interact through a minimal interface; neither depends on the other's concrete type. |
| Push model | The Subject sends the data to Observers as arguments of `update(...)`. |
| Pull model | The Subject only signals a change with `update()`; each Observer calls the Subject's getters for what it needs. |

## Take it home

Find a `switch` statement or a long `if-else` chain in code you know that dispatches on some type or mode to do different processing. Write three sentences: what the context is, what the algorithm family is, and why you'd reach for Strategy there.

Observer: find a UI framework or event system you've used (e.g., Android's `setOnClickListener`, React's `useState`, Java's `EventListener`). Write two sentences: what is the Subject, and what is the Observer?
