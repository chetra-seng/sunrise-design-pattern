---
layout: section
---

# 1. Why Design? Why Patterns?

---
layout: default
---

# Learning Objectives

After this session you should be able to:

<v-click>

- Say **why** software design is an economic problem, not a matter of taste

</v-click>
<v-click>

- Spot the three symptoms of rotting code: **rigidity**, **fragility**, **immobility**

</v-click>
<v-click>

- Tell a system's **behavior** apart from its **structure**, and explain why structure is the value nobody fights for

</v-click>
<v-click>

- Look at real code and point at the parts most likely to hurt you later

</v-click>

---
layout: statement
---

# "Good design keeps the next change cheap."

Not elegance. Not cleverness. **Cost.**

---
layout: default
---

# The Velocity Curve

## 

<v-click>

**The team grows** — more engineers every quarter

</v-click>
<v-click>

**But output flattens** — velocity drops toward zero

</v-click>
<v-click>

Everyone is busy. Nothing ships.

That curve — more people, less output — is what a **structural mess** looks like from the outside.

</v-click>

---
layout: two-cols
layoutClass: gap-12 content-center
---

<img :src="'/headcount-growth.png'" style="height: 220px; max-width: 100%; object-fit: contain;" />

**Payroll climbs every release.**

::right::

<img :src="'/productivity-decline.png'" style="height: 220px; max-width: 100%; object-fit: contain;" />

**Productivity falls toward zero.**

---
layout: quote
---

# “We'll go fast now and clean it up later.”

The first time, that's often a sensible call. The trouble is the pressure **never lets up**, so "later" never comes. The mess compounds, and the shortcut that was supposed to make you faster makes you **permanently slower**.

<style>
h1 { font-size: 3.25rem; line-height: 1.2; font-style: italic; text-wrap: balance; margin-bottom: 2.5rem; }
h1 + p { opacity: 1; }
</style>

---
layout: default
---

# Three Symptoms of Rot

##

<v-click>

**Rigidity** — every small change forces a cascade of other changes. You set out to tweak one thing and find yourself editing ten files.

</v-click>
<v-click>

**Fragility** — when you change something, the system breaks *somewhere unrelated*. You fix the checkout total and the login page falls over.

</v-click>
<v-click>

**Immobility** — there's a useful piece in there you'd love to reuse, but it won't come loose.

</v-click>

---
layout: statement
---

# "Every principle in this course pushes back on at least one of these three."

---
layout: two-cols
---

# Behavior

What the machine is **paid to do**

- Process the order
- Send the email
- Calculate the total

This is what gets **demoed**.

It is *urgent*.

::right::

# Structure

Keeping the software **soft** — easy to change

- Nobody schedules a meeting demanding it
- No customer files a ticket asking for it

It is *important*, but **never urgent**.

---
layout: default
---

# The Eisenhower Trap

<img :src="'/eisenhower-matrix.png'" style="max-height: 220px; margin-bottom: 0.5rem;" />

<v-click>

- **Behavior** — urgent, sometimes important
- **Structure** — important, **never** urgent

</v-click>
<v-click>

Urgent always wins the daily fight. So structure only survives if someone **deliberately fights for it**.

Left alone, it loses every time.

</v-click>

---
layout: quote
---

# “Of the two, the changeable one is worth more.”

A program that **works perfectly but can't be changed** will stop being useful the moment requirements move — and they always move.

A program that **doesn't do everything yet but is easy to change** can be made to do anything.

<style>
h1 { font-size: 3.25rem; line-height: 1.2; font-style: italic; text-wrap: balance; margin-bottom: 2.5rem; }
h1 ~ p { opacity: 1; }
p + p { margin-top: 1rem; }
</style>

---
layout: default
---

# Encapsulation

Draw a boundary around some data and the code that works on it, and **hide the inside**.

Callers depend on *what* it does, not *how*.

If nobody outside can see the internals, you can replace them without breaking anything.

---
layout: default
---

# Polymorphism

One interface, many implementations.

A caller holds a reference typed as the interface and genuinely **doesn't know** which concrete class is behind it.

This turns out to be the most powerful tool we have. We'll come back to *why* later.

---
layout: default
---

# Composition vs. Inheritance

| | Inheritance | Composition |
|---|---|---|
| Models | **IS-A** | **HAS-A** |
| Fixed at | Compile time | Runtime |

<v-click>

> **Favor composition over inheritance.**

Inheritance is rigid and static. A small change to a base class ripples into everything below it.

You're about to see that happen for real.

</v-click>

---
layout: section
---

# SimUDuck

---
layout: default
---

# The Duck Base Class

<div style="zoom: 0.9">

```java
abstract class Duck {
    public void quack() { System.out.println("Quack"); }
    public void swim()  { System.out.println("Swimming"); }
    public abstract void display();
}

class MallardDuck extends Duck {
    public void display() { System.out.println("I'm a mallard"); }
}

class RubberDuck extends Duck {
    @Override public void quack() { System.out.println("Squeak"); }
    public void display() { System.out.println("I'm a rubber duck"); }
}
```

</div>

This works. Then the product team asks for flying.

<!-- Pause: ask the class what they'd do before revealing the next slide -->

---
layout: default
---

# Move 1 — `fly()` in the base class

It's one line. Add `fly()` to `Duck` and every duck can fly for free:

```java
abstract class Duck {
    // ...
    public void fly() { System.out.println("I'm flying!"); }
}
```

Run the demo and the **rubber ducks take off across the pond.**

A method at the top of the tree got inherited by something that should never have it.

That's **fragility**: a change in one place broke something with no conceptual relationship to it.

---
layout: default
---

