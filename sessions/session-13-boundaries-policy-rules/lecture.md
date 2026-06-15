# Session 13 — Boundaries, Policy & Business Rules

*A guided lesson. Stop at the **Pause** prompts and answer before reading on.*

**Before you start**
- Sessions 3–5 (SOLID) and Session 12 (component principles) are prerequisites.
- The Dependency Inversion Principle (session 5) is central to how boundaries are crossed.

**By the end you'll be able to:**
- Define what architecture is for (keeping options open, not choosing frameworks).
- Explain what a "boundary" is and where to draw one.
- Distinguish entities, use cases, and interface adapters.
- Explain the concept of Screaming Architecture.
- Apply the concept of policy level to decide how to organize code.

---

## Motivation

You're three years into a project. The team is fast. Then someone says: "Let's switch from MySQL to PostgreSQL." And the estimate comes back: **six months**. Why? Because the database is wired into every layer — business rules, UI logic, everywhere. Architecture is about making sure that switch costs six **days**, not six months.

> **Pause.** Think of a system you've used or built. Is the business logic visible? Or is it buried under Spring annotations, JPA entities, and HTTP controllers?

---

## What architecture is for

> *Architecture is not about making things work. It is about keeping your options open.*

The primary purpose of software architecture is to **minimize the human resources required to build and maintain the required system**. A good architect defers decisions that don't need to be made yet: the database, the web framework, the deployment platform. These are details. Business rules are not.

> **Pause.** A team decides on Spring Boot on the first day of the project. According to Uncle Bob, what has this team done wrong? What should they have decided first?

---

## Boundaries

A **boundary** separates things that change at different rates or for different reasons. A boundary is a seam in the code where the concrete meets the abstract — where you place an interface so the inner, higher-level code never imports the outer, lower-level code.

![Boundary: business rule calls OutputPort interface; Presenter implements it](./assets/boundary-anatomy.png)

The business rule calls an abstract `OutputPort`. The Presenter implements `OutputPort`. Source code dependency goes *inward* (Presenter → interface); flow of control goes *outward* (business rule calls Presenter via the interface). This is DIP enabling a boundary.

![Drawing boundaries: which components belong inside vs outside the line](./assets/drawing-boundaries.png)

Here is what the violation looks like — and the fix:

```java
// BAD — business rule imports the web framework directly
import org.springframework.web.bind.annotation.*;

public class ProcessLoanApplication {
    @Autowired SpringMvcController controller;  // ← crosses boundary!

    public void apply(LoanRequest req) {
        // business logic...
    }
}
```

```java
// GOOD — boundary protected by interface (DIP)
public class ProcessLoanApplication {
    OutputPort output;  // interface defined in THIS circle

    public void apply(LoanRequest req) {
        // business logic...
        output.presentResult(result);  // never knows which presenter
    }
}

// In the outer circle:
class LoanPresenter implements OutputPort {
    // converts result to view model — Spring MVC lives here
}
```

> **Pause.** What would happen if `ProcessLoanApplication` directly imported `LoanPresenter`? Which test would become impossible to write?

---

## Levels and policy

Every statement in a program is a **policy** — a rule for transforming input to output. Policies that change for the same reasons and at the same time belong together; those that change for different reasons belong in different components.

**Level**: the distance from the inputs and outputs. The further a policy is from both I/O, the higher its level — and the more stable it should be.

![Policy level: higher level = further from I/O = more stable](./assets/policy-and-level.png)

Think of policy levels as concentric rings: the outer ring is I/O (keyboard, screen, database, network); the inner ring is your core business logic. A change to the outer ring (e.g., switch from REST to GraphQL) should never force the inner ring to change.

Example: encryption algorithm (processes input → encrypted output) is high-level. Code that reads keystrokes or writes to a socket is low-level. The high-level encryption component should not depend on the low-level I/O component. If it does, changes to the console API will force the encryption component to recompile.

---

## Business Rules: Entities and Use Cases

![Business rules: entities and use cases](./assets/business-rules-entities.png)

**Entities** — enterprise-wide critical business rules. They are plain objects (no framework imports) that encode the rules that *define the business*, not just this application. A `Loan` object that knows how to calculate interest is an entity. It would be valid even if you had no web UI, no database.

