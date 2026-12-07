# 3. SRP & OCP: The Single Responsibility and Open-Closed Principles

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Complete sessions 1 and 2. SRP and OCP are the first two of the five SOLID principles. They build on the dependency-inversion vocabulary from session 2.

**By the end you'll be able to:**
- State the SRP accurately — it is *not* "do one thing."
- Identify SRP violations by their two symptoms: accidental duplication and merge conflicts.
- Apply the SRP by splitting a god-class into separate classes per actor.
- State the OCP and explain why it follows from applying the SRP + dependency inversion.
- Recognize when an architecture protects high-level components from low-level changes.

---

## SRP — The Single Responsibility Principle

### What it actually says

The SRP is the most misunderstood SOLID principle because of its name. Programmers read "single responsibility" and assume it means *a module should do one thing*. That is a useful rule for small functions, but it is **not** the SRP.

The correct formulation:

> "A module should be responsible to one, and only one, **actor**."

An **actor** is a group of people who have the same reason to request a change. "Users," "accounting team," and "DBA team" are all distinct actors. A module violates the SRP when it is responsible to more than one of them — because two actors can pull it in different directions.

Cohesion points here too: *cohesion is the force that binds together the code responsible to a single actor.* The SRP says keep cohesive code together and separate code that belongs to different actors.

### Symptom 1 — Accidental duplication

![The Employee class and the three actors it answers to: CFO, COO and CTO](./assets/srp-employee-class.png)

Consider an `Employee` class with three methods:
- `calculatePay()` — specified by the accounting team (answers to the **CFO**)
- `reportHours()` — used by HR (answers to the **COO**)
- `save()` — used by the DBA team (answers to the **CTO**)

This class violates the SRP. It answers to three different actors.

The damage is subtle. Both `calculatePay()` and `reportHours()` need to know how many *regular* (non-overtime) hours an employee worked. A developer extracts a shared helper, `regularHours()`:

![Shared regularHours algorithm](./assets/srp-shared-algorithm.png)

Now the CFO's team asks for a tweak to overtime calculation. A developer modifies `regularHours()` and tests it against `calculatePay()` — the tests pass. But `reportHours()` **also calls `regularHours()`** and is now silently broken. HR's timesheet reports start showing wrong numbers. Nobody notices until the COO is furious and the damage to the budget is real.

The root cause: code that *different actors depend on* lives in the same place.

The tell is whose signature is on the change request. If the CFO asks you to change `calculatePay()` and the COO asks you to change `reportHours()`, those are two different actors on the same class. The next time both ask simultaneously, you're editing the same file for unrelated reasons — and one of you will break the other's code. SRP is really about **avoiding accidental coupling between actors**.

> **Pause.** Without looking at the next section, sketch a fix. Where would you move `regularHours()`?

> **Pause.** Think about the last time you made a small change and broke something unrelated. Was the "something unrelated" serving a different actor? What would you have had to separate to prevent it?

### Symptom 2 — Merges

A single `Employee` class means two developers from two teams both editing `Employee.java` at the same time — one adding a column for HR, one fixing a calculation for CFO. A merge is required. Merges are risky: if both developers edited a method that turned out to touch shared code, the merge can silently introduce bugs. The risk is not in the merge tool; it is in the SRP violation that put two actors' code in the same file.

### The fix — separate code by actor

![Three classes that do not know about each other](./assets/srp-separated-classes.png)

Move each method to its own class, sharing a methodless `EmployeeData` data structure:

- `PayCalculator` — owns `calculatePay()` and `regularHours()` for pay purposes
- `HourReporter` — owns `reportHours()` with its own calculation of regular hours (or a different one, as the two actors may want different rules)
- `EmployeeSaver` — owns `save()`
- `EmployeeData` — a plain data record with no methods

Each class is now a *scope*: private helper methods stay invisible outside it. The three classes know nothing about each other.

The downside: there are now three classes to create and keep track of. A common answer is a small **Facade** in front of them — one object callers talk to, which holds very little code and just delegates to the three classes. (You will meet Facade properly in session 9.)

![An EmployeeFacade that delegates to PayCalculator, HourReporter and EmployeeSaver](./assets/srp-facade.png)

> **Pause.** The fix means three classes where there was one. A skeptic says "that's more complexity." How would you answer? Think about the bug scenario: does having three classes prevent the `regularHours` bug? Why?

---

## OCP — The Open-Closed Principle

### Definition

Coined by Bertrand Meyer in 1988:

> "A software artifact should be open for extension but closed for modification."

*Open for extension* means you can add new behavior. *Closed for modification* means you do so without touching the artifact that already works. The apparent contradiction resolves when you realize that new behavior is delivered through a new class that depends on an abstraction — the existing class never needs to change.

Session 1 gave you the intuition: `Duck` never changed when new flying behaviors were added. The `FlyBehavior` interface is the abstraction that makes `Duck` closed for modification but open for extension.

