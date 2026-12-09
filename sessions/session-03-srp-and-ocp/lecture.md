# 3. The Single Responsibility Principle and the Open-Closed Principle

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Complete sessions 1 and 2. Today's two principles build on the idea from session 2 that *the direction of a dependency* is something you can choose.

**By the end you'll be able to:**
- Say what the word SOLID stands for, and what the **S** and the **O** mean.
- State the Single Responsibility Principle correctly — it is *not* "a class should do one thing."
- Spot a class that breaks the Single Responsibility Principle by its two symptoms: accidental duplication and merge conflicts.
- Fix such a class by splitting it into one class per group of people it serves.
- State the Open-Closed Principle and explain how it follows from the Single Responsibility Principle plus choosing the direction of dependencies.

---

## Start here — what is SOLID?

### A principle is a rule of thumb

A **design principle** is a rule of thumb for arranging code so it stays easy to change. It is not a library or a piece of code you install. It is advice you follow while you decide *which class a method goes in* and *which class is allowed to know about which other class*.

Robert C. Martin (often called "Uncle Bob") collected five of these rules. Around 2004, Michael Feathers noticed that if the five were put in a certain order, their first letters spell the word **SOLID**. The name stuck.

### The five letters

| Letter | Full name | One-line idea in plain words |
|---|---|---|
| **S** | **Single Responsibility** Principle | A class should serve one group of people, so only one group can ask you to change it. |
| **O** | **Open-Closed** Principle | Add new behavior by *adding* new code, not by *editing* code that already works. |
| L | Liskov Substitution Principle | A child class must be usable anywhere its parent class is expected. |
| I | Interface Segregation Principle | Do not force a class to depend on methods it does not use. |
| D | Dependency Inversion Principle | Important business code should not depend on low-level details like the database. |

You do not need to remember L, I and D yet. This lesson is about **S** and **O**.

### What SOLID is for

*Clean Architecture* (Part III) says these principles aim for code that:
- tolerates change,
- is easy to understand, and
- can be reused in more than one system.

All five rules come back to the same worry from session 1: **software keeps changing, and a bad structure makes every change expensive.**

### A note on short names

Books and job interviews often shorten the names to three letters: **SRP** (Single Responsibility Principle) and **OCP** (Open-Closed Principle). You will see these in the *Clean Architecture* chapter titles. In this lesson we mostly write the names out in full.

> **Pause.** Before reading on, guess: what do you think "single responsibility" means? Write your guess down. We will check it in the next section.

---

## S — The Single Responsibility Principle

### Two words first: *module* and *actor*

- A **module** here just means a source file — in Java, usually one class.
- An **actor** is a *group of people* who want the program changed for the same reason. "The accounting team" is one actor. "The Human Resources team" is another. "The database team" is a third.

### What it actually says

The name tricks most programmers. They read "single responsibility" and assume it means *a class should do only one thing*. That is a good rule for small **functions**, but it is **not** this principle.

The book's wording:

> "A module should be responsible to one, and only one, **actor**."

In plain words: **ask "who would ask me to change this class?" If the answer is two different groups of people, the class is doing too much.** Two groups can pull one class in two different directions, and a change for one group can break the other.

You may also hear the older wording: *"A module should have one, and only one, reason to change."* It means the same thing — the "reason to change" is a group of people asking for it.

### Symptom 1 — Accidental duplication

![The Employee class and the three actors it answers to: CFO, COO and CTO](./assets/srp-employee-class.png)

The diagram uses three job titles. Each is the boss of one team:

| Job title in the diagram | Full title | Team they lead |
|---|---|---|
| CFO | Chief Financial Officer | Accounting — pays people |
| COO | Chief Operating Officer | Human Resources — tracks working hours |
| CTO | Chief Technology Officer | Database administrators — store the data |

Consider an `Employee` class with three methods:
- `calculatePay()` — asked for by the accounting team (answers to the **CFO**)
- `reportHours()` — used by the Human Resources team (answers to the **COO**)
- `save()` — used by the database team (answers to the **CTO**)

This class breaks the Single Responsibility Principle: it answers to three different groups of people.

The damage is subtle. Both `calculatePay()` and `reportHours()` need to know how many *regular* (non-overtime) hours an employee worked. A developer avoids repeating code by pulling out a shared helper method, `regularHours()`:

![Shared regularHours algorithm](./assets/srp-shared-algorithm.png)

Now the accounting team asks for a tweak to the overtime calculation. A developer changes `regularHours()` and tests it against `calculatePay()` — the tests pass. But `reportHours()` **also calls `regularHours()`**, and is now silently broken. Human Resources' timesheet reports start showing wrong numbers. Nobody notices until the reports have been wrong for months.

