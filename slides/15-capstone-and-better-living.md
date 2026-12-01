---
layout: section
---

# Session 15 — Capstone Reviews & Better Living with Patterns

---
layout: default
---

# Today's Agenda

<v-click>

1. **Capstone presentations** — 5–10 min each, peer review

</v-click>
<v-click>

2. **Better Living with Patterns** — when NOT to use them; what comes next

</v-click>

---
layout: default
---

# What Is the Capstone Task?

You are handed a large, messy Java class (or several).

Your job:

<v-click>

1. **Recognise** the problems (SOLID violations, design smells)
2. **Refactor** toward a cleaner design (interfaces, patterns, Clean Architecture)
3. **Present** what you found and what you did about it

</v-click>
<v-click>

> *The capstone is a synthesis exercise — everything from sessions 1–14, applied to real code.*

</v-click>

---
layout: default
---

# How to Structure Your Presentation

<v-click>

- **Slide 1 — Before:** Worst snippet. Name the smell and the violated SOLID principle.

</v-click>
<v-click>

- **Slide 2 — Diagnosis:** Component diagram of the original. Where do arrows point the wrong way?

</v-click>
<v-click>

- **Slide 3 — Patterns applied:** For each of 5+ patterns — interface + one concrete class. One sentence: what problem does it solve here?

</v-click>
<v-click>

- **Slide 4 — After:** Component diagram of the refactored design. Does it satisfy the Dependency Rule?

</v-click>
<v-click>

- **Slide 5 — What you'd do differently:** The most valuable learning.

</v-click>

---
layout: default
---

# Capstone Peer Review Checklist

For each presentation, check:

- Does the structure **scream the domain** (not the framework)?
- Are **entities** free of framework imports?
- Can **use cases** be tested without Spring / the database?
- Do all **source code dependencies point inward**?
- Is each of the 5+ patterns **genuinely solving a problem** — not there for its own sake?

---
layout: default
---

# Before vs After — Capstone Pattern

```java
// BEFORE: God class
public class OrderManager {
    public void processOrder(Order order) {
        // Tax (hardcoded US)
        // Payment (hardcoded Stripe)
        // Email (hardcoded SMTP)
        // Inventory (direct SQL)   5 reasons to change
    }
}

// AFTER: each concern behind an interface
public class ProcessOrder {
    TaxCalculator tax;    PaymentGateway payment;
    Mailer mailer;        InventoryGateway inv;

    public void execute(Order order) { ... }
}
```

Strategy pattern × 4 + DIP × 4 = one reason to change each.

---
layout: default
---

# When to Use a Pattern

You need a pattern when:

- The problem is one you've solved before in a different codebase
- You've identified **what varies** and it needs to be encapsulated
- You see a design smell: rigidity, fragility, needless complexity, duplication

---
layout: default
---

# When NOT to Use a Pattern

> *Patternitis: applying patterns for their own sake.*

Don't add a pattern when:
- The simple design works and reads clearly
- The indirection obscures more than it reveals
- The code is unlikely to change in the direction the pattern prepares for

> *Don't force patterns in. Let the problem forces do the work.*

---
layout: default
---

# Refactoring Toward Patterns

Don't design patterns in — let them emerge:

<v-click>

1. **Start simple** — write the straightforward code
2. **Let requirements arrive** — don't anticipate
3. **See duplication** → apply "encapsulate what varies"
4. **Pattern appears** — you recognise it, you don't impose it

</v-click>
<v-click>

> *Don't force patterns in. Let the problem forces do the work.*

</v-click>

---
layout: default
---

# Patternitis in Action

```java
interface OrderProcessingStrategy {
    void process(Order order);
}

class StandardOrderProcessingStrategy implements OrderProcessingStrategy {
    public void process(Order order) {
        // the only implementation there has ever been
    }
}

class OrderProcessorFactory {
    public static OrderProcessingStrategy create() {
        return new StandardOrderProcessingStrategy();
    }
}
```

Three classes doing the job of one. Nothing in the requirements says order processing varies.

> What problem does this pattern solve in **my** code, **right now**?

---
layout: image
image: /pattern-categories.png
backgroundSize: contain
---

---
layout: default
---

# What Comes Next

| Topic | Source |
|---|---|
| **Domain-Driven Design** | Eric Evans — *DDD* |
| **Hexagonal Architecture** | Alistair Cockburn — Ports and Adapters |
| **Event Sourcing & CQRS** | Distributed systems, audit history |
| **Evolutionary Architecture** | Ford et al. |
| **CUPID principles** | Dan North — complement to SOLID |

---
layout: default
---

# Final Checklist

Before you leave the course, can you:

- Draw the Duck from session 1 and explain what changed and why?
- Name the 5 SOLID principles (one sentence each)?
- Name 8+ GoF patterns (one sentence each)?
- State the Dependency Rule in Clean Architecture?
- Look at code and identify which principle or pattern it violates?

**You started with a broken duck. Now you can fix any duck.**
---
layout: default
class: text-sm
---

# Recap

- Design patterns are a vocabulary and a toolbox — not the goal. Good design is the goal.
- Use a pattern when you can name the problem it solves in your specific code, right now.
- Don't use a pattern when the simpler design reads clearly, or when the indirection hides more than it reveals.
- Patterns often emerge from refactoring: start simple, let requirements arrive, encapsulate what varies.
- Patternitis — overuse of patterns — is a real failure mode, just as pattern-blindness is.