Session 7 (Decorator) gives you a full structural pattern built entirely around OCP.

### A thought experiment

A system displays a financial summary on a web page with negative numbers in red. A stakeholder then asks for the same summary as a paginated, black-and-white printed report with page headers, column labels, and parentheses around negative numbers.

How much existing code must change?

A bad architecture changes almost everything — the calculation logic is entangled with the presentation logic. A good architecture changes almost nothing, because the two responsibilities were already separate.

Apply SRP first: separate *calculating the reportable data* from *formatting and delivering it*. Then organize the resulting components' dependencies so that higher-level components are protected from changes in lower-level ones.

The key rule (stated twice because it matters):

> **If component A should be protected from changes in component B, then component B should depend on component A.**

The component that contains the business rules — the `Interactor` — should be the most protected. The view renderers (web page, print formatter) are the least protected; they change the most often. So:

![The component graph: Views point at Presenters, Presenters at the Controller, and the Controller and the Database at the Interactor](./assets/ocp-unidirectional-components.png)

Every arrow is one-way, and every chain of arrows ends at the Interactor: Views → Presenters → Controller → Interactor, and Database → Interactor. Nothing points out of the Interactor, so a change in the View does not ripple up to it.

A financial report system makes the OCP concrete: the business logic calculates the report. The UI renders it on screen. The printer formats it for paper. If the financial calculator depended on the UI and the printer, then a change to the UI or printer could force us to reopen the financial calculator. OCP says: make the calculator independent of both — the UI and printer depend on the calculator's interfaces, not the other way around.

Here is the same system drawn two ways. First, applying the SRP: one responsibility calculates the reportable data, two others present it.

![Applying the SRP: financial data flows into one analyzer, whose report data feeds a web reporter and a print reporter](./assets/ocp-applying-srp.png)

Then the classes, grouped into components. Read the arrows: each double line is crossed in **one direction only**. Not every arrow lands on the Interactor (the Presenters point at the Controller, the Views at the Presenters), but keep following any arrow and you always end up there.

![The classes partitioned into components: Controller, Interactor, Database, Presenters and Views](./assets/ocp-classes-and-components.png)

This is the OCP at the architectural level: separate things by how/why/when they change; arrange dependencies so high-level policy is shielded from low-level volatility.

> **Pause.** Why is it good for the financial calculator to be "insulated" from changes in the UI? What test would break if the calculator imported the UI code?

> **Pause.** In the current SimUDuck design, if you add a new `FlyBehavior` (`FlyRocketPowered`), which classes must change? Does the `Duck` class change? Does any existing `FlyBehavior` change? What does your answer tell you about whether `Duck` conforms to the OCP?

---

## Exercise — Refactor an SRP-violating Employee

Open this exercise project in IntelliJ. `Employee.java` is a god-class that violates the SRP: `calculatePay()`, `reportHours()`, and `save()` all live in the same class, and both pay and reporting share a `regularHours()` helper.

### Step 1 — spot the actors (~5 min)

Read `Employee.java`. Write (as a comment or on paper) which actor each method answers to and why.

### Step 2 — split the class (~25 min)

Fill in the `// TODO:` comments in `PayCalculator.java`, `HourReporter.java`, and `EmployeeSaver.java`. Each class receives an `EmployeeData` in its constructor and owns the method(s) relevant to its actor.

- `PayCalculator`: owns `calculatePay()`. Calculate pay as `regularHours * hourlyRate`. The regular-hours rule for payroll: any hours over 8 per day are overtime; for simplicity assume a single `hoursWorked` value — regular hours = `min(hoursWorked, 8)`.
- `HourReporter`: owns `reportHours()`. The regular-hours rule for reporting: HR wants total hours worked (no overtime split). `reportHours()` returns a formatted string: `"<name>: <hours>h"`.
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

- **SRP**: a module should be responsible to one, and only one, **actor**. Symptoms of violation: accidental duplication (shared helpers silently serving different masters) and merge conflicts.
- Fix: move code that different actors depend on into separate classes, sharing plain data structures.
- **OCP**: open for extension, closed for modification. Achieved by separating responsibilities (SRP) and then arranging dependencies so high-level components are not changed by low-level ones.
- Rule: if A must be protected from B, make B depend on A.

## Glossary

| Term | Meaning |
|---|---|
| Actor | A group of stakeholders with the same reason to request a change |
| SRP | A module should be responsible to one, and only one, actor |
| God-class | A class that answers to more than one actor and has too many reasons to change |
| OCP | Open for extension, closed for modification |
| Protected component | A component that other components depend on, so its own source is shielded from changes in dependents |

## Take it home

Find a class in a codebase you use that has more than three public methods. List the methods. For each, identify the actor who would request a change to it. If you find two or more distinct actors, you have found an SRP violation. Write one paragraph describing what would happen if both actors requested changes in the same sprint.
