---
layout: section
---

# Session 13 — Boundaries, Policy & Business Rules

---
layout: default
---

# Learning Objectives

<v-click>

- Explain what architecture is actually *for*

</v-click>
<v-click>

- Define a **boundary** and where to draw one

</v-click>
<v-click>

- Distinguish **entities**, **use cases**, and **interface adapters**

</v-click>
<v-click>

- Apply **Screaming Architecture** — your codebase should reveal its purpose

</v-click>

---
layout: default
---

# What Architecture Is For

> *Architecture is about keeping options open, not making choices.*

The primary goal: **minimise human resources needed to build and maintain the system**.

A good architect defers decisions that don't need to be made yet:
- Which database?
- Which web framework?
- Which UI technology?

These are **details**. Business rules are not.

---
layout: default
---

# Boundaries

A boundary = a seam where concrete meets abstract.

<img :src="'/boundary-anatomy.png'" style="max-height: 340px; object-fit: contain;" />

<v-click>

Business rule calls abstract `OutputPort`.
Presenter implements it. **DIP enables the boundary.**

</v-click>

---
layout: default
---

# Policy Level

Higher level = further from I/O = more stable.

<img :src="'/policy-and-level.png'" style="max-height: 300px; object-fit: contain;" />

<v-click>

**Don't let high-level policy depend on low-level I/O.**
A change to the printer driver should not force recompile of the encryption algorithm.

</v-click>

---
layout: default
---

# Entities, Use Cases, Adapters

**Entities** — enterprise business rules. Plain objects, no framework imports.

**Use Cases** — application-specific rules. Orchestrate entities. No DB/web imports.

**Interface Adapters** — convert between domain format and external format.
- Controllers: HTTP → use-case input
- Presenters: use-case output → view model
- Gateways: `UserRepository` interface ← SQL implementation

---
layout: image
image: /business-rules-entities.png
backgroundSize: contain
---

---
layout: image
image: /screaming-architecture.png
backgroundSize: contain
---

---
layout: default
---

# Screaming Architecture

Your package structure should scream the **domain**, not the framework.

| Screams Framework ❌ | Screams Domain ✅ |
|---|---|
| `controllers/` | `usecases/loans/` |
| `repositories/` | `gateways/` |
| `services/` | `entities/` |

---
layout: default
---

# Exercise

For an app you know or have written:

1. Name two **entities** (pure business rule objects, no framework imports)
2. Name one **use case** (orchestrates entities, no UI/DB)
3. Name one **interface adapter** (converts domain ↔ external)
4. Does its package structure scream domain or framework?
