# 6. Strategy & Observer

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

## Exercise — Refactor the sales report (homework, ~35 min)

Unzip `session-06-strategy-and-observer.zip`. In IntelliJ, choose **File → Open…** and open the **`strategy`** folder. Follow the `README.md` inside it; this is a summary.

A coffee shop prints its sales report as plain text, HTML or Markdown. One class, `ReportPrinter`, knows all three formats in a long `if`/`else`. It works. Your job is to refactor it to the Strategy Pattern **without changing what it prints**. A test, `OutputTest`, checks that for you.

### Step 1 — see the problem (~5 min)

Press ▶ next to `main` in `Main.java`. You see the same report three times. This is the first one:

```
----- page start -----
Coffee Shop Sales
Coffee: $120
Tea: $45
Cake: $60
Total: $225
----- page end -----
```

Then change `"HTML"` to `"HTLM"` in `Main` and run it again. Java doesn't complain, and one page is empty. Change it back.

### Step 2 — refactor (~20 min)

README Steps 1 to 5. Create the `ReportFormat` interface, then `PlainTextFormat`, `HtmlFormat` and `MarkdownFormat`. Then `ReportPrinter` holds a `ReportFormat`, the same way `Duck` holds a `FlyBehavior`. Run the test after every step. The output must stay the same.

### Step 3 — prove it was worth it (~10 min)

README Step 6. Add a CSV format, with one rule: **you may not open `ReportPrinter.java`**.

Count the lines you changed in `ReportPrinter` to add CSV. It should be **zero**.

---

## Part 2 — The Observer Pattern

### The story: we got a job

A company called **Weather-O-Rama** hires us. They sell weather stations: a box with sensors that measures the weather. They want an app that shows those measurements on screens.

![Sensors feed the Weather Station; the WeatherData object pulls data from it; we build the display](./assets/weather-overview.png)

Read the picture from left to right:

| Part | What it is | Who makes it |
|---|---|---|
| Sensors + Weather Station | The real box outside. It measures temperature, humidity and air pressure. | Weather-O-Rama. Already done. |
| `WeatherData` | A Java object. It gets the numbers from the box. | Weather-O-Rama. Already done, but with one empty method for us. |
| Displays | The screens people look at. | **Us.** |

So our job is the right-hand side: **when `WeatherData` gets new numbers, the screens must show them.**

### What they give us

Weather-O-Rama sends us their `WeatherData` class:

![The WeatherData class: three getters, and measurementsChanged() with an empty body](./assets/weather-data-given.png)

Two things to notice:

- `getTemperature()`, `getHumidity()` and `getPressure()` return the newest numbers. How they get them from the box is not our problem.
- `measurementsChanged()` is **called for us** every time there are new numbers. We don't call it. It's empty, with a comment: *"Your code goes here"*.

### What we have to build

Three screens now, and more later:

![Current Conditions, Weather Stats and Forecast displays, plus a question mark for future displays](./assets/weather-displays.png)

1. **Current conditions**: the temperature and humidity right now.
2. **Statistics**: the average, highest and lowest temperature so far.
3. **Forecast**: a simple guess, from whether the air pressure is going up or down.
4. **The question mark**: Weather-O-Rama wants *other* developers to make new screens and plug them in. Nobody knows yet what those screens will be.

Keep number 4 in mind. It's the one that causes the trouble.

### One reading, from sensor to screen

Before any design, let's be clear about what must *happen*. The box measures the weather twice:

| | New numbers | Current conditions shows | Statistics shows | Forecast shows |
|---|---|---|---|---|
| Reading 1 | 28.5 C, 65.0%, 1013.1 | 28.5 C and 65.0% | average 28.5, max 28.5, min 28.5 | nothing to compare yet |
| Reading 2 | 27.2 C, 70.4%, 1012.5 | 27.2 C and 70.4% | average 27.85, max 28.5, min 27.2 | pressure is falling: maybe rain |

**One** thing changes (the numbers). **Many** screens must react, each in its own way. That's the whole problem. The rest of this lesson is about how `WeatherData` tells the screens.

### First attempt: call every screen

The empty method says "your code goes here", so we do the obvious thing. We create the three screens and call each one:

```java
public class WeatherData {
    private CurrentConditionsDisplay currentConditionsDisplay = new CurrentConditionsDisplay();
    private StatisticsDisplay        statisticsDisplay        = new StatisticsDisplay();
    private ForecastDisplay          forecastDisplay          = new ForecastDisplay();

    // called for us every time there are new numbers
    public void measurementsChanged() {
        float temp     = getTemperature();
        float humidity = getHumidity();
        float pressure = getPressure();

        currentConditionsDisplay.update(temp, humidity, pressure);
        statisticsDisplay.update(temp, humidity, pressure);
        forecastDisplay.update(temp, humidity, pressure);
    }

    // getTemperature(), getHumidity(), getPressure() ... given by Weather-O-Rama
}
```

