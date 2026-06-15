---
layout: section
---

# Session 7 — The Observer Pattern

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

- Build a pull-based observer system from the interfaces up

</v-click>
<v-click>

- Register and remove observers at runtime without touching the subject

</v-click>

---
layout: default
---

# The Problem: Weather Station

`WeatherData` reads temperature, humidity, and pressure. Multiple displays need to update when measurements change. More displays will be added later.

```java
public void measurementsChanged() {
    float temp     = getTemperature();
    float humidity = getHumidity();
    float pressure = getPressure();

    currentConditionsDisplay.update(temp, humidity, pressure);
    statisticsDisplay.update(temp, humidity, pressure);
    forecastDisplay.update(temp, humidity, pressure);
    // ← add new display here? Must open this class every time.
}
```

<v-click>

**Rigid**: every new display forces a change to `WeatherData`.  
**Fragile**: a typo in the edit can break existing displays.

</v-click>

---
layout: statement
---

# "WeatherData should not know the concrete types of its displays."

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
image: ./sessions/session-06-strategy-and-observer/assets/publishers-subscribers.png
backgroundSize: contain
---

---
layout: image
image: ./sessions/session-06-strategy-and-observer/assets/observer-class-diagram.png
backgroundSize: contain
---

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
        System.out.printf("Current conditions: %.1f°C and %.1f%% humidity%n",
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
// → "Current conditions: 28.5°C and 65.0% humidity"

weatherData.removeObserver(current);
weatherData.setMeasurements(25.0f, 80.0f, 1010.0f);
// → (nothing — current is no longer subscribed)
```

---
layout: section
---

# Exercise
## Add a Statistics Display

---
layout: default
---

# StatisticsDisplay

**Step 1 (~15 min)**

Create `StatisticsDisplay.java` that implements `Observer` and `DisplayElement`.

- Track **minimum**, **maximum**, and **average** temperature across all updates received.
- Print: `Avg/Max/Min temperature = 27.1/28.5/25.0`
- Do **not** change `WeatherData`, `Subject`, or `Observer`.

**Step 2 (~5 min)**

In `WeatherStation.main`:
1. Push 3 measurements through (current display only).
2. Register `StatisticsDisplay`. Push 2 more.
3. Remove it. Push 1 more — confirm it stops.

---
layout: default
class: text-sm
---

# Recap

- **Observer Pattern**: one-to-many notification. Subject notifies all registered observers when state changes.

- **Loose coupling**: subject and observers can change independently. Adding a new observer type costs one new class and zero changes to the subject.

- Observers can be added and removed **at runtime** — no recompile, no edits to existing classes.

- The three principles from session 1 are all present: *encapsulate what varies* (update logic lives in each observer), *program to an interface* (subject talks only to `Observer`), *favor composition* (observers held in a list, not hardcoded).
