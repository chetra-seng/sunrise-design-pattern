---
layout: section
---

# 6. Strategy & Observer

---
layout: default
---

# Learning Objectives

After this session you should be able to:

<v-click>

- **Name** the Strategy Pattern and give its formal definition

</v-click>
<v-click>

- **Extend** the SimUDuck design to a second varying behavior (quacking)

</v-click>
<v-click>

- **Explain** why shared pattern vocabulary matters beyond the code

</v-click>
<v-click>

- **Recognize** Strategy in the wild: payment methods, sorting, formatters

</v-click>

---
layout: statement
---

# "That shape has a name."

---
layout: default
---

# The Shape You Already Built

<img :src="'/simuduck-design.png'" style="max-height: 400px; margin: 0 auto; display: block;" />

`Duck` delegates to two strategy slots — `flyBehavior` and `quackBehavior` — both typed as interfaces.

---
layout: default
---

# The Strategy Pattern, Defined

> **The Strategy Pattern** defines a family of algorithms, encapsulates each one, and makes them interchangeable. Strategy lets the algorithm vary independently from clients that use it.

<v-click>

| Generic term | SimUDuck equivalent |
|---|---|
| Context | `Duck` |
| Strategy | `FlyBehavior` / `QuackBehavior` |
| ConcreteStrategyA | `FlyWithWings` / `Quack` |
| ConcreteStrategyB | `FlyNoWay` / `Squeak` |

</v-click>

---
layout: default
---

# A Second Axis: Quacking

```java
interface QuackBehavior { void quack(); }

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

<v-click>

The `Duck` base class now holds **two** strategy slots:

```java
protected FlyBehavior   flyBehavior;
protected QuackBehavior quackBehavior;
```

</v-click>

---
layout: default
---

# Runtime Strategy Swap

```java
Duck mallard = new MallardDuck();
mallard.performFly();            // "I'm flying with wings!"
mallard.performQuack();          // "Quack"

mallard.setQuackBehavior(new MuteQuack());
mallard.performQuack();          // (silence)
```

<v-click>

Adding a remote-controlled duck that can be silenced on command:

- **Zero new classes** — compose behaviors you already have.
- **Zero edits** to `Duck`, `MallardDuck`, or any existing class.

</v-click>

---
layout: default
---

# Why a Pattern Has a Name

When you say **"Strategy"**, you communicate in one word:

<v-click>

- A varying family of algorithms exists
- Each is encapsulated behind an interface
- The context delegates to whichever it holds
- Behavior can be swapped at runtime
- Context and strategies are independently extensible

</v-click>

<v-click>

> You'd need a paragraph to say all that. The name collapses it.

</v-click>

---
layout: two-cols
---

# What a Pattern IS

- A solution template for a recurring problem
- Language- and platform-independent
- Captures context, problem, and solution shape
- Reuses **experience**, not code

::right::

# What a Pattern IS NOT

- A library you import
- A framework you build on
- Finished code
- A guarantee — every application looks different

---
layout: section
---

# Homework
## Refactor the Sales Report

---
layout: default
---

# The Sales Report

Open the **`strategy`** folder in IntelliJ and follow its `README.md`. One `ReportPrinter` knows every format. **Change the design, not the output.**

**Step 1 (~5 min)** — press ▶ next to `main` in `Main.java`. Then change `"HTML"` to `"HTLM"`. What happens? Change it back.

**Step 2 (~20 min)** — README Steps 1 to 5: refactor to Strategy. The test stays green.

**Step 3 (~10 min)** — README Step 6: add a CSV format. **You may not open `ReportPrinter.java`.**

How many lines of `ReportPrinter` did you change to add CSV? It should be **zero**.

---
layout: default
class: text-sm
---

# Recap

- **Strategy Pattern**: encapsulate a family of algorithms behind an interface and let the context hold and swap them.

- The three principles from session 1 are all at work: *encapsulate what varies*, *program to an interface*, *favor composition over inheritance*.

- Strategy applies whenever a class has a behavior that needs to vary independently of the class itself.

- Pattern names are **precision shorthand** — one word replaces a paragraph of design explanation.

---
layout: section
---

# Part 2 — The Observer Pattern

---
layout: default
---

# Learning Objectives

After this session you should be able to:

<v-click>

- Name the Observer Pattern's two roles and give its formal definition

</v-click>
<v-click>

- Explain **loose coupling** and why it makes systems easier to extend

</v-click>
<v-click>

- Build an observer system from the interfaces up, and tell **push** from **pull**

</v-click>
<v-click>

- Register and remove observers at runtime without touching the subject

</v-click>

---
layout: default
---

# The Story — We Got a Job

**Weather-O-Rama** sells weather stations. They hire us to show the weather on screens.

<img :src="'/weather-overview.png'" style="max-height: 300px; margin: 0 auto; display: block;" />

Left side: already done by them. **Right side, the screens: our job.**

---
layout: default
---

# What They Give Us — `WeatherData`

<img :src="'/weather-data-given.png'" style="max-height: 340px; margin: 0 auto; display: block;" />

`measurementsChanged()` is **called for us** every time there are new numbers. It's empty. We fill it in.

---
layout: default
---

# What We Have to Build

<img :src="'/weather-displays.png'" style="max-height: 300px; margin: 0 auto; display: block;" />

Three screens now. Later, **other developers** will plug in screens nobody has thought of yet.

---
layout: default
---

# What Must Happen on Each Reading

| | Reading 1 | Reading 2 |
|---|---|---|
| **New numbers** | 28.5 C, 65.0%, 1013.1 | 27.2 C, 70.4%, 1012.5 |
| Current conditions | 28.5 C and 65.0% | 27.2 C and 70.4% |
| Statistics | avg 28.5, max 28.5, min 28.5 | avg 27.85, max 28.5, min 27.2 |
| Forecast | nothing to compare yet | pressure is falling: maybe rain |

<v-click>

**One** thing changes. **Many** screens react, each in its own way.

How does `WeatherData` tell the screens?

</v-click>

---
layout: default
---

# First Attempt — Call Every Screen

```java
public class WeatherData {
    private CurrentConditionsDisplay currentConditionsDisplay = new CurrentConditionsDisplay();
    private StatisticsDisplay        statisticsDisplay        = new StatisticsDisplay();
    private ForecastDisplay          forecastDisplay          = new ForecastDisplay();