**This works.** All three screens show the right numbers. The customer is happy, and we go home.

### Then the phone rings

**Monday. "Please add a heat index screen."** (Heat index = how hot it *feels*.) We write a new class, `HeatIndexDisplay`. Fine. But we also have to open `WeatherData` and change it in two places:

```java
private HeatIndexDisplay heatIndexDisplay = new HeatIndexDisplay();   // edit 1: a new field
// ...
heatIndexDisplay.update(temp, humidity, pressure);                    // edit 2: a new call
```

`WeatherData` is about *measuring weather*. Why does it change when somebody wants a new *screen*? And if we make a mistake here, the three screens that already worked can stop working.

**Wednesday. "Users want to turn the forecast off while the app is running."** Not with this code. The three calls are fixed. To remove one, we must stop the app, edit `WeatherData` and build it again.

**Friday. "Another company made its own screen. Can they plug it in?"** Only if *we* add their class to *our* `WeatherData` and send everyone a new version. We have to do that again for every company.

| Day | Request | What goes wrong | Symptom (session 1) |
|---|---|---|---|
| Monday | Add a screen | Must edit `WeatherData` every time, and may break the screens that work | Rigidity, fragility |
| Wednesday | Turn a screen off while running | The calls are fixed; we must edit and build again | Rigidity |
| Friday | Let other people add screens | `WeatherData` can't be used without knowing every screen | Immobility |

### What went wrong

The code did work. The problem is what `WeatherData` **knows**:

