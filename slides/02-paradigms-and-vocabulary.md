---
layout: section
---

# 2. Programming Paradigms & Design Vocabulary

---
layout: default
---

# Learning Objectives

<v-click>

- State what each paradigm **removes** from the programmer

</v-click>
<v-click>

- Read and draw **class, sequence, and dependency** UML diagrams

</v-click>
<v-click>

- Distinguish **source-code dependency** from **flow of control**

</v-click>
<v-click>

- Name the **three GoF pattern families** and give one example each

</v-click>

---
layout: statement
---

> "Each of the paradigms removes capabilities from the programmer.  
> None of them adds new capabilities."
>
> — Robert C. Martin, *Clean Architecture*

---
layout: default
---

# Three Paradigms, Three Disciplines

| Paradigm | Removes | Replaces with |
|---|---|---|
| **Structured** | Unrestricted `goto` | Sequence, selection, iteration |
| **Object-Oriented** | Unrestricted function pointers | Safe polymorphism via interfaces |
| **Functional** | Unrestricted assignment | Immutability — values do not vary |

---
layout: default
---

# Pause — Discuss

> In session 1 we moved `fly()` out of `Duck` and into a `FlyBehavior` interface. Which paradigm discipline does that most closely align with, and why?

---
layout: statement
---

> "Structured programming imposes discipline on **direct** transfer of control."  
> "Object-oriented programming imposes discipline on **indirect** transfer of control."  
> "Functional programming imposes discipline upon **variable assignment**."

---
layout: default
---

# Structured Programming

**Removed:** unrestricted `goto`. **Left:** sequence, selection (`if`), iteration (`while`).

Why an architect cares:

- A program built only from those three can be broken into **small functions**, each of which can be reasoned about on its own
- We cannot *prove* such functions correct, but we can **test** them — and a test can prove a function wrong
- So structured programming is what makes a system **testable in pieces**

> Software is like science: we show correctness by failing to prove it incorrect, despite our best efforts.

---
layout: default
---

# Object-Oriented Programming

**Removed:** unrestricted function pointers. **Left:** polymorphism through interfaces.

Why an architect cares:

- Encapsulation and inheritance existed before OO. **Safe, convenient polymorphism** is what OO really added
- With polymorphism, any source-code dependency can be **turned around** by putting an interface in the way
- That gives the architect **absolute control** over the direction of every dependency

This is where the plugin architecture comes from, and the rest of this course depends on it.

---
layout: default
---

# Functional Programming

**Removed:** unrestricted assignment. **Left:** variables that do not vary.

Why an architect cares:

- Race conditions, deadlocks and concurrent-update bugs all need a **mutable variable**
- No mutation → none of those problems
- Full immutability is rarely practical, so: **separate** the parts that mutate state from the parts that do not, and push as much logic as possible into the immutable side

Three paradigms. Each one took something away. None gave us a new power.

---
layout: default
---

# UML We Actually Use

**Class diagram** — types and relationships at compile time

---
layout: image
image: /simuduck-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Key UML Notation

| Symbol | Meaning | In Java |
|---|---|---|
| Solid line, open arrowhead `──>` | Association / HAS-A | a field |
| Dashed line, open arrowhead `- ->` | Dependency / "uses" | a parameter, local variable or return type |
| Solid line, hollow triangle `──▷` | Inheritance / IS-A | `extends` |
| Dashed line, hollow triangle `- -▷` | Implements | `implements` |
| `<<interface>>` | Marks an interface type | `interface` |
| `-` / `+` prefix | Private / public member | `private` / `public` |

---
layout: default
---

# Two More Diagrams

**Sequence diagram** — *who talks to whom, in what order*
- Objects across the top, time runs **down** the page
- Each arrow is a message (a method call) from one object to another
- Use it to explain one scenario: "what happens when `Main` runs?"

**Dependency diagram** — *who knows about whom*
- Boxes are classes or components
- An arrow from A to B means: the source code of A **mentions** B
- Use it to ask: "if B changes, who else must change?"

A class diagram shows structure. A sequence diagram shows one run. A dependency diagram shows what a change will cost.

---
layout: default
---

# Your First Sequence Diagram