```java
// Entity: pure business object, no imports from outer layers
public class Loan {
    private final double principal;
    private final double annualRate;
    private final int termMonths;

    // No Spring, no JPA, no Jackson — just business rules
    public double calculateMonthlyPayment() {
        double r = annualRate / 12.0;
        return principal * r / (1 - Math.pow(1 + r, -termMonths));
    }
}
```

**Use Cases** — application-specific business rules. They orchestrate the flow of data to and from entities. A `ProcessLoanApplication` use case:
1. Takes input data (application, applicant)
2. Calls entity `Loan.calculateMonthlyPayment()`
3. Calls entity `Applicant.getMonthlyIncome()`
4. Produces output data (approved/rejected + terms)

Use cases know about entities but nothing about databases, web frameworks, or UI.

```java
// Use Case: orchestrates entities, no framework
public class ProcessLoanApplication {
    LoanRepository repo;     // interface only — no SQL
    OutputPort output;       // interface only — no HTTP

    public void apply(String applicantId, double amount, int months) {
        Applicant applicant = repo.findById(applicantId);
        Loan loan = new Loan(amount, applicant.getCreditRate(), months);

        if (loan.calculateMonthlyPayment() > applicant.getMonthlyIncome() * 0.4) {
            output.presentRejection("Monthly payment exceeds 40% of income");
        } else {
            output.presentApproval(loan);
        }
    }
}
```

> **Pause.** Which layer does `LoanRepository` live in? Its interface or its implementation?

---

## Interface Adapters

The **interface adapters** layer converts data between the format useful to use cases/entities and the format useful to external systems (the database, the web, the UI).

- **Controllers**: receive HTTP requests, convert to data structures the use case accepts.
- **Presenters**: receive use case output, convert to view models the UI can render.
- **Gateways**: abstract the database; use cases call an interface `UserRepository`; the gateway implements that interface using SQL.

None of these details are mentioned in the inner layers. The inner layers are completely ignorant of SQL, HTTP, or HTML.

---

## Screaming Architecture

> *Your codebase should scream its purpose, not its framework.*

If you look at the top-level package structure of a Spring Boot project and see `controllers`, `repositories`, `services` — it is screaming "we use Spring" not "we process loan applications."

![Screaming Architecture: package structure that reveals the domain](./assets/screaming-architecture.png)

A codebase that screams its domain:

```
com.example.loans/
  entities/
    Loan.java
    Applicant.java
  usecases/
    ProcessLoanApplication.java
    CalculateMonthlyPayment.java
  gateways/
    LoanRepository.java (interface)
  adapters/
    web/
      LoanController.java
    db/
      LoanRepositoryImpl.java
```

The domain is visible. The Spring annotation is an implementation detail in `adapters/`.

---

## Recap

- **Architecture** is about keeping options open, not locking them down.
- A **boundary** is a seam where an interface separates high-level from low-level code — DIP enables this.
- **Higher-level policy** = further from I/O = should be more stable.
- **Entities**: enterprise business rules, no imports. **Use cases**: application rules, orchestrate entities. **Adapters**: convert formats.
- **Screaming Architecture**: package structure reveals the domain, not the framework.

---

## Glossary

| Term | Meaning |
|---|---|
| Architecture | The set of decisions that keep options open by separating concerns. |
| Boundary | A seam in the code separating high-level policy from low-level details. |
| Policy | A rule transforming input to output. Higher level = more stable. |
| Entity | A pure business rule object with no framework or database imports. |
| Use Case | Application-specific rule that orchestrates entities, with no UI or DB imports. |
| Interface Adapter | Converts data between the domain format and external systems. |
| Screaming Architecture | A codebase whose structure reveals its domain purpose, not its framework. |
| OutputPort | An interface defined in the inner layer, implemented by the outer layer (DIP at boundaries). |

---

## Exercise

**Reading:** CA chapters 15–21.

**Conceptual exercise:**
1. Take any application you've written or used. Name two things that are **entities** (pure business rules, no framework dependency).
2. Name one **use case** (orchestrates entities, has no UI/DB import).
3. Name one thing in the **interface adapter** layer (converts between domain and external).
4. Look at the top-level package/folder structure. Does it scream the domain or the framework? How would you rename things to make it scream the domain?

---

## Take it home

> Look at the top-level package/folder structure of any project you have access to. Write one sentence each:
> - Does it scream its domain or its framework?
> - What is the most important "entity" class that should exist (pure business rule, no framework)?
> - Is that class actually free of framework annotations?