![The three hardcoded update() calls, with the book's notes on what is wrong](./assets/weather-hardcoded.png)

It knows the **name** of each screen, **how many** there are, and it **creates** them. So every change to the screens becomes a change to `WeatherData`. Ask the session 1 question, *"what varies?"* Here it's **the list of screens**. And that's exactly the part we wrote into the code.

> **Pause.** This breaks Open-Closed (from session 3): we must edit old code to add something new. Which other SOLID principle does it break?

So we need something that sounds impossible: **`WeatherData` must tell all the screens, without knowing which screens exist.** How?

---

### An idea from newspapers

You already know something that works this way. Think of a newspaper:

1. A publisher prints a newspaper.
2. You **subscribe**. Now every new paper comes to you.
3. You **unsubscribe**. The papers stop coming.
4. Other people subscribe and unsubscribe all the time. The publisher keeps printing.

The publisher doesn't know if you're a teacher, a hotel or an airline. It doesn't know why you want the paper. It only has **a list of addresses**, and it sends the paper to everyone on the list.

Notice who does the work: **you** ask to join. The publisher doesn't come looking for you.

### A day in the life of an observer

In the pattern, the publisher is called the **Subject**, and the subscribers are called **Observers**. Let's watch them for one day. The Subject holds one number. Dog, Cat and Mouse are on its list. Duck is not.

![The Subject sends 2 to Dog, Cat and Mouse; Duck is not an observer and gets nothing](./assets/publishers-subscribers.png)

**1. Duck asks to join.** In code: `subject.registerObserver(duck)`

![Duck says "register/subscribe me" to the Subject](./assets/observer-day-1-duck-asks.png)

**2. Duck is on the list now.** Nothing is sent yet. Duck waits for the next change.

![Duck is now inside the group of observers](./assets/observer-day-2-duck-joins.png)

**3. The number changes to 8.** The Subject tells everyone on the list, so Duck gets it too. In code: `notifyObservers()` calls `update(8)` on each one.

![The Subject sends 8 to Dog, Duck, Cat and Mouse](./assets/observer-day-3-everyone-notified.png)

**4. Mouse asks to leave.** In code: `subject.removeObserver(mouse)`

![Mouse says "remove/unsubscribe me" to the Subject](./assets/observer-day-4-mouse-asks.png)

**5. Mouse is off the list.**

![Mouse is outside the group of observers](./assets/observer-day-5-mouse-leaves.png)

**6. The number changes to 14.** Dog, Duck and Cat get it. Mouse gets nothing.

![The Subject sends 14 to Dog, Duck and Cat, but not to Mouse](./assets/observer-day-6-without-mouse.png)

Duck joined and Mouse left, and **the Subject's code never changed**. Only its list changed.

### Back to the weather station

It's the same story with different names:

| Newspaper | The pattern | Weather station |
|---|---|---|
| Publisher | Subject | `WeatherData` |
| Subscriber | Observer | each screen |
| List of addresses | list of observers | `List<Observer> observers` |
| Subscribe | `registerObserver(...)` | a screen joins |
| Unsubscribe | `removeObserver(...)` | a screen leaves |
| Send the new paper | `notifyObservers()` calls `update(...)` | the screens get the new numbers |

And the three phone calls?

- **Monday, a new screen:** write the new class and let it subscribe. `WeatherData` doesn't change.
- **Wednesday, turn one off:** call `removeObserver(...)` while the app runs.
- **Friday, another company's screen:** it subscribes like any other. We don't need to know about it.

> **Pause.** The publisher needs an address for every subscriber, or it can't deliver. What does `WeatherData` need every screen to have, so it can "deliver" the new numbers to all of them in the same way?

---

### The solution — Subject and Observer interfaces

The answer to the Pause: every screen needs **the same method**, `update(...)`. A promise that a class has a certain method is an **interface**. So we need one for the screens, and one for the thing they subscribe to:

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

Here are all the classes together. Compare it with the first attempt: `Subject` has one arrow to `Observer`, and `WeatherData` has no arrow to any screen.

![The weather station: WeatherData implements Subject; the displays implement Observer and DisplayElement](./assets/weather-station-classes.png)

### Follow one reading through the code

We have no real weather box in class, so `main` plays the box: it calls `setMeasurements(...)` with new numbers. Here is everything that happens after `weatherData.setMeasurements(28.5f, 65.0f, 1013.1f)`:

1. `WeatherData` saves the three numbers and calls `measurementsChanged()`.
2. `measurementsChanged()` calls `notifyObservers()`.
3. `notifyObservers()` goes through the list and calls `update(28.5, 65.0, 1013.1)` on each observer.
4. `CurrentConditionsDisplay.update(...)` saves the temperature and humidity, and calls its own `display()`.
5. `display()` prints `Current conditions: 28.5 C and 65.0% humidity`.

`WeatherData` stops caring after step 3. What a screen does with the numbers is the screen's business.

---

### The pattern defined

Adding the heat index screen now means: create a class that implements `Observer`, register it with `WeatherData`, done. No code in `WeatherData` changes. This is Open-Closed in action.

![Observer Pattern class diagram](./assets/observer-class-diagram.png)

Now the formal definition should be easy to read. "One-to-many" means one `WeatherData` and many screens:

> **The Observer Pattern** defines a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically.

---

### Loose coupling

Observer achieves **loose coupling**: the Subject and Observers are connected only through the Observer interface. The Subject doesn't know the concrete type of any observer. Observers can be added, removed, or changed without touching the Subject at all. The two sides can vary independently.

> **Pause.** What would happen if the WeatherData class stored a direct reference to `CurrentConditionsDisplay` (typed as the concrete class, not the `Observer` interface)? Name two things that break.

---

### Push vs. pull

There are two ways to get the numbers from `WeatherData` to the screens. Both are the Observer Pattern. Only the delivery is different.

- **Push:** the newspaper is delivered to your door.
- **Pull:** you get a message, "the new paper is out", and you go and pick up the pages you want.

#### Push: what we have now

`WeatherData` sends all the numbers inside the call:

```java
o.update(temperature, humidity, pressure);
```

This works. But every screen gets all three numbers, even if it doesn't want them. `CurrentConditionsDisplay` never uses the pressure.

Then the phone rings again: **"Our new weather box also measures wind speed."** With push, the wind speed has to travel inside `update(...)` too:

```java
void update(float temp, float humidity, float pressure, float windSpeed);
```

Now **every** screen must change, because they all implement `update(...)`. Even the screens that don't care about wind.

#### Pull: the example

With pull, `WeatherData` only says "something changed". It sends no numbers. There are three small changes.

**1. The interface: `update()` has empty brackets.**

```java
public interface Observer {
    void update();
}
```

**2. `WeatherData`: call the empty `update()`, and offer getters.** The rest of the class stays the same.

```java
    public void notifyObservers() {
        for (Observer o : observers) {
            o.update();                    // "something changed", and nothing else
        }
    }

    public float getTemperature() { return temperature; }
    public float getHumidity()    { return humidity; }
    public float getPressure()    { return pressure; }
```

**3. The screen: ask for the numbers it needs.**

```java
public class CurrentConditionsDisplay implements Observer, DisplayElement {
    private float temperature, humidity;
    private WeatherData weatherData;       // was Subject, but Subject has no getters

    public CurrentConditionsDisplay(WeatherData weatherData) {
        this.weatherData = weatherData;
        weatherData.registerObserver(this);
    }

    public void update() {
        this.temperature = weatherData.getTemperature();   // pull
        this.humidity    = weatherData.getHumidity();      // pull; pressure is not needed, so don't ask
        display();
    }

    public void display() {
        System.out.printf("Current conditions: %.1f C and %.1f%% humidity%n",
                temperature, humidity);
    }
}
```

Follow one reading again, `weatherData.setMeasurements(28.5f, 65.0f, 1013.1f)`:

1. `WeatherData` saves the three numbers.
2. It calls `update()` on every screen on the list. No numbers are sent.
3. `CurrentConditionsDisplay` asks: `getTemperature()` gives 28.5, and `getHumidity()` gives 65.0.
4. It prints `Current conditions: 28.5 C and 65.0% humidity`. The output is the same as with push.

And wind speed? Add `getWindSpeed()` to `WeatherData`. A screen that wants it calls it. **The other screens don't change.**

#### Two things that are easy to mix up

- **The first attempt used getters too. Was that pull?** No. There, `WeatherData` read its *own* numbers and then pushed them to the screens. It's pull only when the **screen** calls the getter. Quick test: look at the brackets of `update(...)`. Data inside means push. Empty means pull.
- **Pull doesn't mean the screen keeps checking.** `WeatherData` still speaks first, by calling `update()`. A screen that asks "anything new?" every second, without being told, is *polling*, and that isn't the Observer Pattern.

#### Which one?

| | Push | Pull |
|---|---|---|
| Who decides what data travels | the Subject | each Observer |
| Adding a new measurement | changes `update()` and every observer | adds one getter; existing observers untouched |
| Cost | observers receive data they ignore | observers must know the Subject's getters |

*Head First Design Patterns* ends on the pull version for exactly that second row. The exercise below uses push, because the screens already have an `update(...)` with three numbers. The challenge at the end asks you to change it to pull.

> **Pause.** With pull, `CurrentConditionsDisplay` holds a `WeatherData`, not a `Subject`. Is that tighter coupling than before? What did you gain in exchange?

---

## Exercise — Refactor the weather station

In IntelliJ, choose **File → Open…** and open the **`observer`** folder. Follow the `README.md` inside it; this is a summary.

The program starts with our first attempt: `WeatherData` creates three screens and calls each one. It also has an on/off switch for the forecast, written into `WeatherData` by hand. It works. Your job is to refactor it to the Observer Pattern **without changing what it prints**. A test, `OutputTest`, checks that for you.

### Step 1 — see the problem (~4 min)

Press ▶ next to `main` in `WeatherStation.java`. You see five readings. After the third one, the user turns the forecast off:

```
Current conditions: 28.5 C and 65.0% humidity
Avg/Max/Min temperature = 28.5/28.5/28.5
Forecast: nothing to compare yet
Current conditions: 27.2 C and 70.4% humidity
Avg/Max/Min temperature = 27.9/28.5/27.2
Forecast: pressure is falling, maybe rain
Current conditions: 26.0 C and 75.0% humidity
Avg/Max/Min temperature = 27.2/28.5/26.0
Forecast: pressure is rising, better weather
Current conditions: 25.0 C and 80.0% humidity
Avg/Max/Min temperature = 26.7/28.5/25.0
Current conditions: 24.0 C and 82.0% humidity
Avg/Max/Min temperature = 26.1/28.5/24.0
```

Then read `measurementsChanged()` in `WeatherData.java`. Now users want to turn the *statistics* off too. What must you change in `WeatherData`?

### Step 2 — refactor (~18 min)

README Steps 1 to 4. Create `Observer` and `Subject`, make the three screens observers, and give `WeatherData` a list. Then let the screens subscribe themselves, and delete their names from `WeatherData`. Run the test after every step. The code has errors until all four parts of Step 4 are done. That's expected. At the end, the output must be the same.

### Step 3 — prove it was worth it (~8 min)

README Step 5: Monday's phone call. Add `HeatIndexDisplay`, with one rule: **you may not open `WeatherData.java`**.

Count the lines you changed in `WeatherData` to add the new screen. It should be **zero**.

### Step 4 — challenge: from push to pull (homework, ~15 min)

README part 6. `Observer.update()` takes no arguments, and each screen asks `WeatherData` for the numbers it needs. The getters are already there. The output must not change.

The solutions for both projects will be handed out after class.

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