The root cause: code that *different groups of people depend on* lives in the same place.

A quick way to spot this: look at who asked for each change. If accounting asks you to change `calculatePay()` and Human Resources asks you to change `reportHours()`, two different groups depend on the same class. Sooner or later a change for one group breaks the other.

> **Pause.** Without looking at the next section, sketch a fix. Where would you move `regularHours()`?

> **Pause.** Think about the last time you made a small change and broke something unrelated. Was the "something unrelated" serving a different group of people? What would you have had to separate to prevent it?

### Symptom 2 — Merges

Two developers from two teams both edit `Employee.java` in the same week — one adds a field for Human Resources, one fixes a calculation for accounting. Git now needs a **merge** to combine their work. Merges are risky: if both edits touched shared code, the merge can quietly introduce a bug. The problem is not Git. The problem is that two groups' code was put in the same file.

### The fix — one class per group of people

![Three classes that do not know about each other](./assets/srp-separated-classes.png)

Move each method into its own class. They all share a plain `EmployeeData` object that only holds data (fields, no methods):

- `PayCalculator` — owns `calculatePay()` and its own `regularHours()` for pay
- `HourReporter` — owns `reportHours()` with its own idea of regular hours (the two teams may want different rules)
- `EmployeeSaver` — owns `save()`
- `EmployeeData` — just the data: name, hourly rate, hours worked

Each class keeps its helper methods `private`, so other classes cannot call them. The three classes do not know about each other. A change for accounting can now only touch `PayCalculator`.

The downside: callers now have three classes to create and keep track of. A common answer is a small **Facade** in front of them — one object that callers talk to, which holds very little code and just passes each call to the right class. (You will meet the Facade pattern properly in session 9.)

![An EmployeeFacade that delegates to PayCalculator, HourReporter and EmployeeSaver](./assets/srp-facade.png)

> **Pause.** The fix means three classes where there was one. A skeptic says "that's more complexity." How would you answer? Think about the bug story: does having three classes prevent the `regularHours()` bug? Why?

---

## O — The Open-Closed Principle

### What it says

Bertrand Meyer wrote it in 1988:

> "A software artifact should be open for extension but closed for modification."

Break it into its two halves:
- **Open for extension** — you can *add* new behavior.
- **Closed for modification** — you add it *without editing* the code that already works.

That sounds impossible at first: how do you add behavior without editing anything? The trick is to add a **new class** that plugs into an **interface** the old code already uses. The old code talks to the interface, so it never needs to change.

You have already seen this in session 1. When we added new ways of flying, the `Duck` class did not change. `Duck` only knows the `FlyBehavior` interface, so a new class that implements `FlyBehavior` plugs in without editing `Duck`. That is the Open-Closed Principle.

Session 7 (the Decorator pattern) shows a whole pattern built around this idea.

### A thought experiment

A program shows a financial summary on a web page, with negative numbers in red. Then someone asks for the same summary as a printed report: black and white, split into pages, with page headers, column labels, and negative numbers in brackets.

How much existing code must change?

- **Bad design:** the calculations and the web page are tangled together, so almost everything changes.
- **Good design:** calculating and displaying were already separate, so almost nothing changes — you add a new printer part.

So the first step is the Single Responsibility Principle again: separate *calculating the numbers* from *displaying them*.

![Applying the SRP: financial data flows into one analyzer, whose report data feeds a web reporter and a print reporter](./assets/ocp-applying-srp.png)

One part calculates the report data. Two separate parts display it: one for the web, one for print. Adding print did not touch the calculator.

### The second step — choose which way the arrows point

Recall from session 2: an arrow from A to B means *A knows about B* (A depends on B). If B changes, A may have to change too.

That gives the key rule:

> **If A should be protected from changes in B, then B should depend on A — not the other way round.**

The book then groups the classes into parts called **components**. The names are new, so here is what each one does:

| Component | What it does in this example |
|---|---|
| **Interactor** | Holds the business rules — the actual financial calculations. The most important part. |
| **Controller** | Receives the request ("give me the report") and passes it to the Interactor. |
| **Presenter** | Takes the results and prepares them for display (for example, formats negative numbers). |
| **View** | Shows the prepared data — the web page or the printed page. |
| **Database** | Stores and loads the financial data. |

Here are those components and the arrows between them. Each box is one component (the small icon with two tabs on each box is just the UML symbol for "a component"):

![The component graph: Views point at Presenters, Presenters at the Controller, and the Controller and the Database at the Interactor](./assets/ocp-unidirectional-components.png)

Follow any arrow chain and it ends at the Interactor: View → Presenter → Controller → Interactor, and Database → Interactor. **No arrow leaves the Interactor.** So changing the web page, the printer, or the database can never force a change in the business rules.

