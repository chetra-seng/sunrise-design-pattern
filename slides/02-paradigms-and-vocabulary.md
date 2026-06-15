---
layout: section
---

# Session 2 — Programming Paradigms & Design Vocabulary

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
layout: image
image: /paradigm-overview.png
backgroundSize: contain
---

---
layout: statement
---

> "Structured programming imposes discipline on **direct** transfer of control."  
> "Object-oriented programming imposes discipline on **indirect** transfer of control."  
> "Functional programming imposes discipline upon **variable assignment**."

---
layout: image
image: /oo-programming-polymorphism.png
backgroundSize: contain
---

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

| Symbol | Meaning |
|---|---|
| Open triangle (△) | Inheritance / implements |
| Solid arrow (→) | Association / "uses" |
| Dashed arrow (- -▷) | Dependency — appears in code as `import` |
| `<<interface>>` | Marks an interface type |
| `-` / `+` prefix | Private / public member |

---
layout: default
---

# Dependencies vs. Flow of Control

<img src="../public/dependencies-vs-flow-of-control.png" style="max-height: 200px; margin: 0 auto;" />

When A calls B, the flow of control goes A → B.  
The source-code dependency goes the same way: A must `import` B.

---
layout: default
---

# Dependency Inversion

<img src="../public/dependency-inversion.png" style="max-height: 230px; margin: 0 auto;" />

Insert an interface. Now:
- **Flow of control**: HL1 → ML1 (unchanged at runtime)
- **Source-code dependency**: ML1 → `I` ← HL1 (inverted against control flow)

HL1 never names ML1. A new implementation can be plugged in without changing HL1.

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

**Step 1** (~5 min): sketch the dependency diagram on paper. Mark flow of control.

**Step 2** (~15 min): fill in `ReportWriter.java` (interface) and update `ReportService.java` to depend on the interface, not on `ConsoleReportWriter`.

Expected output (unchanged):
```
=== Monthly Report ===
Revenue: $12,400
Expenses: $8,200
Net: $4,200
```

**Step 3** (~5 min): redraw the diagram. Where do the arrows now point relative to flow of control?

---
layout: default
---

# Recap

- Three paradigms — three **disciplines that remove capabilities**: goto, function pointers, assignment
- UML tools: **class diagrams** (compile-time types), **sequence diagrams** (runtime messages), **dependency diagrams** (import direction)
- **Source-code dependency ≠ flow of control** — an interface inverts one without touching the other
- GoF: **creational / structural / behavioral** — 23 patterns, bold ones covered in this course