    public void measurementsChanged() {          // called for us
        float temp     = getTemperature();
        float humidity = getHumidity();
        float pressure = getPressure();

        currentConditionsDisplay.update(temp, humidity, pressure);
        statisticsDisplay.update(temp, humidity, pressure);
        forecastDisplay.update(temp, humidity, pressure);
    }
}
```

<v-click>

**It works!** The customer is happy. We go home.

</v-click>

---
layout: default
---

# Monday — "Please Add a Heat Index Screen"

We write a new class, `HeatIndexDisplay`. Fine. But we must **also** edit `WeatherData`, twice:

```java
private HeatIndexDisplay heatIndexDisplay = new HeatIndexDisplay();   // edit 1
// ...
heatIndexDisplay.update(temp, humidity, pressure);                    // edit 2
```

<v-click>

- `WeatherData` is about **measuring weather**. Why does it change for a new **screen**?
- One mistake here can break the three screens that already work.

</v-click>

---
layout: default
---

# Then the Phone Rings Again

**Wednesday:** "Users want to turn the forecast **off** while the app is running."

<v-click>

→ Not with this code. The calls are fixed. Stop, edit, build again.

</v-click>

**Friday:** "Another company made its own screen. Can they plug it in?"

<v-click>

→ Only if **we** add their class to **our** `WeatherData`. Again for every company.

</v-click>

---
layout: default
---

# What Went Wrong?

<img :src="'/weather-hardcoded.png'" style="max-height: 340px; margin: 0 auto; display: block;" />

`WeatherData` knows every screen's **name**, knows **how many** there are, and **creates** them.

---
layout: default
---

# Pause — Discuss

> This breaks Open-Closed: we must edit old code to add something new. Which other SOLID principle does it break?

---
layout: statement
---

# How can `WeatherData` tell all the screens without knowing which screens exist?

---
layout: default
---

# You Already Know the Answer — Newspapers

1. A publisher prints a newspaper.
2. You **subscribe**. Every new paper comes to you.
3. You **unsubscribe**. The papers stop.
4. Other people join and leave all the time. The publisher keeps printing.

<v-click>

The publisher doesn't know **who** you are or **why** you want the paper.  
It only has **a list**, and sends the paper to everyone on it.

</v-click>

---
layout: default
---

# Subject and Observers

Publisher = **Subject**. Subscribers = **Observers**. Duck is not on the list, so Duck gets nothing.

<img :src="'/publishers-subscribers.png'" style="max-height: 370px; margin: 0 auto; display: block;" />

---
layout: two-cols
---

# Duck Joins

**1.** Duck asks to join

`registerObserver(duck)`

<img :src="'/observer-day-1-duck-asks.png'" style="max-height: 200px;" />

::right::

# &nbsp;

**2.** Duck is on the list now

Nothing is sent yet. Duck waits.

<img :src="'/observer-day-2-duck-joins.png'" style="max-height: 200px;" />

---
layout: two-cols
---

# The Number Changes

**3.** The number is now 8. Everyone is told

`notifyObservers()` → `update(8)`

<img :src="'/observer-day-3-everyone-notified.png'" style="max-height: 250px;" />

::right::

# &nbsp;

**4.** Mouse asks to leave

`removeObserver(mouse)`

<img :src="'/observer-day-4-mouse-asks.png'" style="max-height: 250px;" />

---
layout: two-cols
---

# Mouse Is Gone

**5.** Mouse is off the list

&nbsp;

<img :src="'/observer-day-5-mouse-leaves.png'" style="max-height: 250px;" />

::right::

# &nbsp;

**6.** The number is now 14

Dog, Duck and Cat get it. Mouse doesn't.

<img :src="'/observer-day-6-without-mouse.png'" style="max-height: 250px;" />

---
layout: default
---

# Same Story, Different Names

| Newspaper | The pattern | Weather station |
|---|---|---|
| Publisher | Subject | `WeatherData` |
| Subscriber | Observer | each screen |
| List of addresses | list of observers | `List<Observer>` |
| Subscribe | `registerObserver(...)` | a screen joins |
| Unsubscribe | `removeObserver(...)` | a screen leaves |
| Send the new paper | `notifyObservers()` → `update(...)` | screens get the new numbers |

---
layout: default
---

# Pause — Discuss

> The publisher needs an address for every subscriber, or it can't deliver. What does `WeatherData` need every screen to have, so it can tell all of them in the same way?

---
layout: default
---

# The Observer Solution

```java
interface Subject {
    void registerObserver(Observer o);
    void removeObserver(Observer o);
    void notifyObservers();
}

