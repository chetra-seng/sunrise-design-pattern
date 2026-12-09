---
layout: section
---

# 3. Single Responsibility & Open-Closed

The **S** and the **O** in SOLID

---
layout: default
---

# Learning Objectives

<v-click>

- Say what **SOLID** stands for, and what **S** and **O** mean

</v-click>
<v-click>

- State the Single Responsibility Principle correctly: **one group of people**, not "one thing"

</v-click>
<v-click>

- Spot a class that breaks it by **accidental duplication** and **merge** symptoms

</v-click>
<v-click>

- Split a "god class" into **one class per group of people**

</v-click>
<v-click>

- State the Open-Closed Principle and explain how **arrow direction protects** important code

</v-click>

---
layout: default
---

# Start Here — What Is SOLID?

A **design principle** = a rule of thumb for arranging code so it stays easy to change.

Robert C. Martin ("Uncle Bob") collected five. Their first letters spell **SOLID**.

| Letter | Full name | Plain words |
|---|---|---|
| **S** | **Single Responsibility** | A class serves one group of people |
| **O** | **Open-Closed** | Add behavior by adding code, not editing it |
| L | Liskov Substitution | A child class works wherever its parent does |
| I | Interface Segregation | Don't depend on methods you don't use |
| D | Dependency Inversion | Business code doesn't depend on details |

Books shorten them to **SRP** and **OCP**. We'll mostly write them in full.

---
layout: default
---

# Two Words First

**Module** — a source file. In Java, usually one class.

**Actor** — a *group of people* who want the program changed for the same reason.

- The accounting team → one actor
- The Human Resources team → another actor
- The database team → a third actor

<br>

> **Pause.** Guess: what does "single responsibility" mean? Write it down.

---
layout: statement
---

> "A module should be responsible to one, and only one, **actor**."
>
> — Robert C. Martin, *Clean Architecture*

---
layout: default
---

# S — What It Actually Says

It does **not** say "a class should do only one thing". That rule is for functions.

It says: only **one group of people** should be able to ask you to change a class.

- When one class serves two groups, a change for one can break the other

The question to ask of any class: *who would ask me to change this?*  
If the answer is two different groups, split it.

---
layout: default
---

# The Employee Problem

<img :src="'/srp-employee-class.png'" style="max-height: 140px; margin: 0 auto;" />

One class. Three methods. **Three different groups of people.**

| Method | Team | Their boss |
|---|---|---|
| `calculatePay()` | Accounting | CFO — Chief Financial Officer |
| `reportHours()` | Human Resources | COO — Chief Operating Officer |
| `save()` | Database team | CTO — Chief Technology Officer |

---
layout: default
---

# Symptom 1 — Accidental Duplication

<img :src="'/srp-shared-algorithm.png'" style="max-height: 200px; margin: 0 auto;" />

`calculatePay()` and `reportHours()` both call the shared helper `regularHours()`.

Accounting asks for a tweak → developer changes `regularHours()` → accounting's tests pass → **Human Resources' reports are now silently wrong**.

---
layout: default
---

# Pause — Discuss

> Without looking at the next section, sketch a fix. Where would you move `regularHours()`?

---
layout: default
---

# The Fix — One Class per Group

<img :src="'/srp-separated-classes.png'" style="max-height: 200px; margin: 0 auto;" />

Three classes that don't know about each other. `EmployeeData` holds only data (fields, no methods).

**Symptom 2 — Merges**: two teams editing the same file in the same week → Git needs a merge → risk of a hidden bug. Separate files, no collision.

---
layout: default
---

# The Fix in Java

```java
public class PayCalculator {              // serves accounting
    private EmployeeData data;
    public PayCalculator(EmployeeData data) { this.data = data; }

    public double calculatePay() { return data.hourlyRate * regularHours(); }

    private int regularHours() {          // its OWN copy of the rule
        return Math.min(data.hoursWorked, 8);
    }
}

public class HourReporter {               // serves Human Resources
    private EmployeeData data;
    public HourReporter(EmployeeData data) { this.data = data; }

    public String reportHours() { return data.name + ": " + data.hoursWorked + "h"; }
}
```

A change for accounting can no longer break the Human Resources report.

---
layout: default
---

# Pause — Discuss

> The fix means three classes where there was one. A skeptic says "that's more complexity." How would you answer? Think about the bug story: does having three classes prevent the `regularHours()` bug? Why?

---
layout: default
---

# Too Many Classes? Add a Facade

<img :src="'/srp-facade.png'" style="max-height: 260px; margin: 0 auto;" />

`EmployeeFacade` holds almost no code. It creates the three classes and passes each call to the right one. (Facade pattern: session 9.)

---
layout: statement
---

> "A software artifact should be open for extension  
> but closed for modification."
>
> — Bertrand Meyer, 1988

---
layout: default
---

# O — What It Says

**Open for extension** → you can *add* new behavior.

**Closed for modification** → *without editing* code that already works.

<br>

How? Add a **new class** that plugs into an **interface** the old code already uses.  
The old code only knows the interface, so it never changes.

