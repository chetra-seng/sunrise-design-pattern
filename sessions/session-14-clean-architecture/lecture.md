# Session 14 — The Clean Architecture

*A guided lesson. Stop at the **Pause** prompts and answer before reading on.*

**Before you start**
- Sessions 3–5 (SOLID), 12 (component principles), and 13 (boundaries/policy) are all prerequisites.
- This session synthesizes everything from Parts 2–4 of *Clean Architecture*.

**By the end you'll be able to:**
- Describe the four concentric circles of Clean Architecture and what lives in each.
- State the Dependency Rule and explain why it enables testability and framework independence.
- Explain humble objects and why they improve testability at boundaries.
- Explain where the database and the web *actually* live in Clean Architecture.
- Describe the capstone project and start planning your approach.

---

## Motivation — What Does Your Code Reveal?

Uncle Bob famously showed a screenshot of a Rails application. The top-level folders said `controllers`, `models`, `views`. He asked: "What is this system?" Nobody could tell. It could be a library system, a hospital system, an e-commerce site — the framework was screaming louder than the domain. The Clean Architecture is the answer to that question: how do you organize code so that what it **does** is more visible than what it **uses**?

A codebase organized by the Clean Architecture would have top-level folders named `entities`, `usecases`, `adapters`. You would immediately know the system processes loans, or manages hospital records, or tracks inventory — not that it uses Spring Boot.

> **Pause.** Look at a project you've worked on. What does its top-level package structure reveal? The domain? The framework? Nothing useful?

---

## The Concentric Circles

![Clean Architecture — overview](./assets/clean-arch-overview.png)

From innermost to outermost:

| Circle | What lives here |
|---|---|
| **Entities** | Enterprise-wide Critical Business Rules. Pure objects. No framework, no database, no web. |
| **Use Cases** | Application-specific business rules. Orchestrate entities. No framework. |
| **Interface Adapters** | Controllers, Presenters, Gateways. Convert between domain and external formats. |
| **Frameworks & Drivers** | Spring, Hibernate, the browser, MySQL. *The details.* |

> **Note:** You may need more than four circles for your system. The principle holds regardless — source code dependencies always point inward.

### Concrete example — a loan system

| Circle | Loan system example |
|---|---|
| **Entities** | `Loan`, `Applicant`, `CreditScore` — pure Java, no imports |
| **Use Cases** | `ProcessLoanApplication`, `CalculatePayment` — calls entities, no HTTP/SQL |
| **Interface Adapters** | `LoanController` (HTTP→use case), `LoanPresenter` (use case→view), `SqlLoanRepository` (SQL→domain) |
| **Frameworks & Drivers** | Spring Boot, Hibernate, MySQL, the browser |

When you read the `usecases` package, you know what the system *does*. When you read the `frameworks` package, you know what it *uses*. The two never mix.

---

## The Dependency Rule

> *Source code dependencies must point only inward, toward higher-level policies.*

Nothing in an inner circle can know anything about an outer circle. The inner circles define interfaces; the outer circles implement them.

![The Clean Architecture concentric circles](./assets/concentric-circles.png)

Consequence: you can write unit tests for entities and use cases with no database, no web server, no Spring context. Tests are fast, reliable, and express what the business actually requires.

### Violation — use case imports the database

```java
// VIOLATION — use case knows about the database
import javax.persistence.EntityManager;  // ← outer circle leaking in!

public class ProcessLoanApplication {
    EntityManager em;  // This violates the Dependency Rule

    public void apply(LoanRequest req) {
        em.persist(new LoanEntity(...));  // use case importing framework
    }
}
```

Now you cannot test `ProcessLoanApplication` without a running JPA provider and a database schema.

### Correct — use case only touches interfaces it defines

