---
layout: section
---

# 14. The Clean Architecture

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
layout: default
---

# Pause — Discuss

> Look at a project you've worked on. What does its top-level package structure reveal? The domain? The framework? Nothing useful?

---
layout: image
image: /concentric-circles.png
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
| **Adapters** | `LoanController`, `LoanPresenter`, `ConsoleView`, `InMemoryLoanRepository` |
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

# The Dependency Rule — Violation and Fix

```java
// VIOLATION: the use case knows about the database
import javax.persistence.EntityManager;        // an outer circle leaking in

public class ProcessLoanApplication {
    EntityManager em;
    public void apply(LoanRequest req) { em.persist(new LoanEntity(/* ... */)); }
}
```

```java
// CORRECT: the use case touches only interfaces it defines
public class ProcessLoanApplication {
    LoanRepository repo;     // interface in the use-case circle
    OutputPort output;       // interface in the use-case circle
}

// the implementation lives in an outer circle
class InMemoryLoanRepository implements LoanRepository { /* ... */ }
```

---
layout: default
---

# Pause — Discuss

> If `ProcessLoanApplication` imports `SqlLoanRepository` directly, what test becomes impossible without a running database?

---
layout: default
---

# Crossing Boundaries

Flow of control: Use Case → Presenter (outward).
Source dependency must go: Presenter → Use Case (inward).

**Solution:** use case defines `OutputPort` interface. Presenter implements it.

<img :src="'/crossing-boundaries.png'" style="height: 280px; object-fit: contain;" />

Data crossing boundaries: plain DTOs, not `@Entity` JPA objects.

---
layout: default
---

# One Loan Request, Step by Step

1. A request arrives → `LoanController.submit(...)`
2. The controller turns raw input into a plain `LoanRequest`
3. The controller calls `useCase.apply(request)` — control goes **in**
4. The use case works with the entities, then calls `output.presentApproval(...)` — control goes **out**
5. `LoanPresenter` (which implements `OutputPort`) fills a `LoanViewModel`
6. The view prints the view model

`ProcessLoanApplication` never imports `LoanPresenter`.
The dependency points inward while the call goes outward.

---
layout: default
---

# Humble Objects — The Test Pattern

```java
// Presenter — fully testable, no screen needed
class LoanPresenter implements OutputPort {
    LoanViewModel viewModel = new LoanViewModel();

    public void presentApproval(String applicantName, Loan loan) {
        viewModel.headline = "Loan APPROVED for " + applicantName;
        viewModel.detail   = "Monthly payment: $"
            + String.format("%.2f", loan.calculateMonthlyPayment());
    }
}

// View — humble, nothing worth testing
class ConsoleView {
    void render(LoanViewModel vm) {
        System.out.println(vm.headline);
        System.out.println(vm.detail);
    }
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

```java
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

# The Main Component

`main` is the outermost circle: the only place that names every concrete class.

```java
public class Main {
    public static void main(String[] args) {
        InMemoryLoanRepository repo = new InMemoryLoanRepository();   // or a SQL one
        LoanPresenter presenter     = new LoanPresenter();
        ConsoleView view            = new ConsoleView();

        ProcessLoanApplication useCase = new ProcessLoanApplication(repo, presenter);
        LoanController controller      = new LoanController(useCase, presenter, view);

        controller.submit("A-100", "10000", "24");
    }
}
```

Think of `main` as a **plugin**. A test `main`, a dev `main` and a production `main` can wire the same inner circles differently.

---
layout: two-cols
layoutClass: gap-12
---

# Partial Boundary — Strategy

<img :src="'/partial-boundary-strategy.png'" style="height: 200px; max-width: 100%; object-fit: contain;" />

One interface. The dashed arrow is the shortcut nothing prevents.

::right::

# Partial Boundary — Facade

<img :src="'/partial-boundary-facade.png'" style="height: 200px; max-width: 100%; object-fit: contain;" />

No interface at all. The client still depends on every service behind the facade.

---
layout: default
---

# Pause — Discuss

> In this session's exercise project, the use case talks to the database through `LoanRepository`. Which of the three partial boundaries is that closest to? What would make it a *full* boundary?

---
layout: default
---

# Services Are Not Architecture

A service is a way to **deploy** code. A boundary is about which code may **know** about which.

- "Services are decoupled" — they still share data. Add one field, five services change
- "Services deploy independently" — only as far as the first point holds

**The kitten problem:** the taxi system (session 4) adds kitten delivery. Every service must change.

The fix is not more services. It is OCP and DIP **inside** them, following the Dependency Rule.

---
layout: default
---

# The Test Boundary

Tests are the **outermost circle**: they depend on the code; nothing depends on them.

**Fragile tests:** checking a business rule through the screen. Move a button → a test about interest fails.

- Test the **use case**, not the GUI
- Give tests their own way in: the use case + an in-memory repository + a fake `OutputPort`

---
layout: default
---

# Pause — Discuss

> You want to test "a loan is rejected when the payment is more than 40% of income". Which classes from the exercise project does your test create? Which ones does it not need at all?

---
layout: default
---

# Exercise — Finish the Loan Project

Open `session-14-clean-architecture` in IntelliJ. Under `src/main/java`: four packages, one per circle.

1. Read only the `import` lines. Who imports whom? (`entities` imports nothing)
2. Implement `ProcessLoanApplication.apply(...)`
3. Implement the two `LoanPresenter` methods
4. Press ▶ next to `main` in `src/main/java/main/Main.java` in IntelliJ.

```
Loan APPROVED for Sokha
Monthly payment: $470.73 for 24 months

Loan REJECTED for Dara
Reason: Monthly payment exceeds 40% of income
```

5. Add a second repository. Change **one line** in `Main`. Inner-circle files opened: zero.

---
layout: default
class: text-sm
---

# Recap

- Clean Architecture places code in concentric circles: Entities → Use Cases → Adapters → Frameworks.
- The Dependency Rule: source code dependencies point inward only. Nothing inner imports something outer.
- DIP enables boundary crossing: inner circles define interfaces; outer circles implement them.
- Humble Objects: push all logic into a testable thin layer next to I/O; leave the I/O boundary trivial.
- The database and web are details — they live in the outermost circle.
- `main()` is the outermost component and the only place where concrete implementations are wired together.

---
layout: default
---

# Mini-project #2 Due / Capstone Assigned

**Mini-project #2 due:** app with 4+ patterns. Code + write-up naming pattern roles.

**Capstone assigned:** Unzip `capstone.zip` and open the `capstone` folder in IntelliJ. Refactor its `src/main/java/TrainingCenter.java` toward Clean Architecture:
- Identify SOLID violations
- Separate entities / use cases / adapters
- Apply 5+ patterns intentionally
- Keep the behavior: output must match `expected-output.txt`
- Document with component diagram before + after

**Due: Session 15 (final session)**