interface Observer {
    void update(float temp, float humidity, float pressure);
}
```

WeatherData implements Subject. Every display implements Observer. No display name appears in WeatherData.

---
layout: image
image: /observer-class-diagram.png
backgroundSize: contain
---

---
layout: image
image: /weather-station-classes.png
backgroundSize: contain
---

---
layout: default
---

# Follow One Reading

`main` plays the weather box: `weatherData.setMeasurements(28.5f, 65.0f, 1013.1f)`

1. `WeatherData` saves the numbers and calls `measurementsChanged()`
2. `measurementsChanged()` calls `notifyObservers()`
3. `notifyObservers()` calls `update(28.5, 65.0, 1013.1)` on everyone in the list
4. `CurrentConditionsDisplay` saves what it needs and calls its own `display()`
5. The screen shows `Current conditions: 28.5 C and 65.0% humidity`

<v-click>

`WeatherData` stops caring after step 3. The rest is the screen's business.

</v-click>

---
layout: default
---

# Loose Coupling

Observer achieves **loose coupling**: Subject and Observers are connected only through the `Observer` interface.

- The Subject doesn't know the concrete type of any observer.
- Observers can be added, removed, or replaced without touching the Subject.
- The two sides can vary independently.

<v-click>

**Compare:** if `WeatherData` held a direct reference to `CurrentConditionsDisplay` (concrete type), you couldn't reuse or replace that display without changing `WeatherData`. That's tight coupling.

</v-click>

---
layout: default
---

# The Observer Pattern, Defined

> **The Observer Pattern** defines a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically.

---
layout: default
---

# Four Roles

| Role | Responsibility |
|---|---|
| `Subject` (interface) | Register, remove, notify observers |
| `ConcreteSubject` | Holds state; calls `notifyObservers()` on change |
| `Observer` (interface) | One method — `update()` |
| `ConcreteObserver` | Reacts to notification; may pull more from subject |

<v-click>

`ConcreteSubject` only knows the `Observer` interface.  
That's loose coupling.

</v-click>

---
layout: two-cols
---

# Tightly Coupled

```java
currentConditionsDisplay.update(...)
statisticsDisplay.update(...)
forecastDisplay.update(...)
```

`WeatherData` knows:
- the concrete class names
- the number of displays
- the order they're called

Change any of these → open `WeatherData`.

::right::

# Loosely Coupled

```java
for (Observer o : observers) {
    o.update(temp, humidity, pressure);
}
```

`WeatherData` knows:
- there is an `Observer` interface

That's it.

---
layout: default
---

# The Interfaces

```java
public interface Subject {
    void registerObserver(Observer o);
    void removeObserver(Observer o);
    void notifyObservers();
}

public interface Observer {
    void update(float temperature, float humidity, float pressure);
}

