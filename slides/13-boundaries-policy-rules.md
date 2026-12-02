---
layout: section
---

# 13. Boundaries, Policy & Business Rules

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

# Pause — Discuss

> Think of a system you've used or built. Is the business logic visible? Or is it buried under Spring annotations, JPA entities, and HTTP controllers?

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

# Pause — Discuss

> A team decides on Spring Boot on the first day of the project. According to Uncle Bob, what has this team done wrong? What should they have decided first?

---
layout: default
---

# Boundaries

A boundary separates things that change for different reasons.

<img :src="'/drawing-boundaries.png'" style="max-height: 300px; margin: 0 auto; display: block;" />

Both arrows that cross the red line point **up**, toward the business rules.
`DatabaseAccess` knows the business rules' interface. The business rules know nothing about it.

---
layout: default
---

# The Plugin Architecture

<img :src="'/plugin-architecture.png'" style="max-height: 260px; margin: 0 auto; display: block;" />

The database and the GUI **plug in** to the business rules. Replace either one and the middle is not recompiled.

---
layout: two-cols
layoutClass: gap-12
---

# With the Flow

<img :src="'/boundary-anatomy.png'" style="height: 170px; max-width: 100%; object-fit: contain;" />

A low-level `Client` calls a high-level `Service`. The call and the dependency go the same way.

::right::

# Against the Flow

<img :src="'/boundary-against-flow.png'" style="height: 170px; max-width: 100%; object-fit: contain;" />

A high-level `Client` calls a low-level `ServiceImpl` through an interface it owns. **This is the DIP.**

---
layout: default
---

# Policy and Level

Level = distance from the inputs and outputs. `Translate` is the highest-level policy.

<img :src="'/policy-encryption-dataflow.png'" style="max-height: 200px; margin: 0 auto; display: block;" />

```java
// WRONG: high-level policy names low-level I/O
void encrypt() {
    while (true) writeChar(translate(readChar()));
}
```

---
layout: default
---

# Policy and Level — the Fix

<img :src="'/policy-and-level.png'" style="max-height: 300px; margin: 0 auto; display: block;" />

`Encrypt` owns `CharReader` and `CharWriter`. The console classes implement them.
A change to the console never touches the encryption.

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
layout: default
---

# An Entity: Data + Rules, Nothing Else

<img :src="'/business-rules-entities.png'" style="max-height: 200px; margin: 0 auto; display: block;" />

```java
public class Loan {                       // no imports at all
    private final double principal, annualRate;
    private final int termMonths;

    public double calculateMonthlyPayment() {
        double r = annualRate / 12.0;
        return principal * r / (1 - Math.pow(1 + r, -termMonths));
    }
}
```

---
layout: default
---

# A Use Case: Orchestrating Entities

```java
public class ProcessLoanApplication {
    private final LoanRepository repo;     // an interface the use case owns
    private final OutputPort output;       // an interface the use case owns

    public void apply(LoanRequest request) {
        Applicant applicant = repo.findById(request.applicantId);
        Loan loan = new Loan(request.amount, applicant.getCreditRate(), request.months);

        if (applicant.canAfford(loan.calculateMonthlyPayment())) {
            output.presentApproval(applicant.getName(), loan);
        } else {
            output.presentRejection(applicant.getName(), "Monthly payment exceeds 40% of income");
        }
    }
}
```

An **entity** rule is true for the whole business. A **use case** rule is true for this application: *in what order* things happen.

---
layout: default
---

# Pause — Discuss

> Which layer does `LoanRepository` live in? Its interface or its implementation?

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
class: text-sm
---

# Recap

- **Architecture** is about keeping options open, not locking them down.
- A **boundary** is a seam where an interface separates high-level from low-level code — DIP enables this.
- **Higher-level policy** = further from I/O = should be more stable.
- **Entities**: enterprise business rules, no imports. **Use cases**: application rules, orchestrate entities. **Adapters**: convert formats.
- **Screaming Architecture**: package structure reveals the domain, not the framework.

---
layout: default
---

# Exercise

For an app you know or have written:

1. Name two **entities** (pure business rule objects, no framework imports)
2. Name one **use case** (orchestrates entities, no UI/DB)
3. Name one **interface adapter** (converts domain ↔ external)
4. Does its package structure scream domain or framework?

Then open `src/main/java` in the session 14 exercise project (`session-14-clean-architecture`) and read only the folder and file names. What does that system do?
