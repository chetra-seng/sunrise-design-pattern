# Session 2 — Programming Paradigms & Design Vocabulary

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Complete session 1. The vocabulary here gives names to the forces you felt when you refactored SimUDuck.

**By the end you'll be able to:**
- State what each of the three programming paradigms *removes* from the programmer.
- Read and draw the three UML diagram types we use in this course.
- Distinguish a *source-code dependency* from the *flow of control*, and explain why inverting one is powerful.
- Name the three GoF pattern families and give one example from each.

---

## Three paradigms, three disciplines

Robert Martin's observation: the three paradigms discovered between 1958 and 1968 each **remove a capability**. None add power.

| Paradigm | Removes | Replacement discipline |
|---|---|---|
| **Structured** | Unrestricted `goto` | Sequence, selection, iteration only |
| **Object-oriented** | Unrestricted function pointers | Safe polymorphism via interfaces/vtables |
| **Functional** | Unrestricted assignment (mutable state) | Values that do not vary; immutability |

The memorable one-liners (Martin):

> "Structured programming imposes discipline on **direct** transfer of control."

> "Object-oriented programming imposes discipline on **indirect** transfer of control."

The discipline OO imposes — safe polymorphism through interfaces — is what gives us Dependency Inversion. Instead of calling a concrete function directly (function pointer), you call a method on an interface, and the runtime dispatches to the right implementation. The compiler enforces it; no unsafe casts needed. This is the foundation of every pattern in the course.

> "Functional programming imposes discipline upon **variable assignment**."

Each paradigm feels like a loss until you understand what it replaced. Unrestricted `goto` made programs impossible to trace — structured programming replaced it with reason-able flow. Function pointers made code fragile and insecure — OO replaced arbitrary dispatch with type-safe polymorphism. Unrestricted assignment made state invisible and hard to test — functional programming replaced it with values you can see at a glance.

Why does this matter for design? Each discipline is a *constraint* that makes code safer. Good design adds *more* constraints — not fewer. The patterns we study for the rest of this course are formalized constraints: they tell you what *not* to do.

> **Pause.** In session 1 we moved `fly()` out of `Duck` and into a `FlyBehavior` interface. Which paradigm discipline does that most closely align with, and why?

---

## UML notation we actually use

Three diagram types appear throughout this course. You do not need a UML tool — rough sketches on paper work. Here is the minimum vocabulary.

### Class diagram

Shows *types* and their relationships at compile time.

![SimUDuck class diagram — interface, concrete class, and implementation relationships](./assets/simuduck-class-diagram.png)

Key notations:
- **Solid arrow** (→): association / "uses"
- **Dashed arrow** (--▷): dependency / "depends on" — appears in code as an `import` or parameter type
- **Open triangle** (△): inheritance / implements
- **`<<interface>>`**: marks an interface type
- **`-` / `+`** prefix: private / public member

> **Pause.** Look at the SimUDuck class diagram above. Count the arrows: how many are "implements" triangles, how many are "uses" dashed arrows, and how many are "HAS-A" associations? What does each arrow tell you about compile-time dependency?

### Sequence diagram

Shows *messages between objects at runtime* — the actual method calls in time order (top = earlier).

> In a sequence diagram, vertical lines (called lifelines) represent objects. Horizontal arrows between them show method calls, labeled with the method name. Time flows downward. We read it like a script: each arrow is one line of code executing.

The books do not draw formal sequence diagrams, but *Head First Design Patterns* has a picture that does the same job. It shows three objects and five numbered messages between them. Follow the numbers, 1 to 5:

