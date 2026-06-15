---
layout: section
---

# Session 11 — Adapter, Facade & Template Method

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
layout: image
image: ./sessions/session-09-adapter-facade-template/assets/adapter-class-diagram.png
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
image: ./sessions/session-09-adapter-facade-template/assets/facade-class-diagram.png
backgroundSize: contain
---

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
layout: image
image: ./sessions/session-09-adapter-facade-template/assets/template-method-structure.png
backgroundSize: contain
---

---
layout: image
image: ./sessions/session-09-adapter-facade-template/assets/template-method-class-diagram.png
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

# Exercise

`session-09-adapter-facade-template/src/`

**Adapter:**
- Fill in `TurkeyAdapter.java` (`quack()` → `gobble()`, `fly()` × 5)
- Run `DuckTestDrive`

**Template Method:**
- Fill in `Tea.java` and `Coffee.java` (`brew()` and `addCondiments()`)
- Run `BeverageTestDrive`