You did this in session 1: new flying behaviors, and `Duck` never changed.

---
layout: default
---

# The Financial Report Thought Experiment

Program: financial summary on a web page, negative numbers in red.  
New request: the same data as a **printed report** — black and white, split into pages.

How much existing code must change?

**Bad design**: calculations and web page tangled together → change almost everything.  
**Good design**: calculating and displaying already separate → change almost nothing.

Step 1 is the Single Responsibility Principle again: separate *calculating* from *displaying*.

---
layout: image
image: /ocp-applying-srp.png
backgroundSize: contain
---

---
layout: default
---

# Step 2 — Choose Which Way the Arrows Point

Arrow from A to B = *A knows about B*. If B changes, A may have to change.

> If **A** must be protected from changes in **B**, then **B depends on A**.

| Component | What it does here |
|---|---|
| **Interactor** | The business rules — the financial calculations. Most important. |
| **Controller** | Receives the request, passes it to the Interactor |
| **Presenter** | Prepares results for display (e.g. formats negative numbers) |
| **View** | Shows the page — web or print |
| **Database** | Stores and loads the data |

---
layout: default
---

# Every Arrow Ends at the Interactor

<img :src="'/ocp-unidirectional-components.png'" style="max-height: 230px; margin: 0 auto;" />

View → Presenter → Controller → Interactor, and Database → Interactor.

**No arrow leaves the Interactor.** Changing the web page, printer or database can never force a change in the business rules.

---
layout: default
---

# Pause — Discuss

> The Interactor is the one that *reads* the data. So why does the arrow point from the **Database** to the **Interactor**, and not the other way round?

---
layout: image
image: /ocp-classes-and-components.png
backgroundSize: contain
---

---
layout: default
---

# Zooming In — The Database Puzzle

Double lines = borders between components. Each border is crossed in **one direction only**.

Inside the Interactor: **Financial Data Gateway** `<I>` — an interface.  
In the Database: **Financial Data Mapper** *implements* it (hollow triangle).

So the source-code arrow points Database → Interactor, even though at runtime the Interactor asks for the data.  
Same trick as session 2's dependency-inversion diagram; session 5 covers it in depth.

`<I>` = interface, `<DS>` = plain data structure. The other boxes: more of the same idea.

---
layout: default
---

# Pause — Discuss

> In the SimUDuck design from session 1, if you add a new flying behavior (`FlyRocketPowered`), which classes must change? Does the `Duck` class change? Does any existing `FlyBehavior` class change? What does your answer tell you about whether `Duck` follows the Open-Closed Principle?

---
layout: default
---

# Open-Closed in Code — You Have Already Done It

Session 1's ducks. A new requirement: a rocket-powered duck.

```java
public class FlyRocketPowered implements FlyBehavior {   // a NEW class
    public void fly() {
        System.out.println("I'm flying with a rocket!");
    }
}
```

```java
Duck model = new MallardDuck();
model.setFlyBehavior(new FlyRocketPowered());   // plugged in at runtime
model.performFly();
```

Existing classes changed: **none**. `Duck`, `MallardDuck`, `FlyWithWings`, `FlyNoWay` are untouched; the only new line is the one that plugs the rocket in.

`Duck` is **open** for extension (new behaviors) and **closed** for modification.

---
layout: two-cols
---

# S and O — Two Sides of One Coin

**S — Single Responsibility** asks: *who can make me change?*

Split code so each class has exactly **one group of people** who can ask for a change.

::right::

**O — Open-Closed** asks: *how do I add behavior without editing what works?*

Point the arrows so important code is **shielded** from code that changes often.

Both use the same tool: **interfaces that keep parts from knowing too much about each other**.

---
layout: section
---

# Exercise

## Split the Employee class

---
layout: default
---

# Exercise — One Class per Group

Open the exercise project in IntelliJ. `Employee.java` is the "god class" that serves three groups (read it, don't change it).

**Step 1** (~5 min): write which team each method serves.

**Step 2** (~25 min): fill in `PayCalculator.java`, `HourReporter.java`, `EmployeeSaver.java`.

Press ▶ next to `main` in `Main.java` in IntelliJ. Expected output:
```
Pay for Alice: $80.00
Alice: 10h
Saving employee: Alice
```

Note: `PayCalculator.regularHours()` uses `min(hoursWorked, 8)`.  
`HourReporter.reportHours()` uses *total* hours — a deliberate difference!

**Step 3** (~2 min): did you need to change `EmployeeData.java` or `Main.java`?

---
layout: default
---

# Recap

- **SOLID** = five design rules. This lesson: **S** = Single Responsibility, **O** = Open-Closed.
- **Single Responsibility**: a class answers to one group of people. Warning signs: a shared helper quietly serving two groups; two teams editing the same file.
- **Fix**: one class per group, sharing a plain data object.
- **Open-Closed**: add behavior by adding code, not editing working code. First separate responsibilities, then point the arrows so important code isn't changed by less important code.
- Rule: **if A must be protected from B, make B depend on A**.