Neither book draws one, so we draw it from the exercise code. When `Main` runs:

| # | From | To | Call |
|---|---|---|---|
| 1 | `Main` | `ConsoleReportWriter` | `new ConsoleReportWriter()` |
| 2 | `Main` | `ReportService` | `new ReportService(writer)` |
| 3 | `Main` | `ReportService` | `generate()` |
| 4 | `ReportService` | `ConsoleReportWriter` | `write(report)` |

Objects across the top, a line down from each, the calls as arrows going **down** in this order.

> Which object calls `write()`? Which object decides *which* writer gets used?

---
layout: default
---

# Pause — Discuss

> Look at the SimUDuck class diagram above. Count the arrows: how many are "implements" triangles, how many are "uses" dashed arrows, and how many are "HAS-A" associations? What does each arrow tell you about compile-time dependency?

---
layout: default
---

# Dependencies vs. Flow of Control

<img :src="'/dependencies-vs-flow-of-control.png'" style="max-height: 200px; margin: 0 auto;" />

When A calls B, the flow of control goes A → B.  
The source-code dependency goes the same way: A must `import` B.

---
layout: default
---

# Dependency Inversion

<img :src="'/dependency-inversion.png'" style="max-height: 230px; margin: 0 auto;" />

Insert an interface. Now:
- **Flow of control**: HL1 → ML1 (unchanged at runtime)
- **Source-code dependency**: ML1 → `I` ← HL1 (inverted against control flow)

HL1 never names ML1. A new implementation can be plugged in without changing HL1.

---
layout: default
---

# Pause — Discuss

> Draw the dependency diagram and the flow-of-control arrow for session 1's SimUDuck design. Are the two arrows parallel or anti-parallel?

---
layout: two-cols
---

# GoF Pattern Catalog

**Creational** — *how objects are made*
- Factory Method
- Abstract Factory
- Builder · Prototype · **Singleton**

**Structural** — *how objects compose*
- **Adapter** · Bridge
- **Composite** · **Decorator**
- **Facade** · Flyweight · **Proxy**

::right::

**Behavioral** — *how objects talk*
- Chain of Responsibility
- **Command** · **Iterator**
- Mediator · Memento
- **Observer** · **State**
- **Strategy** · **Template Method**
- Visitor

Bold = covered in this course

---
layout: default
---

# Dependency Inversion in Java

```java
public interface ReportWriter {          // the abstraction
    void write(String report);
}

public class ReportService {             // high level: names only the interface
    private ReportWriter writer;
    public ReportService(ReportWriter writer) { this.writer = writer; }

    public void generate() {
        writer.write("=== Monthly Report ===");
    }
}

public class ConsoleReportWriter implements ReportWriter {   // low level
    public void write(String report) { System.out.println(report); }
}
```

`ReportService` still *calls* the console writer at runtime, but it no longer *names* it.

---
layout: section
---

# Exercise

## Introduce an abstraction

---
layout: default
---

# Exercise — Introduce a ReportWriter interface

Starting design: `Main → ReportService → ConsoleReportWriter`  
All source-code dependencies follow the flow of control.

**Step 1** (~5 min): sketch the class diagram on paper, next to your sequence diagram (that's the flow of control).

**Step 2** (~15 min): `ReportWriter.java` is already declared — read it. Follow the TODOs in `ReportService.java` so it depends on the interface, not on `ConsoleReportWriter`.

The project does **not compile** until Step 2 is done. That error is the exercise.

Press ▶ next to `main` in `Main.java` in IntelliJ. Expected output (unchanged):
```
=== Monthly Report ===
Revenue: $12,400
Expenses: $8,200
Net: $4,200
```

**Step 3** (~5 min): redraw both diagrams. Which one changed? Where do the class-diagram arrows now point relative to flow of control?

---
layout: default
---

# Recap

- Three paradigms — three **disciplines that remove capabilities**: goto, function pointers, assignment
- UML tools: **class diagrams** (compile-time types), **sequence diagrams** (runtime messages), **dependency diagrams** (import direction)
- **Source-code dependency ≠ flow of control** — an interface inverts one without touching the other
- GoF: **creational / structural / behavioral** — 23 patterns, bold ones covered in this course
