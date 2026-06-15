---
layout: section
---

# Session 6 — The Strategy Pattern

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

# Exercise
## Design Your Own Strategy

---
layout: default
---

# Text Formatter

You're building a text formatter for a reporting tool. Same data, multiple output formats: plain text, HTML, Markdown.

**Step 1 (~10 min) — identify the structure:**

1. What is the **context**?
2. What is the **strategy interface** (method signature)?
3. Name at least **three concrete strategies**
4. What does the context hold, and what does it NOT know?

**Step 2 (~10 min) — sketch the relationships:**

Draw a class diagram: context, strategy interface, two or three concrete strategies. Label HAS-A vs. implements arrows.

---
layout: default
class: text-sm
---

# Recap

- **Strategy Pattern**: encapsulate a family of algorithms behind an interface and let the context hold and swap them.

- The three principles from session 1 are all at work: *encapsulate what varies*, *program to an interface*, *favor composition over inheritance*.

- Strategy applies whenever a class has a behavior that needs to vary independently of the class itself.

- Pattern names are **precision shorthand** — one word replaces a paragraph of design explanation.