# Move 2 — interfaces

Make `Flyable` and `Quackable` interfaces; let only the right ducks implement them:

```java
interface Flyable  { void fly(); }
interface Quackable { void quack(); }

class MallardDuck extends Duck implements Flyable, Quackable {
    public void fly()   { System.out.println("Flap flap"); }
    public void quack() { System.out.println("Quack"); }
}
```

The rubber duck stops flying — good. But now **every** flying duck has its own copy of `fly()`.

Fifty ducks, fifty copies. One change to how flying works → fifty edits.

That's **rigidity**: one conceptual change, many edits. We traded one symptom for another.

---
layout: statement
---

# "What varies here, and what stays the same?"

---
layout: default
---

# FlyBehavior interface

Pull each varying behavior out into its own little class family:

```java
interface FlyBehavior { void fly(); }

class FlyWithWings implements FlyBehavior {
    public void fly() { System.out.println("Flap flap"); }
}

class FlyNoWay implements FlyBehavior {
    public void fly() { /* can't fly — do nothing */ }
}
```

Each behavior is **written once** and can be shared by any duck that needs it.

---
layout: default
---

# Duck with composition

```java
abstract class Duck {
    protected FlyBehavior flyBehavior;   // HAS-A fly behavior

    public void performFly() {
        flyBehavior.fly();               // delegate, don't decide
    }
    public void setFlyBehavior(FlyBehavior fb) {
        this.flyBehavior = fb;
    }

    public abstract void display();
}
```

`Duck` only knows about `FlyBehavior`. It has no idea which concrete class is behind it.

---
layout: default
---

# Concrete ducks with composition

```java
class MallardDuck extends Duck {
    public MallardDuck() {
        flyBehavior = new FlyWithWings();
    }
    public void display() { System.out.println("I'm a mallard"); }
}

class RubberDuck extends Duck {
    public RubberDuck() {
        flyBehavior = new FlyNoWay();   // no flying, no bug
    }
    public void display() { System.out.println("I'm a rubber duck"); }
}
```

The rubber duck **physically cannot fly** — the original bug is impossible by construction.

---
layout: default
---

# Three Wins

<v-click>

**Reuse** — `FlyWithWings` is written once and shared by every duck that flies. No more fifty copies.

</v-click>
<v-click>

**Safety** — the rubber duck holds `FlyNoWay`; it can't fly. The original bug is structurally impossible.

</v-click>
<v-click>

**Runtime change** — the behavior is an object the duck *holds*, so you can swap it while the program runs.

</v-click>

---
layout: default
---

# Runtime swap demo

```java
Duck model = new MallardDuck();
model.performFly();                     // "Flap flap"

model.setFlyBehavior(new FlyNoWay());   // engine cuts out mid-flight
model.performFly();                     // (grounded — no new subclass needed)
```

No new subclass. No recompile. The behavior just changes at runtime.

In the exercise project, fill in the TODOs, then press ▶ next to `main` in `DuckSimulator.java` in IntelliJ.

---
layout: default
---

# Two Principles

**1. Encapsulate what varies**

The flying behavior is sealed off in its own classes, away from the parts of `Duck` that don't change.

**2. Program to an interface, not an implementation**

`Duck` talks to `FlyBehavior`, never to a concrete behavior. It doesn't know or care which one it's holding.

This shape — *swap out behavior without touching the class* — has a name. You'll meet it soon.

---
layout: section
---

# Exercise
## Find the volatility

---
layout: default
---

# `processOrder`

<div style="zoom: 0.9">

```java
public void processOrder(Order order) {
    // 1. Calculate price
    double total = order.getPrice() * order.getQuantity();

    // 2. APPLY TAX (currently hardcoded for New York)
    total = total * 1.08;

    // 3. PROCESS PAYMENT (hardcoded to Stripe)
    StripeAPI gateway = new StripeAPI("key_123");
    gateway.charge(total);

    // 4. LOGGING
    System.out.println("Order processed for " + total);
}
```

</div>

<!-- You are NOT refactoring today. The job is to READ and separate stable from volatile. -->

---
layout: default
---

# Step 1 — Mark the volatility

*In pairs, ~10 min*

Work through `processOrder` one line at a time. For each line decide:

1. Is this a **stable business rule** — or a **volatile detail** likely to change?
2. For every volatile detail, name the symptom it would cause if left as-is:
   **rigidity**, **fragility**, or **immobility**?

Write your answers down, and be ready to defend each one.

> Hint: four lines, and they don't all belong in the same bucket.

---
layout: default
---

# Step 2 — Describe the fix

*Whole group, ~10 min — don't write any code*

Out loud, describe the *shape* a fix would take:

- Ask first: **what varies vs. what stays the same?**
- **Encapsulate what varies**
- **Program to an interface**; **favor composition over inheritance**

For each volatile part, say in one sentence where it should live, and how `processOrder` should reach it **without naming a concrete type**.

**One rule: leave the code unfixed.** Spotting the problem is today's whole win.

---
layout: default
class: text-sm
---

# Recap

- Good design is about **keeping the next change cheap** — it's economics, not aesthetics.

- Rotting code shows three symptoms: **rigidity** (one change forces many), **fragility** (changes break unrelated things), **immobility** (you can't reuse the good parts).

- Software has two values: **behavior** (urgent) and **structure** (important but never urgent). Structure only survives if you fight for it.

- When a design hurts, ask **"what varies vs. what stays the same?"**, then **encapsulate what varies** and **program to an interface**. Reach for **composition over inheritance**.

- You built a duck simulator that swaps behavior at runtime without breaking anything. That shape has a name — you'll learn it soon.
