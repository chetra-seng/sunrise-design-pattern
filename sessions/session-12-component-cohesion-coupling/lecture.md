# Session 12 — Component Cohesion & Coupling

*A guided lesson. Read it start to finish; stop at the **Pause** prompts and answer before reading on.*

**Before you start**
- Sessions 3–5 (SOLID) are prerequisites. Component principles are SOLID scaled up from classes to groups of classes.
- Understanding OCP (session 3) and DIP (session 5) is especially important — you'll need both when we break cycles.

**By the end you'll be able to:**
- Name and apply the three **cohesion principles** (REP, CCP, CRP) to decide which classes belong in which component.
- Name and apply the three **coupling principles** (ADP, SDP, SAP) to manage dependencies between components.
- Calculate the **instability metric** of a component and understand why stable components should be abstract.
- Find and eliminate cycles in a component dependency graph.

---

## Motivation — SOLID scales up

At the class level, SOLID tells us how to organize methods and fields inside a single class. But real projects have hundreds — sometimes thousands — of classes. How do we group them? Which classes belong in the same JAR? Which JARs should depend on which? When a business rule changes, how many deployable artifacts need to change with it?

These are the **component questions** — SOLID scaled up from individual classes to the groups of classes that ship together as a unit.

If you don't think about this, the defaults are: everything in one giant artifact, or classes scattered arbitrarily across many artifacts with no principle behind the split. Either extreme causes pain: the monolith is impossible to test or deploy in pieces; the scattered split creates fragile webs of dependencies that force you to release twenty things whenever one rule changes.

> **Pause.** Think of a monolith you've seen that was "too big." What would have made it easier to test, deploy, or change independently? Hold that answer — the rest of this lesson is about the rules that get you there.

---

## What is a component?

In Java: a JAR file. In C++: a DLL. In Ruby: a gem. In general: **the smallest unit that can be deployed independently**. Systems are composed of components; the architecture of a large system is mostly about how components are assembled and what they depend on.

A component is not a class, not a package, not a microservice — it is the deployment boundary. When you release version 2.1 of a library, you are releasing a component.

> **Pause.** Think of a project you know. Can you name two or three "chunks" that get compiled and deployed separately? Those are components.

---

## Part 1 — Cohesion: which classes belong together?

### REP — Reuse/Release Equivalence Principle

> *The granule of reuse is the granule of release.*

If you want to reuse a class, it must be part of a component that has versioned releases. Classes and modules grouped into a component must form a cohesive group with a shared theme — something a user can decide to upgrade or pin as a unit.

The warning sign of a REP violation is a component that bundles unrelated things under one artifact. Here is a concrete example:

```java
// BAD: one JAR with unrelated things
com.company.everything
  ├── UserService.java       // user management
  ├── PaymentGateway.java    // payment processing
  ├── PdfRenderer.java       // PDF generation
  └── LoggerUtil.java        // logging utility
```

If you are a downstream team that only needs logging, you must take this entire JAR as a dependency. Every time `PaymentGateway` changes — even for reasons completely unrelated to logging — your build pulls in the new JAR, and you must re-test and re-deploy. You are paying a cost you did not earn. That is a REP violation: the granule of release is larger than your granule of reuse.

> **Pause.** You have a library component with 50 classes. 40 are for database access, 10 are for email. Which principle says you should split them? What is the cost to downstream teams of keeping them together when the database layer is upgraded?

### CCP — Common Closure Principle

> *Gather into components those classes that change for the same reasons and at the same times.*

CCP is **SRP at the component level**. Just as SRP says one class should have one reason to change, CCP says one component should have one reason to change. If a single requirement forces you to edit 12 components, something is wrong. If it forces you to edit 1, you have good component design.

The right split for the "everything" JAR above, from a CCP point of view, is by reason to change:

```java
// GOOD: group by reason to change
com.company.payments   // changes when payment rules change
com.company.reports    // changes when report format changes
com.company.users      // changes when user management changes
com.company.logging    // changes when logging strategy changes
```

Now a new business rule about payment processing only forces a recompile and redeploy of `com.company.payments`. The other teams — reports, users, logging — are untouched. Their build pipelines stay green. That is CCP working correctly.

### CRP — Common Reuse Principle

> *Don't force users of a component to depend on things they don't need.*

CRP is **ISP at the component level**. If component A depends on component B but only uses two of B's ten classes, A is forced to take all of B's changes even when the two classes it uses haven't changed.

