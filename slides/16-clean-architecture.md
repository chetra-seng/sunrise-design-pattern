---
layout: section
---

# Session 14 — The Clean Architecture

---
layout: default
---

# Learning Objectives

<v-click>

- Describe the **four concentric circles** and what lives in each

</v-click>
<v-click>

- State the **Dependency Rule** — why it enables testability

</v-click>
<v-click>

- Explain **Humble Objects** and the test-boundary pattern

</v-click>
<v-click>

- Explain where the **database and web** actually live

</v-click>

---
layout: image
image: ./sessions/session-14-clean-architecture/assets/clean-arch-overview.png
backgroundSize: contain
---

---
layout: image
image: ./sessions/session-14-clean-architecture/assets/concentric-circles.png
backgroundSize: contain
---

---
layout: default
---

# Loan System — Layer by Layer

| Circle | Loan system example |
|---|---|
| **Entities** | `Loan`, `Applicant` — pure Java |
| **Use Cases** | `ProcessLoanApplication` — no Spring |
| **Adapters** | `LoanController`, `LoanPresenter`, `SqlLoanRepository` |
| **Frameworks** | Spring Boot, Hibernate, MySQL |

Nothing in an inner layer imports anything from an outer layer.

---
layout: default
---

# The Dependency Rule

> Source code dependencies must point **only inward**, toward higher-level policies.

| Circle | What imports what |
|---|---|
| Entities | Nothing outside |
| Use Cases | Only entities |
| Adapters | Use cases + entities (via interfaces) |
| Frameworks | Everything |

<v-click>

**Result:** unit-test entities and use cases with no DB, no web server, no Spring context.

</v-click>

---
layout: default
---

# Crossing Boundaries

Flow of control: Use Case → Presenter (outward).
Source dependency must go: Presenter → Use Case (inward).

**Solution:** use case defines `OutputPort` interface. Presenter implements it.

<img src="./sessions/session-14-clean-architecture/assets/crossing-boundaries.png" style="height: 280px; object-fit: contain;" />

Data crossing boundaries: plain DTOs, not `@Entity` JPA objects.

---
layout: default
---

# Humble Objects — The Test Pattern

```java
// Presenter — fully testable
class LoanPresenter implements OutputPort {
    ViewModel vm = new ViewModel();
    public void presentApproval(Loan loan) {
        vm.monthlyPayment = String.format("$%.2f",
            loan.calculateMonthlyPayment());
        vm.approved = true;
    }
}

// View — humble, nothing to test
class LoanView {
    void render(ViewModel vm) { label.setText(vm.monthlyPayment); }
}
```

Push all logic into the Presenter. Leave the View with nothing but pass-through code.

---
layout: default
---

# Humble Objects

> Push testable logic next to the I/O boundary. Leave the boundary itself trivial.

**Presenter:** converts use-case output to `ViewModel` (plain strings, booleans). Fully testable.

**View:** reads `ViewModel` and renders it. *Humble* — almost no logic, hard to test, but nothing worth testing.

The humble object pattern keeps UI frameworks and I/O out of your test suite.

---
layout: default
---

# Database & Web Are Details

> *The database is a detail. The web is a detail.*

```
// Use case — no java.sql import
public class ProcessOrder {
    OrderRepository repo;   // interface only
    Mailer mailer;          // interface only
    // ...
}
```

`SqlOrderRepository implements OrderRepository` lives in the outermost circle.

Swap MySQL → MongoDB: change one outer-circle class, no business rule touched.

---
layout: default
---

# Mini-project #2 Due / Capstone Assigned

**Mini-project #2 due:** app with 4+ patterns. Code + write-up naming pattern roles.

**Capstone assigned:** Refactor a legacy app toward Clean Architecture:
- Identify SOLID violations
- Separate entities / use cases / adapters
- Apply 5+ patterns intentionally
- Document with component diagram before + after

**Due: Session 15 (final session)**
