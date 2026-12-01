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

Here is the book's first example. The business rules need to save data, but they should not know *which* database does it. So they talk to a `DatabaseInterface`, and a `DatabaseAccess` class implements it. The red line is the boundary:

![The boundary line: BusinessRules and DatabaseInterface above it; DatabaseAccess and Database below it](./assets/drawing-boundaries.png)

Look at the two arrows that cross the line. Both point **up**, toward the business rules. `DatabaseAccess` knows about the business rules' interface; the business rules know nothing about `DatabaseAccess`. You could replace the whole bottom half and the top half would not be recompiled.

Do the same for the GUI and you get a **plugin architecture**: the business rules sit in the middle, and the database and the GUI plug into them.

![The database and the GUI are plugins to the business rules: every arrow crosses a boundary pointing inward](./assets/plugin-architecture.png)

### What crossing a boundary looks like in code

A boundary crossing is nothing more exotic than a function on one side calling a function on the other. The only question is which way the **source-code dependency** points. There are two cases.

When a lower-level `Client` calls a higher-level `Service`, the call and the dependency go the same way. Nothing special is needed:

![Flow of control crosses the boundary from a lower level to a higher level: Client calls Service directly](./assets/boundary-anatomy.png)

When a higher-level `Client` must call a lower-level `ServiceImpl`, we put an interface on the client's side of the line. Control still flows left to right, but `ServiceImpl` now depends on the interface — the dependency crosses the boundary **against** the flow of control:

![Crossing the boundary against the flow of control: Client calls a Service interface that ServiceImpl implements](./assets/boundary-against-flow.png)

That second picture is the DIP from session 5, and it is the single trick every boundary in this module is built from.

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

The book's example is a tiny encryption program: read a character, translate it, write it out.

![A simple encryption program: data flows from Read Char through Translate to Write Char; the dashed source-code dependencies point at Translate](./assets/policy-encryption-dataflow.png)

`Translate` is the furthest from both the input and the output, so it is the **highest-level** policy. Reading and writing characters are the lowest. It is tempting to write it like this:

```java
// WRONG: the high-level policy names the low-level I/O functions
void encrypt() {
    while (true) {
        writeChar(translate(readChar()));
    }
}
```

Now `encrypt` depends on the console. Change how characters are read and the encryption code is touched too. The better design gives `Encrypt` two interfaces that it owns, and lets the console classes implement them:

![A better architecture: Encrypt owns the CharReader and CharWriter interfaces; ConsoleReader and ConsoleWriter implement them](./assets/policy-and-level.png)

Everything inside the dashed line is high-level policy. The console classes are outside it and depend on it. A change to the outer ring — a file instead of the keyboard, GraphQL instead of REST — never forces the inner ring to change.

---

## Business Rules: Entities and Use Cases

**Entities** — enterprise-wide critical business rules. They are plain objects (no framework imports) that encode the rules that *define the business*, not just this application. A `Loan` object that knows how to calculate interest is an entity. It would be valid even if you had no web UI, no database.

![The Loan entity as a UML class: three pieces of critical business data and three critical business rules](./assets/business-rules-entities.png)

The top half is *critical business data* (principle, rate, period). The bottom half is the *critical business rules* that work on it. Data and rules together, with nothing else: that is an entity.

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

In the session 14 exercise project (`session-14-clean-architecture`), `src/main/java` is laid out this way — `entities`, `usecases`, `adapters`, `main` — and you will complete it next session. Open it now and read only the folder and file names. Can you tell what the system does?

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
