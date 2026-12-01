# Session 1 — Why Design? Why Patterns?

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- You should be comfortable with classes, interfaces, and inheritance in some OO language. Examples are in Java.

**By the end you'll be able to:**
- Say *why* software design is an economic problem, not a matter of taste.
- Spot the three symptoms of code that's rotting: rigidity, fragility, immobility.
- Tell a system's *behavior* apart from its *structure*, and explain why structure is the value nobody fights for.
- Look at real code and point at the parts most likely to hurt you later.

---

## Why does design even matter?

Here's the uncomfortable framing we'll use all course: **the point of good design is to keep the next change cheap.** Not elegance. Not cleverness. Cost. A design is good exactly to the degree that the *next* feature is easy to add and hard to break.

You can watch a design go bad from the outside, without reading a line of code. The team grows — more engineers every quarter — but the output flattens. Velocity drops toward zero. Everyone is busy; nothing ships. That curve, more people producing less, is the visible signature of a structural mess.

As the engineering payroll climbs release after release…

![Monthly payroll grows steeply with each release](./assets/headcount-growth.png)

…productivity per release does the opposite:

![Productivity per release collapses toward zero](./assets/productivity-decline.png)

*Effort is completely divorced from output.*

So why does anyone let it happen? Because of a trade everyone makes at least once: *we'll go fast now and clean it up later.* The first time, that's often a sensible call — there's a market window to hit. The trouble is the pressure never lets up, so "later" never comes. The mess compounds, and the shortcut that was supposed to make you faster makes you permanently slower.

> **Pause.** Think of a codebase you've worked in that got harder to change over time. What did "adding a feature" feel like at the start versus a year in? Hold that feeling — the rest of this lesson is about its causes.

---

## What bad design actually feels like

Rot has three named symptoms. Learning to name them is half the battle, because you can't fight a problem you can only vaguely feel.

**Rigidity** — every small change forces a cascade of other changes. You set out to tweak one thing and find yourself editing ten files to make it compile and behave.

**Fragility** — when you do change something, the system breaks *somewhere unrelated*. You fix the checkout total and the login page falls over. There's no conceptual link between what you touched and what broke — which is exactly what makes it terrifying.

**Immobility** — there's a useful module in there you'd love to reuse on another project, but you can't pull it out. It's fused to everything around it. The good part won't come loose.

Everything else in this course — every principle, every technique — exists to push back on at least one of these three.

> **Pause.** Take the painful codebase from the previous section. Which of the three was it mostly — rigid, fragile, or immobile? Often it's two at once. Name them.

---

## The two values of software

Every system you build delivers two different kinds of value, and they quietly compete.

The first is **behavior**: making the machine do the thing it's paid to do — process the order, send the email, calculate the total. This is what stakeholders point at. It's what gets demoed. It is *urgent*.

The second is **structure**: keeping the software *soft* — easy to change. Nobody schedules a meeting demanding structure. No customer files a ticket asking for it. It is *important*, but it is never urgent.

Put those on Eisenhower's urgent/important grid and you find the trap:

![Eisenhower's matrix — urgent vs. important](./assets/eisenhower-matrix.png)

- Behavior is **urgent**, sometimes important — it lands in the top row.
- Structure is **important**, never urgent — it sits in the right column but never the top-right corner in anyone's daily triage.

Urgent always wins the daily fight — that's what "urgent" means. So structure only survives if someone deliberately fights for it. Left alone, it loses every time, and you get the rot described in the previous section.

Why is structure the bigger value over a system's life? Consider two programs:

> A program that **works perfectly but can't be changed** will stop being useful the moment requirements move — and they always move. A program that **doesn't do everything yet but is easy to change** can be made to do anything. Of the two, the changeable one is worth more.

That's the whole argument for this course in one sentence.

---

## Three OO tools you'll lean on

We'll use three object-oriented ideas constantly. Today, the plain versions — we sharpen them in later sessions.

**Encapsulation.** Draw a boundary around some data and the code that works on it, and hide the inside. Callers depend on *what* it does, not *how*.

**Polymorphism.** One interface, many implementations. A caller holds a reference typed as the interface and genuinely doesn't know which concrete class is behind it. This turns out to be the most powerful tool we have; we'll come back to *why* once we've earned the reason.

**Composition vs. inheritance.** Inheritance models **IS-A** and is fixed when you compile. Composition models **HAS-A** and can be assembled — and *re*assembled — while the program runs. The guideline we keep returning to:

> **Favor composition over inheritance.**

Inheritance is a rigid, static relationship. A small change to a base class can ripple into surprising, non-local effects in everything below it. The next part shows that happening for real.

---

## Worked walkthrough: SimUDuck

We're building a duck-pond simulator. Every duck extends a `Duck` base class. Subclasses inherit `quack()` and `swim()` and supply their own `display()`.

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

So far, fine. Now the product team wants ducks to fly.

### Move 1 — push the new behavior into the base class

It's one line. Add `fly()` to `Duck` and *every* duck can fly for free:

```java
abstract class Duck {
    // ...
    public void fly() { System.out.println("I'm flying!"); }
}
```

Run the demo and the **rubber ducks take off across the pond.** A behavior we added to the top of the hierarchy got handed down to something that should never have it. That's **fragility**: a change in one place broke something with no conceptual relationship to it.

> **Pause.** Before reading on — how would *you* fix the flying rubber duck? Jot it down.

### Move 2 — pull the behavior into interfaces

A common first instinct: make `Flyable` and `Quackable` interfaces, and let only the right ducks implement them.

```java
interface Flyable  { void fly(); }
interface Quackable { void quack(); }

class MallardDuck extends Duck implements Flyable, Quackable {
    public void fly()   { System.out.println("Flap flap"); }
    public void quack() { System.out.println("Quack"); }
}
```

The rubber duck stops flying — good. But look what it costs: **every** flying duck now writes its own `fly()`, and **every** quacking duck its own `quack()`. Fifty ducks, fifty copies. The day you want to change how flying works, you change it in fifty places. That's **rigidity**: one conceptual change, many edits. We traded one symptom for another.

### The move that actually works

Step back and ask the question that gets us out of every jam like this:

> **What varies here, and what stays the same?**

What varies is *behavior* — how a given duck flies, how it quacks. What stays the same is that a duck *has* a flying behavior and a quacking behavior. So we **pull each varying behavior out into its own family of small classes**, and a duck simply *holds one* and delegates to it.

```java
interface FlyBehavior { void fly(); }

class FlyWithWings implements FlyBehavior {
    public void fly() { System.out.println("Flap flap"); }
}
class FlyNoWay implements FlyBehavior {
    public void fly() { /* can't fly — do nothing */ }
}
```

```java
abstract class Duck {
    protected FlyBehavior flyBehavior;          // a duck HAS-A fly behavior

    public void performFly() { flyBehavior.fly(); }   // delegate, don't decide
    public void setFlyBehavior(FlyBehavior fb) { this.flyBehavior = fb; }

    public abstract void display();
}

class MallardDuck extends Duck {
    public MallardDuck() { flyBehavior = new FlyWithWings(); }
    public void display() { System.out.println("I'm a mallard"); }
}

class RubberDuck extends Duck {
    public RubberDuck() { flyBehavior = new FlyNoWay(); }  // no flying, no bug
    public void display() { System.out.println("I'm a rubber duck"); }
}
```

Three things just fell out of this for free:

- **Reuse** — `FlyWithWings` is written once and shared by every duck that flies. No more fifty copies.
- **Safety** — the rubber duck holds `FlyNoWay`; it physically cannot fly. The original bug is impossible by construction.
- **Runtime change** — because the behavior is an object the duck *holds*, you can swap it while the program runs:

```java
Duck model = new MallardDuck();
model.performFly();                    // "Flap flap"

model.setFlyBehavior(new FlyNoWay());  // engine cuts out mid-flight
model.performFly();                    // (grounded — no new subclass needed)
```

Notice the two principles doing the work:

1. **Encapsulate what varies** — the flying behavior is sealed off in its own classes, away from the parts of `Duck` that don't change.
2. **Program to an interface, not an implementation** — `Duck` talks to `FlyBehavior`, never to a concrete behavior. It doesn't know or care which one it's holding.

### Code along

The exercise project in this folder holds this exact design as a skeleton. Fill in every `// TODO:` in `src/main/java`, then press ▶ next to `main` in `DuckSimulator.java` in IntelliJ.

Expected output (the rubber duck and the grounded mallard print nothing when asked to fly):

```
I'm a mallard
Flap flap
I'm a rubber duck
```

A finished version is in the solution (handed out after class).

That shape — *varying behavior factored into interchangeable objects you can swap at runtime* — is one you'll meet again and again. It has a name. We'll get to it later in the course; for now, what matters is that you've **built** it and felt why it beats the alternatives.

---

## Exercise — Find the volatility

**You are not refactoring today.** The entire job is to *read* code and separate what's stable from what's about to bite you. That diagnostic eye is the prerequisite for everything coming in the next module.

Here's a small order-processing method:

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

### Step 1 — Mark the volatility (in pairs, ~10 min)

Work through `processOrder` one line at a time. For each line decide:

1. Is this a **stable business rule** — the thing the company actually cares about — or a **volatile detail** that's likely to change out from under you?
2. For every detail you mark volatile, name the symptom it would cause if left as-is: **rigidity**, **fragility**, or **immobility**.

Write your answers down, and be ready to defend each one — "it just feels off" doesn't count. Say *why* it will change and *what* that change would cost.

> Hint: four lines, and they don't all belong in the same bucket.

### Step 2 — Talk through the direction of a fix (whole group, ~10 min)

**Don't write any code.** Out loud, describe the *shape* a fix would take, using only the ideas from this lesson:

- Ask first: *what varies vs. what stays the same?*
- *Encapsulate what varies.*
- *Program to an interface, not an implementation;* *favor composition over inheritance.*

For each volatile part you found in Step 1, say in one sentence where it should live, and how `processOrder` should reach it **without naming a concrete type**.

**One rule: leave the code unfixed.** Today's goal is to *spot* the problems and point at the direction — not to build the solution. You'll get the principle that names *why* the dangerous line is backwards, and the cleanest mechanics to undo it, later in the course; you'll also run into one of these smells again in the Coffee Shop exercise. Spotting it is the whole win.

---

## Recap

- Good design is about **keeping the next change cheap** — it's economics, not aesthetics.
- Rotting code shows three symptoms: **rigidity** (one change forces many), **fragility** (changes break unrelated things), **immobility** (you can't reuse the good parts).
- Software has two values: **behavior** (urgent) and **structure** (important but never urgent). Structure only survives if you fight for it.
- When a design hurts, ask **"what varies vs. what stays the same?"**, then **encapsulate what varies** and **program to an interface**. Reach for **composition over inheritance**.
- You built a duck simulator that swaps behavior at runtime without breaking anything. That shape has a name — you'll learn it soon.

## Glossary

| Term | Meaning |
|---|---|
| Rigidity | One small change forces a cascade of other changes. |
| Fragility | A change breaks things with no conceptual link to it. |
| Immobility | Useful parts can't be extracted and reused elsewhere. |
| Behavior | What the system does (the urgent value). |
| Structure | How easy the system is to change (the important value). |
| Encapsulate what varies | Isolate the parts likely to change from the parts that don't. |
| Program to an interface | Depend on what something does, not on its concrete type. |

## Take it home (optional — for your pattern-spotting journal)

Find one function in code you've written or read recently that mixes a **stable business rule** with a **volatile detail** (an API client, a hardcoded config value, a specific output target). Write three sentences: what's stable, what's volatile, and which of rigidity / fragility / immobility it would eventually cause.
