---
layout: section
---

# 9. Adapter, Facade & Template Method

---
layout: default
---

# Learning Objectives

<v-click>

- Implement **Adapter** to bridge incompatible interfaces

</v-click>
<v-click>

- Apply **Facade** to simplify a complex subsystem

</v-click>
<v-click>

- Explain the **Principle of Least Knowledge** (Law of Demeter)

</v-click>
<v-click>

- Build a **Template Method** that locks an algorithm's skeleton

</v-click>
<v-click>

- Distinguish **hooks** from abstract steps

</v-click>

---
layout: default
---

# Adapter — The Problem

Existing code expects a `Duck`. Vendor gives you a `Turkey`.

```java
interface Duck   { void quack(); void fly(); }
interface Turkey { void gobble(); void fly(); }
```

You can't change `Duck` or `Turkey`. You need a Turkey to *act* like a Duck.

<v-click>

```java
public class TurkeyAdapter implements Duck {
    Turkey turkey;

    public void quack() { turkey.gobble(); }     // translate the call

    public void fly() {
        for (int i = 0; i < 5; i++) turkey.fly(); // adjust behaviour
    }
}
```

</v-click>

---
layout: default
---

# Pause — Discuss

> Think of a real-world adapter — like a power outlet converter. The AC adapter doesn't change the wall socket or your laptop's plug; it sits between them. Which object is the "wall socket," which is the "laptop," and which is the "adapter" in the Turkey example?

---
layout: image
image: /adapter-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Adapter — Pattern Definition

> **The Adapter Pattern** converts the interface of a class into another interface the clients expect.

| Role | Turkey example |
|---|---|
| Target | `Duck` — what the client expects |
| Adapter | `TurkeyAdapter` — wraps Adaptee, implements Target |
| Adaptee | `Turkey` — incompatible class |

---
layout: default
---

# Object vs. Class Adapters

**Object adapter** — composition. The adapter *holds* the adaptee.

```java
public class TurkeyAdapter implements Duck {
    Turkey turkey;                      // HAS-A
    public void quack() { turkey.gobble(); }
}
```

**Class adapter** — the adapter *inherits from both* Target and Adaptee.
That needs multiple inheritance, which Java does not have.

So in Java, an adapter is an object adapter. Bonus: it also works with any subclass of the adaptee.

---
layout: default
---

# Pause — Discuss

> The first exercise at the end asks you to wrap a third-party API behind an Adapter you control. Why is that valuable? What happens when the vendor changes their API?

---
layout: default
---

# The Adapter You Will Really Write

A vendor library has its own names, argument order and rules. Your app should not learn them.

```java
public interface Notifier {                       // OUR interface
    void notifyUser(String phoneNumber, String message);
}

public class SmsNotifierAdapter implements Notifier {
    private final ThirdPartySmsClient client;     // THEIR class

    public SmsNotifierAdapter(ThirdPartySmsClient client) { this.client = client; }

    public void notifyUser(String phoneNumber, String message) {
        String[] parts = phoneNumber.split(" ", 2);            // "+855 12345678"
        String text = message.length() > 160 ? message.substring(0, 160) : message;
        client.submitTextMessage(parts[0].substring(1), parts[1], text);
    }
}
```

Only the adapter knows the vendor exists. Change vendor → change one class.

---
layout: default
---

# Facade — The Problem

Watching a movie requires 12 steps across 6 objects. Every client must know them all.

```java
popper.on(); popper.pop(); lights.dim(10); screen.down();
projector.on(); projector.wideScreenMode(); amp.on();
amp.setStreamingPlayer(player); amp.setSurroundSound();
amp.setVolume(5); player.on(); player.play(movie);
```

<v-click>

**Solution:** wrap all this behind one method on a Facade.

```java
homeTheater.watchMovie("Raiders of the Lost Ark");
```

</v-click>

---
layout: image
image: /facade-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Facade — Definition

> **The Facade Pattern** provides a unified interface to a set of interfaces in a subsystem. Facade defines a higher-level interface that makes the subsystem easier to use.

- The facade does **not** lock the subsystem away. Advanced clients can still reach it
- A subsystem can have more than one facade

| Pattern | Intent |
|---|---|
| Adapter | **convert** one interface into another the client expects |
| Facade | **simplify** a set of interfaces |
| Decorator | **add** responsibility, same interface |