![Three objects (View, Controller, Model) and the numbered messages between them: the user did something, change your state, change your display, I've changed, I need your state information](./assets/mvc-relationships.png)

Do not worry yet about what a View, a Controller or a Model *is* — that is session 11. For now, read it only as a sequence: **who** sends a message, **to whom**, and **in what order**. A formal UML sequence diagram carries exactly this information; it just lines the objects up across the top and lets time run down the page.

> **Pause.** Cover the picture and say the five messages aloud, in order. Which object never starts a conversation with the Controller?

### Dependency diagram (component level)

Shows components (boxes) and which direction source files import from each other. Arrows point from the importer to the imported. This is not the flow of control — it is the *compile-time* dependency.

![Source-code dependencies (red) follow the flow of control (green dashed)](./assets/dependencies-vs-flow-of-control.png)

In this diagram the dependency arrows *follow* the flow of control. That is the default — and it is fragile.

---

## Source-code dependencies vs. flow of control

This is the most important vocabulary distinction in the course.

- **Flow of control**: which object calls which at runtime.
- **Source-code dependency**: which file must `import` (mention the name of) which file at compile time.

In the diagram above they point the same way. They can point in *opposite directions* if you put an interface in between:

![Dependency inversion: HL1 calls F() through interface I, and ML1 implements I](./assets/dependency-inversion.png)

In this diagram, the high-level module (HL1) calls function `F()` on interface `I`. The low-level module `ML1` *implements* `I`. At runtime, control flows from HL1 → ML1. But at compile time, HL1 imports only `I`, and ML1 imports `I` — the source-code dependency of ML1 points *toward* the interface, opposite to the direction control flows.

This is **dependency inversion**. The same mechanism you saw in session 1: `Duck` depends on `FlyBehavior` (the interface), not on `FlyWithWings` (the concrete class). Control flows to `FlyWithWings` at runtime, but the dependency arrow points to `FlyBehavior`.

> **Pause.** Draw the dependency diagram and the flow-of-control arrow for session 1's SimUDuck design. Are the two arrows parallel or anti-parallel?

---

## The GoF pattern catalog

The "Gang of Four" book (*Design Patterns*, 1994) catalogued 23 patterns grouped into three families. Here is the full map — we cover the bold ones in this course.

The book categories correspond to three questions designers ask: How do you create an object without naming its concrete class? How do you compose objects into larger structures? How do you distribute responsibilities between objects? Creational, Structural, and Behavioral answer those three questions.

### Creational — how objects are made

| Pattern | One-line purpose |
|---|---|
| **Factory Method** | Let a subclass decide which class to instantiate |
| **Abstract Factory** | Create families of related objects without naming their concrete classes |
| Builder | Separate complex object construction from its representation |
| Prototype | Clone an existing object rather than constructing a new one |
| **Singleton** | Ensure a class has exactly one instance |

### Structural — how objects are composed

| Pattern | One-line purpose |
|---|---|
| **Adapter** | Convert one interface into another that clients expect |
| Bridge | Decouple abstraction from implementation |
| **Composite** | Treat individual objects and compositions uniformly (tree structures) |
| **Decorator** | Add responsibilities to objects dynamically by wrapping |
| **Facade** | Provide a simple interface to a complex subsystem |
| Flyweight | Share fine-grained objects to reduce memory |
| **Proxy** | Control access to another object |

### Behavioral — how objects communicate

| Pattern | One-line purpose |
|---|---|
| Chain of Responsibility | Pass requests along a chain of handlers |
| **Command** | Encapsulate a request as an object |
| Interpreter | Define a grammar for a language |
| **Iterator** | Provide sequential access to elements without exposing internals |
| Mediator | Centralize complex communication between objects |
| Memento | Capture and restore object state |
| **Observer** | Notify many objects of state changes in one |
| **State** | Let an object change its behavior when its internal state changes |
| **Strategy** | Define a family of algorithms; make them interchangeable |
| **Template Method** | Define algorithm skeleton; let subclasses fill in the steps |
| Visitor | Add new operations to objects without changing their classes |

You are not expected to memorize this table. Its purpose is orientation: when you encounter a problem later in the course, you will already know roughly which *family* to look in.

---

## Exercise — Introduce an abstraction

Open the `src/` skeleton files. The starting program is a three-layer reporter:

`Main` → `ReportService` → `ConsoleReportWriter`

`Main` calls `ReportService.generate()`, which builds a report string and delegates to `ConsoleReportWriter.write()` to print it. All source-code dependencies follow the flow of control: `Main` names `ReportService`, and `ReportService` names `ConsoleReportWriter`.

> **Heads-up:** this project does **not compile** when you first open it. `Main` already passes a `ReportWriter` to `ReportService`, but `ReportService` still asks for a `ConsoleReportWriter`. That compile error is the exercise — Step 2 fixes it.

### Step 1 — sketch the dependency diagram (~5 min)

On paper (or in a text file), draw a class diagram showing the three classes and their current dependency arrows. Mark the flow-of-control direction alongside.

### Step 2 — introduce the abstraction (~15 min)

The `ReportWriter` interface is already declared for you — read it. Then follow the `// TODO:` comments in `ReportService.java` so that `ReportService` depends on the **interface** `ReportWriter`, not on `ConsoleReportWriter` directly.

Run it from the session's `src/` folder with `javac -d out *.java && java -cp out Main`. Expected output:
```
=== Monthly Report ===
Revenue: $12,400
Expenses: $8,200
Net: $4,200
```

### Step 3 — redraw the diagram (~5 min)

Redraw the dependency diagram after your change. Where do the arrows now point relative to the flow of control?

---

## Recap

- Three paradigms = three disciplines that *remove* capabilities: goto, function pointers, assignment.
- UML class, sequence, and dependency diagrams are the three tools we use throughout this course.
- **Source-code dependency** ≠ **flow of control**. Inserting an interface can make them point opposite directions — this is dependency inversion.
- The GoF catalog groups 23 patterns into creational, structural, and behavioral families.

## Glossary

| Term | Meaning |
|---|---|
| Paradigm | A programming discipline that removes a capability to make programs safer |
| Source-code dependency | A compile-time reference: file A must `import`/`use` file B |
| Flow of control | Which object calls which at runtime |
| Dependency inversion | A source-code dependency pointing opposite to the flow of control, enabled by an interface |
| Creational pattern | Abstracts object creation |
| Structural pattern | Composes classes or objects into larger structures |
| Behavioral pattern | Algorithms and assignment of responsibilities between objects |

## Take it home

Pick any three-class chain in a codebase you know. Draw the dependency diagram and the flow-of-control arrow. Are they parallel? If yes, identify the interface you would introduce to invert one dependency — what would it be called, and which method would it declare?