Why protect the Interactor most? Because the business rules are the most important part and change least often. Web pages and print layouts change all the time.

> **Pause.** Look at the arrow between the Database and the Interactor. The Interactor is the one that *reads* the data, so you might expect the Interactor to point at the Database. Why does the arrow go the other way?

### Zooming in — the classes inside each component

Here is the same design with the classes drawn inside each component:

![The classes partitioned into components: Controller, Interactor, Database, Presenters and Views](./assets/ocp-classes-and-components.png)

Each double line is a border between components. Look at the arrows that cross a border: each border is crossed in **one direction only** — the same directions as in the simple picture above.

This picture answers the Database puzzle. Inside the Interactor there is an interface, **Financial Data Gateway** (marked `<I>`). The Interactor only talks to that interface. In the Database component, **Financial Data Mapper** implements it — that is the hollow-triangle arrow from session 2. So the source-code arrow points from the Database to the Interactor, even though at runtime the Interactor asks the database for data. It is the same trick as the dependency-inversion diagram in session 2, and session 5 covers it in depth.

You do not need to understand every other box today. `<I>` marks an interface and `<DS>` marks a plain data structure; the rest are more of the same idea.

That is the Open-Closed Principle at a bigger scale:
1. Separate code by *who* asks for changes and *why* (the Single Responsibility Principle).
2. Point the dependency arrows so the important code is shielded from the code that changes often.

> **Pause.** Why is it good for the financial calculations to be shielded from changes to the web page? What test would break if the calculation code imported the web page code?

> **Pause.** In the SimUDuck design from session 1, if you add a new flying behavior (`FlyRocketPowered`), which classes must change? Does the `Duck` class change? Does any existing `FlyBehavior` class change? What does your answer tell you about whether `Duck` follows the Open-Closed Principle?

---

## Exercise — Split the Employee class

Open this exercise project in IntelliJ. `Employee.java` is a "god class" — a class that does too much and serves too many groups. `calculatePay()`, `reportHours()`, and `save()` all live in the same class, and pay and reporting share a `regularHours()` helper.

### Step 1 — find the groups of people (~5 min)

Read `Employee.java`. Write (as a comment or on paper) which team each method serves and why.

### Step 2 — split the class (~25 min)

Fill in the `// TODO:` comments in `PayCalculator.java`, `HourReporter.java`, and `EmployeeSaver.java`. Each class receives an `EmployeeData` in its constructor and owns the method(s) for its team.

- `PayCalculator`: owns `calculatePay()`. Pay = `regularHours * hourlyRate`. The accounting rule for regular hours: anything over 8 hours is overtime, so regular hours = `min(hoursWorked, 8)`.
- `HourReporter`: owns `reportHours()`. Human Resources wants the *total* hours worked (no overtime split). `reportHours()` returns a string like `"<name>: <hours>h"`.
- `EmployeeSaver`: owns `save()`. For this exercise, `save()` just prints `"Saving employee: <name>"`.

Press ▶ next to `main` in `Main.java` in IntelliJ. Expected output:
```
Pay for Alice: $80.00
Alice: 10h
Saving employee: Alice
```

### Step 3 — note what didn't change (~2 min)

`EmployeeData.java` and `Main.java` already exist. Did you need to change either? What does that tell you?

---

## Recap

- **SOLID** is five design rules. This lesson covered **S** = Single Responsibility and **O** = Open-Closed.
- **Single Responsibility Principle:** a class should answer to one group of people (one *actor*). Warning signs: a shared helper that quietly serves two groups, and two teams editing the same file.
- **Fix:** split the class into one class per group, sharing a plain data object.
- **Open-Closed Principle:** add new behavior by adding new code, not by editing working code. You get there by first separating responsibilities, then pointing dependencies so important code is not changed by less important code.
- Rule: if A must be protected from changes in B, make B depend on A.

## Glossary

| Term | Meaning |
|---|---|
| SOLID | Five design principles; the first letters spell the word |
| Design principle | A rule of thumb for arranging code so it stays easy to change |
| Module | A source file; in Java, usually one class |
| Actor | A group of people who want the program changed for the same reason |
| Single Responsibility Principle (SRP) | A module should be responsible to one, and only one, actor |
| God class | A class that does too much and answers to more than one actor |
| Open-Closed Principle (OCP) | Open for extension (you can add behavior), closed for modification (without editing working code) |
| Component | A group of classes that are built and released together |
| Interactor | The component holding the business rules; the most protected part |

## Take it home

Find a class in a codebase you use that has more than three public methods. List the methods. For each, write down which group of people would ask for a change to it. If you find two or more different groups, the class breaks the Single Responsibility Principle. Write one paragraph describing what would happen if both groups asked for changes in the same week.