```java
// CORRECT — use case only touches interfaces it defines
public class ProcessLoanApplication {
    LoanRepository repo;   // interface in use-case circle
    OutputPort output;     // interface in use-case circle

    public void apply(LoanRequest req) {
        Loan loan = new Loan(req.getAmount(), req.getTermMonths());
        repo.save(loan);              // no SQL
        output.presentApproval(loan); // no HTTP
    }
}

// Implementation lives in the outer circle
class SqlLoanRepository implements LoanRepository {
    // Hibernate, JDBC, or whatever — the use case never sees this
}
```

> **Pause.** If `ProcessLoanApplication` imports `SqlLoanRepository` directly, what test becomes impossible without a running database?

---

## Crossing Boundaries

The flow of control often needs to cross circles outward (use case → presenter). But source code dependencies must point *inward*. How?

**DIP to the rescue:** the use case defines an output port *interface* in its own circle. The presenter (outer circle) implements that interface. The use case calls the interface; the concrete presenter never appears in the inner circle's imports.

![Crossing a boundary: DIP lets control flow outward while dependency points inward](./assets/crossing-boundaries.png)

### Step-by-step sequence for a loan request

1. HTTP request arrives → `LoanController.apply(req)` is called (outer → inner flow of control)
2. Controller converts HTTP data to a `LoanRequest` DTO
3. Controller calls `useCase.apply(loanRequest)` — control enters the use-case circle
4. Use case processes, then calls `output.presentApproval(result)` — control exits to the outer circle
5. `LoanPresenter` (implements `OutputPort`) formats the result into a `ViewModel`
6. `LoanController` reads the ViewModel and writes the HTTP response

Key insight: `LoanPresenter` knows about `OutputPort` (the inner-circle interface). `ProcessLoanApplication` never imports `LoanPresenter`. The dependency arrow points inward; the flow of control goes outward.

Data that crosses a boundary should be plain data structures (DTOs) — not entity objects, not framework objects. If you pass a `@Entity` JPA object to a presenter, you've coupled the presenter to the database.

---

## Presenters and Humble Objects

A **Humble Object** is an object so thin it has almost no logic — just I/O. It is hard to test (it touches the outside world) but that's acceptable because it has nothing worth testing.

Example: a `Presenter` produces a `ViewModel` (a plain data structure with pre-formatted strings). The `View` just reads from the `ViewModel` and renders. The `View` is the Humble Object — untestable but trivial. The `Presenter` is fully testable because it's pure logic.

![Humble Object pattern at the boundary](./assets/humble-object-boundary.png)

### Code example

```java
// Presenter is TESTABLE — pure logic
class LoanPresenter implements OutputPort {
    ViewModel viewModel = new ViewModel();

    public void presentApproval(Loan loan) {
        viewModel.loanId = loan.getId().toString();
        viewModel.monthlyPayment = String.format("$%.2f", loan.calculateMonthlyPayment());
        viewModel.approved = true;
    }
}

// Test — no Spring, no DB, no HTTP
@Test
void presents_approval_correctly() {
    LoanPresenter presenter = new LoanPresenter();
    presenter.presentApproval(new Loan(10000, 0.05, 24));

    assertThat(presenter.viewModel.approved).isTrue();
    assertThat(presenter.viewModel.monthlyPayment).startsWith("$");
}

// The VIEW is the Humble Object — almost no logic
class LoanView {
    void render(ViewModel vm) {
        titleLabel.setText(vm.loanId);        // reads, doesn't compute
        paymentLabel.setText(vm.monthlyPayment);
    }
}
```

The pattern: push all testable logic into a thin layer next to the humble object, leaving the humble object with nothing but pass-through code.

---

## The Main Component

`main()` is the lowest-level policy in the system — it is in the outermost circle. It creates all the concrete implementations, wires up the dependency graph (who implements which interface), and hands off to the application.

```java
// Main() is a plugin — the lowest-level policy
public class Main {
    public static void main(String[] args) {
        // Wire up the dependency graph
        LoanRepository repo = new SqlLoanRepository(dataSource);
        OutputPort output = new LoanPresenter();

        // Inner circles know nothing about this wiring
        ProcessLoanApplication useCase = new ProcessLoanApplication(repo, output);
        LoanController controller = new LoanController(useCase);

        // Hand off to framework
        SpringApplication.run(controller);
    }
}
```