The fix is the same intuition as ISP: split B so users only depend on what they need. A broad component that mixes unrelated classes is a liability for everyone who imports it.

---

### The tension triangle

The three cohesion principles pull in different directions.

![The cohesion tension diagram: REP, CCP and CRP at the corners. Each edge names the cost of ignoring the principle on the opposite corner](./assets/cohesion-tension-triangle.png)

Read the edges: an architect who focuses only on REP and CRP finds that *too many components change* when a simple requirement arrives (CCP was ignored). One who focuses only on CCP and REP causes *too many unneeded releases* (CRP was ignored). One who focuses only on CCP and CRP ends up with components that are *hard to reuse* (REP was ignored).

- **REP + CCP** favour **larger** components — group more things together so releases are coherent and changes are local.
- **CRP** pushes toward **smaller** components — don't make downstream teams depend on classes they don't need.

An architect must find the right balance for the current phase of the project. Early on, CCP dominates: the team is changing things fast and wants changes to land in one place. As the project matures and other teams depend on the component, CRP matters more: those external teams do not want to absorb every internal churn.

> **Pause.** A junior developer puts all the database-access classes, all the UI classes, and all the business-logic classes into one component — one JAR. Which CCP violation does this represent? What happens to every downstream team when the database schema changes?

---

## Part 2 — Coupling: how components depend on each other

### ADP — Acyclic Dependencies Principle

> *Allow no cycles in the component dependency graph.*

Here is a typical application drawn as components. Each arrow means "depends on". Start at any box and follow the arrows: you can never get back to where you started. That is a **directed acyclic graph** (DAG).

![A typical component diagram with no cycles: Main at the top, Entities at the bottom](./assets/acyclic-deps.png)

Why it matters: when the team working on `Presenters` makes a release, only `View` and `Main` are affected — follow the arrows *backwards* to see who depends on it. And to build the whole system you simply go bottom-up: `Entities` first, then `Database` and `Interactors`, and so on. Everyone knows the order.

Now a new requirement arrives. The `User` class inside `Entities` starts using the `Permissions` class inside `Authorizer`:

![A dependency cycle: Entities now depends on Authorizer, which depends on Interactors, which depends on Entities](./assets/component-cycle.png)

`Entities` → `Authorizer` → `Interactors` → `Entities`. A cycle. The three components have effectively become one big component: to release any one of them you must build and test all three together, and the teams are back to stepping on each other. The build order has no correct answer any more, either.

> **Pause.** Imagine Component A depends on B, and B depends on A. Who is built first? Write out the order. Notice the paradox — that is why cycles are banned.

**Breaking a cycle — the book gives two ways:**

**Option 1 — apply the Dependency Inversion Principle.** Create an interface that has the methods `User` needs. Put that interface **inside `Entities`** and make the class in `Authorizer` implement it. The arrow between the two components now points the other way, and the cycle is gone. No new component is needed.

![Inverting the dependency: a Permissions interface lives in Entities, and Authorizer implements it](./assets/breaking-cycle-dip.png)

**Option 2 — create a new component that both depend on.** Move the class they both need (`Permissions`) into a new component. `Entities` and `Authorizer` each depend on the new component, and neither depends on the other.

![A new Permissions component that both Entities and Authorizer depend on](./assets/breaking-cycle-new-component.png)

Option 2 means the component structure changes as the application grows. That is normal: the component diagram is not designed up front, it evolves — and someone has to keep watching it for cycles.

### SDP — Stable Dependencies Principle

> *Depend in the direction of stability.*

"Stable" here does not mean "rarely changes". It means **hard to change**, because of who is leaning on it.

![X: a stable component. Three components depend on it; it depends on nothing](./assets/stable-component-x.png)

Three components depend on `X`, so there are three good reasons not to change it — `X` is *responsible* to them. And `X` depends on nothing, so nothing outside can force it to change — it is *independent*. That is a stable component.

![Y: a very unstable component. Nothing depends on it; it depends on three components](./assets/unstable-component-y.png)

`Y` is the opposite. Nothing depends on it, so it is free to change. It depends on three components, so change can reach it from three directions.

### The instability metric

We can put a number on this. For a component:

