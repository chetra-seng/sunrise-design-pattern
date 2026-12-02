---
layout: section
---

# 12. Component Cohesion & Coupling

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

# Pause — Discuss

> Think of a monolith you've seen that was "too big." What would have made it easier to test, deploy, or change independently? Hold that answer — the rest of this lesson is about the rules that get you there.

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

# Pause — Discuss

> You have a library component with 50 classes. 40 are for database access, 10 are for email. Which principle says you should split them? What is the cost to downstream teams of keeping them together when the database layer is upgraded?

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
image: /cohesion-tension-triangle.png
backgroundSize: contain
---

---
layout: default
---

# Reading the Tension Diagram

Each **edge** names what goes wrong when you ignore the principle on the **opposite corner**.

| You focus on | You ignore | The cost |
|---|---|---|
| REP + CRP | CCP | too many components change for one requirement |
| CCP + REP | CRP | too many unneeded releases |
| CCP + CRP | REP | hard to reuse |

Early in a project, lean toward **CCP** (ease of change). As it matures and others reuse it, move toward **REP**.

---
layout: default
---

# Pause — Discuss

> A junior developer puts all the database-access classes, all the UI classes, and all the business-logic classes into one component — one JAR. Which CCP violation does this represent? What happens to every downstream team when the database schema changes?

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
layout: default
---

# ADP — A Graph With No Cycles

<img :src="'/acyclic-deps.png'" style="max-height: 330px; margin: 0 auto; display: block;" />

Follow the arrows from any box: you never come back. Build order is bottom-up, starting at `Entities`.

---
layout: default
---

# ADP — One Arrow Creates a Cycle

<img :src="'/component-cycle.png'" style="max-height: 330px; margin: 0 auto; display: block;" />

`Entities` now uses `Authorizer`. `Entities → Authorizer → Interactors → Entities`: three components become one.

---
layout: default
---

# Pause — Discuss

> Imagine Component A depends on B, and B depends on A. Who is built first? Write out the order. Notice the paradox — that is why cycles are banned.

---
layout: two-cols
layoutClass: gap-12
---

# Fix 1 — Invert (DIP)

<img :src="'/breaking-cycle-dip.png'" style="height: 230px; max-width: 100%; object-fit: contain;" />

Put an interface **inside `Entities`**. `Authorizer` implements it. No new component.

::right::

# Fix 2 — New Component

<img :src="'/breaking-cycle-new-component.png'" style="height: 230px; max-width: 100%; object-fit: contain;" />

Move the shared class into a component both depend on.

---
layout: two-cols
layoutClass: gap-12
---

# Stable

<img :src="'/stable-component-x.png'" style="height: 220px; max-width: 100%; object-fit: contain;" />

Three depend on `X`. `X` depends on nothing. Hard to change. **I = 0**

::right::

# Unstable

<img :src="'/unstable-component-y.png'" style="height: 220px; max-width: 100%; object-fit: contain;" />

Nothing depends on `Y`. `Y` depends on three. Free to change. **I = 1**

---
layout: default
---

# Instability Metric

- **Fan-in** — classes *outside* that depend on classes *inside*
- **Fan-out** — classes *inside* that depend on classes *outside*
- **I = Fan-out / (Fan-in + Fan-out)** — 0 is stable, 1 is unstable

<img :src="'/sdp-ideal.png'" style="max-height: 200px; margin: 0 auto; display: block;" />

**SDP rule:** `I` goes *down* as you follow the arrows.

---
layout: default
---

# SDP Violation

<img :src="'/sdp-violation.png'" style="max-height: 280px; margin: 0 auto; display: block;" />

`Stable` depends on `Flexible`. Now `Flexible` is hard to change too. Fix: an interface between them (DIP).

---
layout: default
---

# Pause — Discuss

> In the last picture, which arrow breaks the rule "`I` goes down as you follow the arrows"? What is the `I` of each of the two components it connects?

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

# SAP — Stable Abstractions

> A component should be as abstract as it is stable.

A stable component is hard to change. If it is full of concrete code, the system gets a rigid core.

The way out: make stable components **abstract** — interfaces and abstract classes, which can be *extended* without being *modified* (OCP).

- Concrete details → unstable, outer components, where change is cheap
- Abstract policy → stable, inner components

**SDP + SAP = the DIP for components:** dependencies run in the direction of abstraction.

---
layout: default
class: text-sm
---

# Recap

- **Components** are the smallest independently deployable units (JAR, DLL, gem). Architecture at scale is about how they are grouped and how they depend on each other.
- **REP**: things released together must be grouped together. Don't bundle unrelated classes into one artifact.
- **CCP**: group classes that change for the same reason (SRP for components). A requirement change should touch one component, not twelve.
- **CRP**: don't force downstream teams to depend on classes they don't use (ISP for components). Split large components when clients only need part of them.
- The three cohesion principles are in tension: REP+CCP pull toward larger components, CRP pulls toward smaller ones. Balance shifts over the project lifecycle.
- **ADP**: no cycles. Cycles turn independent components into a release-together monolith. Break them with DIP or a shared component.
- **SDP**: depend in the direction of stability. Unstable → stable is fine. Stable → unstable is dangerous.
- **SAP**: stable components must be abstract. Concrete stability becomes rigidity.
- **Instability I = Fan-out / (Fan-in + Fan-out)**. 0 is maximally stable; 1 is maximally unstable.

---
layout: default
---

# Exercise

Draw the component dependency diagram of a codebase you know:
1. Identify any **cycles** — propose one fix (invert a dependency, or a new shared component)
2. Calculate **I** for two components
3. Do dependencies flow from high-I to low-I?
4. Name one improvement, citing the principle it violates
