---
layout: section
---

# Session 12 — Component Cohesion & Coupling

---
layout: default
---

# Learning Objectives

<v-click>

- Name and apply **REP, CCP, CRP** (cohesion principles)

</v-click>
<v-click>

- Name and apply **ADP, SDP, SAP** (coupling principles)

</v-click>
<v-click>

- Calculate the **instability metric** I = Fan-out / (Fan-in + Fan-out)

</v-click>
<v-click>

- Find cycles and propose how to break them

</v-click>

---
layout: default
---

# What is a Component?

The **smallest independently deployable unit**: a JAR, DLL, or gem.

Architecture at scale = deciding how components are assembled and what they depend on.

---
layout: default
---

# Why Component Design Matters

At class level, SOLID organises fields and methods.
At **component level**, we organise classes into deployable units.

<v-click>

**The questions:**
- Which classes belong in the same JAR?
- Which JARs should depend on which?

</v-click>
<v-click>

Same principles — bigger scope.

</v-click>

---
layout: default
---

# Cohesion: Which Classes Belong Together?

**REP** — Reuse/Release Equivalence: things grouped together must be releasable together.

**CCP** — Common Closure: gather classes that change for the *same reasons*. (SRP for components.)

**CRP** — Common Reuse: don't force users to depend on what they don't need. (ISP for components.)

---
layout: default
---

# REP Violation — Bad JAR Design

```java
// BAD: one JAR with unrelated things
com.company.everything
  ├── UserService.java       // user management
  ├── PaymentGateway.java    // payment processing
  ├── PdfRenderer.java       // PDF generation
  └── LoggerUtil.java        // logging utility
```

<v-click>

If you only need logging, you still import changes to `PaymentGateway` and `PdfRenderer`.

You pay a cost you did not earn. **REP violation.**

</v-click>

---
layout: default
---

# CCP Fix — Group by Reason to Change

```java
// GOOD: group by reason to change
com.company.payments   // changes when payment rules change
com.company.reports    // changes when report format changes
com.company.users      // changes when user management changes
com.company.logging    // changes when logging strategy changes
```

<v-click>

A payment rule change only forces recompile + redeploy of `com.company.payments`.

Other teams stay green. That is **CCP working correctly.**

</v-click>

---
layout: image
image: ./sessions/session-12-component-cohesion-coupling/assets/cohesion-tension-triangle.png
backgroundSize: contain
---

---
layout: default
---

# Coupling: How Should Components Depend?

**ADP** — Acyclic Dependencies: **no cycles** in the dependency graph.

<v-click>

**SDP** — Stable Dependencies: depend in the direction of **stability** (stable = many fans-in, few fans-out).

</v-click>
<v-click>

**SAP** — Stable Abstractions: the more stable a component, the **more abstract** it must be.

</v-click>

---
layout: image
image: ./sessions/session-12-component-cohesion-coupling/assets/component-cycle.png
backgroundSize: contain
---

---
layout: default
---

# Breaking a Cycle with DIP

**Before:** A → B → C → A &nbsp; (cycle — no one can deploy first)

<v-click>

**Fix:** Extract the interface C needs from A into a new component D.

</v-click>
<v-click>

**After:**
- A → D
- C → D
- B → C

A directed **acyclic** graph. Each component can now be released independently.

</v-click>

---
layout: image
image: ./sessions/session-12-component-cohesion-coupling/assets/acyclic-deps.png
backgroundSize: contain
---

---
layout: default
---

# Instability Metric

```
Fan-in  = classes outside that depend on classes inside
Fan-out = classes inside that depend on classes outside

I = Fan-out / (Fan-in + Fan-out)    (0 = stable, 1 = unstable)
```

<img src="./sessions/session-12-component-cohesion-coupling/assets/instability-metric.png" style="height: 260px; object-fit: contain;" />

**SDP rule:** dependencies flow from I=1 → I=0.

---
layout: default
---

# Instability — Worked Numbers

```
Entities:      Fan-in=5, Fan-out=0  →  I = 0  (stable)
WebController: Fan-in=0, Fan-out=3  →  I = 1  (unstable)
```

<v-click>

**SDP check:**

WebController (I=1) → Entities (I=0) ✓ &nbsp; unstable depending on stable — fine.

Entities → WebController would violate SDP ✗ &nbsp; a UI tweak would cascade to everything.

</v-click>

---
layout: default
---

# Exercise

Draw the component dependency diagram of a codebase you know:
1. Identify any **cycles** — propose one fix (new interface or new component)
2. Calculate **I** for two components
3. Do dependencies flow from high-I to low-I?
4. Name one improvement, citing the principle it violates