- **Fan-in** — incoming dependencies: the number of classes *outside* the component that depend on classes *inside* it.
- **Fan-out** — outgoing dependencies: the number of classes *inside* the component that depend on classes *outside* it.
- **Instability** `I = Fan-out / (Fan-in + Fan-out)`, from 0 (maximally stable) to 1 (maximally unstable).

For the two pictures above, counting each box as one class:

| Component | Fan-in | Fan-out | I | Meaning |
|---|---|---|---|---|
| `X` | 3 | 0 | 0 / (3 + 0) = **0** | maximally stable |
| `Y` | 0 | 3 | 3 / (0 + 3) = **1** | maximally unstable |

The SDP says: **a component's `I` should be larger than the `I` of the components it depends on.** In other words, `I` should go *down* as you follow the arrows.

![An ideal configuration: two unstable components (I=1) depend on a stable one (I=0)](./assets/sdp-ideal.png)

Here is the violation. `Stable` is meant to be easy to depend on. But someone made it depend on `Flexible`, a component we designed to be easy to change:

![SDP violation: the Stable component depends on Flexible](./assets/sdp-violation.png)

Now `Flexible` is no longer flexible. Every change to it can ripple into `Stable`, and from there into the two components above. The fix is the one you already know from session 5: put an interface between them (DIP), so `Stable` depends on an abstraction and `Flexible` implements it.

> **Pause.** In the last picture, which arrow breaks the rule "`I` goes down as you follow the arrows"? What is the `I` of each of the two components it connects?

### SAP — Stable Abstractions Principle

> *A component should be as abstract as it is stable.*

If the most stable component — the one everything depends on — is full of concrete code, the system has a rigid core that cannot change even when the business needs it to. The way out is for stable components to be **abstract**: made of interfaces and abstract classes, which can be *extended* without being *modified* (the OCP again).

So: concrete details live in the unstable, outer components, where change is cheap. Abstract policies live in the stable, inner ones. Put the SDP and the SAP together and you get the DIP (session 5) for components: **dependencies run in the direction of abstraction.**

---

## Exercise

**Diagram exercise (on paper — bring to next session):**

Work in pairs or small groups. Allow about 30 minutes.

### Step 1 — Draw the graph (~10 min)

Pick a codebase you know — a past project, the course's own source, or a public Java project. Draw its **component dependency diagram**: each box is a component (a JAR, a well-bounded package, or a microservice), and each arrow shows "A depends on B."

### Step 2 — Find cycles and fix them (~10 min)

Inspect your diagram for cycles. For every cycle you find:
1. Name the components in the cycle.
2. Propose a fix — either Option 1 (invert one dependency with an interface, DIP) or Option 2 (move the shared classes into a new component both depend on). Draw the fixed graph.

### Step 3 — Measure stability (~10 min)

Pick two or three components from your diagram. Estimate fan-in and fan-out by counting arrows in and out. Calculate I for each. Then ask: do the dependency arrows flow from high-I toward low-I? If not, which SDP rule is being violated?

### Step 4 — Report one improvement

For each person: name one concrete change you would make to the design, citing the specific principle (REP, CCP, CRP, ADP, SDP, or SAP) that the current design violates. One sentence per person.

---

## Recap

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

## Glossary

| Term | Meaning |
|---|---|
| Component | Smallest independently deployable unit: JAR, DLL, gem. |
| REP | Reuse/Release Equivalence: things released together must be grouped together. |
| CCP | Common Closure: gather classes that change for the same reason (SRP for components). |
| CRP | Common Reuse: don't drag in unused classes (ISP for components). |
| ADP | Acyclic Dependencies: no cycles in the component dependency graph. |
| SDP | Stable Dependencies: depend only on components more stable than yourself. |
| SAP | Stable Abstractions: more stable = more abstract. |
| Fan-in | Number of external classes that depend on classes in this component. |
| Fan-out | Number of classes in this component that depend on external classes. |
| Instability (I) | Fan-out / (Fan-in + Fan-out). 0 = stable, 1 = unstable. |
| DAG | Directed Acyclic Graph — a dependency graph with no cycles. What ADP requires. |

---

## Take it home (optional — for your pattern-spotting journal)

Pick any two components you interact with regularly (two libraries, two services, two packages). Write three sentences:

1. Which one is more stable? How do you know (fan-in vs fan-out)?
2. Does the dependency arrow between them follow SDP — does the less-stable one depend on the more-stable one, or is it backwards?
3. If the direction is wrong, what would you extract or invert to fix it?
