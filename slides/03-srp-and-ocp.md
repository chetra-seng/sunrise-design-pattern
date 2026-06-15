---
layout: section
---

# Session 3 — SRP & OCP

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

# The Employee Problem

<img src="../public/srp-employee-class.png" style="max-height: 200px; margin: 0 auto;" />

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

<img src="../public/srp-shared-algorithm.png" style="max-height: 200px; margin: 0 auto;" />

`calculatePay()` and `reportHours()` both call `regularHours()`.

CFO requests a tweak → developer changes `regularHours()` → tests pass for CFO → **HR's reports are now silently wrong**.

---
layout: image
image: ../public/srp-actors.png
backgroundSize: contain
---

---
layout: default
---

# The Fix — Separate by Actor

<img src="../public/srp-separated-classes.png" style="max-height: 200px; margin: 0 auto;" />

Three classes. Zero shared helpers. Methodless `EmployeeData` shared as data only.

**Symptom 2 — Merges**: if two developers edit the same file for different actors, a merge is required. Separate files eliminate the collision.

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
image: ../public/ocp-financial-report.png
backgroundSize: contain
---

---
layout: image
image: ../public/ocp-protection-hierarchy.png
backgroundSize: contain
---

---
layout: default
---

# OCP — Dependency Direction Protects

<img src="../public/ocp-unidirectional-components.png" style="max-height: 230px; margin: 0 auto;" />

> If component **A** must be protected from **B**, then **B depends on A**.

The **Interactor** (business rules) is protected from Presenters, Views, Controller, and Database — because all arrows point *toward* it.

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

Open `src/`. `Employee.java` is the SRP-violating god-class (read it, don't change it).

**Step 1** (~5 min): identify which actor each method answers to.

**Step 2** (~25 min): fill in `PayCalculator.java`, `HourReporter.java`, `EmployeeSaver.java`.

Expected output:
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