---
layout: default
---

# Principle of Least Knowledge

> **Talk only to your immediate friends.**

```java
// BAD — call on result of another call
float temp = station.getThermometer().getTemperature();

// GOOD — station handles the delegation
float temp = station.getTemperature();
```

Call methods only on:
- The object itself
- Parameters passed in
- Objects the method creates
- Direct components (fields)

---
layout: default
---

# Template Method — The Problem

Coffee and Tea both:
1. Boil water ← **identical**
2. Brew (different)
3. Pour in cup ← **identical**
4. Add condiments (different)

Without abstraction → duplicated code.

<v-click>

```java
public abstract class CaffeineBeverage {
    final void prepareRecipe() {   // template method
        boilWater();
        brew();               // abstract — subclass fills in
        pourInCup();
        addCondiments();      // abstract — subclass fills in
    }
    abstract void brew();
    abstract void addCondiments();
}
```

</v-click>

---
layout: default
---

# Pause — Discuss

> Which SOLID principle is violated when you duplicate the "boil water" and "pour in cup" steps in both classes?

---
layout: image
image: /template-method-structure.png
backgroundSize: contain
---

---
layout: image
image: /template-method-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Template Method — Hooks

A **hook** = optional step with empty default; subclass can override it.

```java
final void prepareRecipe() {
    boilWater(); brew(); pourInCup();
    if (customerWantsCondiments()) addCondiments();
}
boolean customerWantsCondiments() { return true; } // hook
```

> **Hollywood Principle:** Don't call us, we'll call you.
> The superclass calls the subclass — not the other way around.

---
layout: default
---

# The Hollywood Principle

> Don't call us, we'll call you.

`CaffeineBeverage` (high level) decides **when** each step runs.
`Tea` and `Coffee` (low level) only supply the steps. They never call the superclass's algorithm.

```java
public abstract class CaffeineBeverage {
    final void prepareRecipe() {       // the template method
        boilWater();
        brew();                        // we call the subclass
        pourInCup();
        addCondiments();               // we call the subclass
    }
    abstract void brew();
    abstract void addCondiments();
}
```

Low-level parts plug in. High-level parts stay in control.

---
layout: default
---

# Exercise — The School's SMS Messages

Open the **`adapter`** folder in IntelliJ and follow its `README.md`. The app already works. **Change the design, not the output.**

**Step 1 (~4 min)** — press ▶ next to `main` in `SchoolApp.java`. Then send `message` instead of `text` in `HomeworkNotice`. What happens? Change it back.

**Step 2 (~15 min)** — README Steps 1 to 4: create `Notifier` and `SmsNotifierAdapter`. The test stays green.

**Step 3 (~6 min)** — README Step 5: a new SMS company. **You may not open `ClassReminder.java` or `HomeworkNotice.java`.**

How many lines did you change in those two classes? It should be **zero**.

---
layout: default
---

# Homework — Facade and Template Method

Two more folders, and each one has its own `README.md`. **Change the design, not the output.**

**`facade`** — a wall panel and a voice assistant repeat the same steps for six devices.
Create `HomeTheaterFacade`. Then add a `PhoneApp` that **doesn't contain the name of any device**.

**`template-method`** — `Tea` and `Coffee` each know the whole recipe.
Move it up into `CaffeineBeverage`. Then add `HotChocolate`. **You may not open `CaffeineBeverage.java`.**

**Challenge:** make a black coffee with a hook.

---
layout: default
class: text-sm
---

# Recap

- **Adapter** converts the interface of one class into the interface a client expects. It wraps an existing object and translates calls.
- Object adapter (composition) vs class adapter (multiple inheritance, Java-only with interfaces): prefer the object adapter.
- **Facade** provides a simplified interface to a complex subsystem. It doesn't add behavior — it reduces interface complexity.
- Facade vs Adapter: Adapter makes two incompatible interfaces compatible. Facade makes a complex system simple. Both wrap, different intent.
- **Template Method** defines the skeleton of an algorithm in a method, deferring some steps to subclasses. Subclasses fill in the blanks without changing the algorithm's structure.
- **Hollywood Principle**: "Don't call us, we'll call you." The high-level component calls the low-level one — not the reverse. Prevents dependency rot.