Think of `main()` as the `factory` for your entire application. It creates everything and wires it up. The business logic never sees how it's wired.

`main()` is essentially a plugin. You can have different `main()` components for production, test, and development, each wiring up the same inner circles differently (real database, in-memory database, stub services). The inner circles don't change at all.

---

## Where the Database and Web Really Live

> *The database is a detail. The web is a detail.*

These claims feel controversial but are architecture's most important insight. The database and the web are **I/O devices**. Your business rules should work without them. The fact that you persist to MySQL rather than PostgreSQL (or a flat file) is irrelevant to the business logic.

The `LoanRepository` interface lives in the use case circle. The `SqlLoanRepository` class lives in the frameworks circle. The use case never imports anything from `java.sql`. This is what makes it possible to swap MySQL for MongoDB without touching any business rule.

The same reasoning applies to the web. An HTTP controller is just one way to call a use case. A CLI, a queue consumer, or a gRPC handler could call the same use case with zero changes to the use case class.

---

## Mini-project #2 due

Mini-project #2 is due this session: your small app using at least 4 design patterns (assigned in session 13). Bring your code and a brief write-up naming which class plays which role in each pattern.

---

## Capstone project — assigned

**Capstone:** Refactor a provided medium-sized legacy app toward Clean Architecture, applying SOLID principles and at least 5 design patterns. The app will be provided as a single large class file with mixed concerns. Your goal is to:
1. Identify and name the violations (which SOLID principles are broken, which patterns are missing).
2. Refactor toward Clean Architecture — separate entities, use cases, adapters.
3. Apply at least 5 patterns (Strategy, Observer, Factory, Decorator, etc.) where they genuinely improve the design.
4. Document the before-and-after with a component diagram.

**Due:** Session 15 (final session). Presentations: 5–10 minutes each.

---

## Recap

- Clean Architecture places code in concentric circles: Entities → Use Cases → Adapters → Frameworks.
- The Dependency Rule: source code dependencies point inward only. Nothing inner imports something outer.
- DIP enables boundary crossing: inner circles define interfaces; outer circles implement them.
- Humble Objects: push all logic into a testable thin layer next to I/O; leave the I/O boundary trivial.
- The database and web are details — they live in the outermost circle.
- `main()` is the outermost component and the only place where concrete implementations are wired together.

---

## Glossary

| Term | Meaning |
|---|---|
| **Dependency Rule** | Source code dependencies must point only inward, toward higher-level policy. |
| **Entities** | Enterprise business rules — pure objects, no framework or database imports. |
| **Use Cases** | Application business rules that orchestrate entities; no UI or DB imports. |
| **Interface Adapters** | Convert data between the domain format and external system formats. |
| **DTO** | Data Transfer Object — a plain data structure that crosses a boundary safely. |
| **Humble Object** | An object so thin it has almost no testable logic; accepts untestability as a trade-off. |
| **OutputPort** | Interface defined in the inner circle that the outer-circle presenter implements. |
| **Main Component** | The outermost plugin that creates and wires all concrete implementations. |

---

## Take it home

Draw the dependency diagram of any 3-layer system you know (e.g., Controller → Service → Repository in Spring). Which direction do dependencies point? Which direction should they point in Clean Architecture? Identify one class that violates the Dependency Rule and write one sentence on how to fix it.

---

## Exercise

**Reading:** CA chapters 22–32.

**Conceptual exercise:**
1. Draw the dependency diagram of a 3-layer system you know (e.g., Spring REST API → Service → Repository). Which direction do the dependencies point? Which direction *should* they point in Clean Architecture?
2. Identify one "humble object" in that system.
3. Write (on paper) the interface a use case would call if it needs to send an email — without importing any email library. Where would the interface live? Where would the implementation live?
