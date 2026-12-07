---
layout: section
---

# 3. SRP & OCP

---
layout: default
---

# Learning Objectives

<v-click>

- State the SRP accurately: **one actor**, not "one thing"

</v-click>
<v-click>

- Identify SRP violations by **accidental duplication** and **merge** symptoms

</v-click>
<v-click>

- Split a god-class into **separate classes per actor**

</v-click>
<v-click>

- State the OCP and explain how **dependency direction protects** high-level policy

</v-click>

---
layout: statement
---

> "A module should be responsible to one, and only one, **actor**."
>
> — Robert C. Martin, *Clean Architecture*

---
layout: default
---

# SRP — What It Actually Says

It does **not** say "a class should do only one thing". That rule is for functions.

It says: a module should have **one reason to change** — and reasons to change are **people**.

- An **actor** is a group of people who want the system to change in the same way
- The CFO's staff, the COO's staff and the CTO's staff are three actors
- When one class serves two actors, a change for one can break the other

The question to ask of any class: *who would ask me to change this?* If the answer is two different groups, split it.

---
layout: default
---

# The Employee Problem

<img :src="'/srp-employee-class.png'" style="max-height: 140px; margin: 0 auto;" />

One class. Three methods. **Three different actors.**

| Method | Actor |
|---|---|
| `calculatePay()` | CFO / Accounting |
| `reportHours()` | COO / HR |
| `save()` | CTO / DBA team |

---
layout: default
---

# Symptom 1 — Accidental Duplication

<img :src="'/srp-shared-algorithm.png'" style="max-height: 200px; margin: 0 auto;" />

`calculatePay()` and `reportHours()` both call `regularHours()`.

CFO requests a tweak → developer changes `regularHours()` → tests pass for CFO → **HR's reports are now silently wrong**.

---
layout: default
---

# Pause — Discuss

> Without looking at the next section, sketch a fix. Where would you move `regularHours()`?

---
layout: default
---

# The Fix — Separate by Actor

<img :src="'/srp-separated-classes.png'" style="max-height: 200px; margin: 0 auto;" />

Three classes. Zero shared helpers. Methodless `EmployeeData` shared as data only.

**Symptom 2 — Merges**: if two developers edit the same file for different actors, a merge is required. Separate files eliminate the collision.

---
layout: default
---

# The Fix in Java

```java
public class PayCalculator {              // answers to the CFO
    private EmployeeData data;
    public PayCalculator(EmployeeData data) { this.data = data; }

    public double calculatePay() { return data.hourlyRate * regularHours(); }

    private int regularHours() {          // its OWN copy of the rule
        return Math.min(data.hoursWorked, 8);
    }
}

public class HourReporter {               // answers to the COO
    private EmployeeData data;
    public HourReporter(EmployeeData data) { this.data = data; }

    public String reportHours() { return data.name + ": " + data.hoursWorked + "h"; }
}
```

A change for the CFO can no longer break the COO's report.

---
layout: default
---

# Pause — Discuss

> The fix means three classes where there was one. A skeptic says "that's more complexity." How would you answer? Think about the bug scenario: does having three classes prevent the `regularHours` bug? Why?

---
layout: default
---

# Too Many Classes? Add a Facade

<img :src="'/srp-facade.png'" style="max-height: 260px; margin: 0 auto;" />

`EmployeeFacade` holds almost no code. It creates the three classes and delegates to them.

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

# OCP — The Financial Report Thought Experiment

System: scrollable web summary with negative numbers in red.  
New requirement: same data as a **paginated black-and-white printed report**.

How much existing code must change?

**Bad architecture**: calculation and presentation entangled → change almost everything.  
**Good architecture**: responsibilities separated → change almost nothing.

---
layout: image
image: /ocp-applying-srp.png
backgroundSize: contain
---

---
layout: image
image: /ocp-classes-and-components.png
backgroundSize: contain
---

---
layout: default
---

# OCP — Dependency Direction Protects

<img :src="'/ocp-unidirectional-components.png'" style="max-height: 230px; margin: 0 auto;" />

> If component **A** must be protected from **B**, then **B depends on A**.

The **Interactor** (business rules) is protected from Presenters, Views, Controller, and Database — every chain of arrows *ends* at it, and none leaves it.

---
layout: default
---

# Pause — Discuss

> In the current SimUDuck design, if you add a new `FlyBehavior` (`FlyRocketPowered`), which classes must change? Does the `Duck` class change? Does any existing `FlyBehavior` change? What does your answer tell you about whether `Duck` conforms to the OCP?

---
layout: default
---

# OCP in Code — You Have Already Done It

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

# SRP vs OCP — Two Sides of One Coin

**SRP** asks: *who can make me change?*

Separate code so each class has exactly **one actor** who can legitimately request a change.

::right::

**OCP** asks: *how do I add behavior without changing what works?*

Organize dependencies so high-level policy is **shielded** from low-level volatility.

Both are solved by the same mechanism: **abstractions that decouple actors from implementations**.

---
layout: section
---

# Exercise

## Refactor the Employee god-class

---
layout: default
---

# Exercise — Split Employee by Actor

Open the exercise project in IntelliJ. `Employee.java` is the SRP-violating god-class (read it, don't change it).

**Step 1** (~5 min): identify which actor each method answers to.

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

- **SRP** = responsible to one actor. Symptoms: shared helpers that silently serve different masters; risky merge collisions.
- **Fix**: split god-classes into per-actor classes sharing plain data structures.
- **OCP** = open for extension, closed for modification. Achieved by separating responsibilities, then arranging dependencies so high-level components shield themselves from lower-level change.
- Rule: **if A is protected from B, make B depend on A**.