public interface DisplayElement {
    void display();
}
```

Three interfaces. Three concerns. Each one small enough to fit on a card.

---
layout: default
---

# WeatherData — ConcreteSubject

```java
public class WeatherData implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private float temperature, humidity, pressure;

    public void registerObserver(Observer o) { observers.add(o); }
    public void removeObserver(Observer o)   { observers.remove(o); }

    public void notifyObservers() {
        for (Observer o : observers) {
            o.update(temperature, humidity, pressure);
        }
    }

    public void setMeasurements(float t, float h, float p) {
        this.temperature = t; this.humidity = h; this.pressure = p;
        notifyObservers();
    }
}
```

---
layout: default
---

# CurrentConditionsDisplay — ConcreteObserver

```java
public class CurrentConditionsDisplay implements Observer, DisplayElement {
    private float temperature, humidity;

    public CurrentConditionsDisplay(Subject weatherData) {
        weatherData.registerObserver(this);   // self-registers
    }

    public void update(float t, float h, float p) {
        this.temperature = t; this.humidity = h;
        display();
    }

    public void display() {
        System.out.printf("Current conditions: %.1f C and %.1f%% humidity%n",
                          temperature, humidity);
    }
}
```

<v-click>

Adding a new display type = **one new class, zero changes** to `WeatherData`.

</v-click>

---
layout: default
---

# Runtime Add / Remove

```java
WeatherData weatherData = new WeatherData();
CurrentConditionsDisplay current = new CurrentConditionsDisplay(weatherData);

weatherData.setMeasurements(28.5f, 65.0f, 1013.1f);
// → "Current conditions: 28.5 C and 65.0% humidity"

weatherData.removeObserver(current);
weatherData.setMeasurements(25.0f, 80.0f, 1010.0f);
// → (nothing — current is no longer subscribed)
```

---
layout: default
---

# Push — What We Have Now

The newspaper is **delivered to your door**. The numbers travel inside the call:

```java
o.update(temperature, humidity, pressure);
```

<v-click>

The phone rings again: **"Our new box also measures wind speed."**

```java
void update(float temp, float humidity, float pressure, float windSpeed);
```

**Every** screen must change, even the ones that don't care about wind.

</v-click>

---
layout: default
---

# Pull — Tell Them, Let Them Ask

You get a message, "the new paper is out", and **pick up the pages you want**.

```java
// WeatherData: only says "something changed"
for (Observer o : observers) {
    o.update();                                        // empty brackets
}
public float getTemperature() { return temperature; }  // and a getter for each number
```

```java
// CurrentConditionsDisplay: asks for what it needs
public void update() {
    this.temperature = weatherData.getTemperature();   // pull
    this.humidity    = weatherData.getHumidity();      // pull
    display();
}
```

<v-click>

Wind speed? Add `getWindSpeed()`. The other screens **don't change**.

</v-click>

---
layout: default
---

# Push or Pull? Look at the Brackets

| Code | Style | Why |
|---|---|---|
| `o.update(temperature, humidity, pressure)` | Push | the data travels with the call |
| `o.update()`, then the screen calls `getTemperature()` | Pull | the screen asks for it |
| `WeatherData` calls its **own** `getTemperature()`, then `update(temp, ...)` | Push | the screen didn't ask |

<v-click>

In both, `WeatherData` speaks **first**. A screen that checks every second without being told is **polling**, not Observer.

</v-click>

---
layout: default
---

# Push vs. Pull — The Trade-off

| | Push | Pull |
|---|---|---|
| Who decides what data travels | the Subject | each Observer |
| Add a new measurement | change `update()` and **every** observer | add one getter |
| Cost | observers get data they ignore | observers must know the Subject's getters |

---
layout: section
---

# Exercise
## Refactor the Weather Station

---
layout: default
---

# The Weather Station

Open the **`observer`** folder in IntelliJ and follow its `README.md`. It starts from our first attempt. **Change the design, not the output.**

**Step 1 (~4 min)** — press ▶ next to `main` in `WeatherStation.java`. Users want to turn the *statistics* off too. What must you change in `WeatherData`?

**Step 2 (~18 min)** — README Steps 1 to 4: refactor to Observer. The test is green again at the end.

**Step 3 (~8 min)** — README Step 5: add `HeatIndexDisplay`. **You may not open `WeatherData.java`.**

How many lines of `WeatherData` did you change for the new screen? It should be **zero**.

**Challenge (homework)** — README part 6: change push to pull.

---
layout: default
class: text-sm
---

# Recap

- **Observer Pattern**: one-to-many notification. Subject notifies all registered observers when state changes.

- **Loose coupling**: subject and observers can change independently. Adding a new observer type costs one new class and zero changes to the subject.

- Observers can be added and removed **at runtime** — no recompile, no edits to existing classes.

- The three principles from session 1 are all present: *encapsulate what varies* (update logic lives in each observer), *program to an interface* (subject talks only to `Observer`), *favor composition* (observers held in a list, not hardcoded).
