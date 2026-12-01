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

![The Clean Architecture: Entities at the centre, then Use Cases, Interface Adapters, and Frameworks & Drivers; dependencies point inward](./assets/concentric-circles.png)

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

Nothing in an inner circle can know anything about an outer circle. The inner circles define interfaces; the outer circles implement them. In the picture above, that is the meaning of the arrows on the left: every one of them points toward the centre.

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

    public void apply(LoanRequest request) {
        Applicant applicant = repo.findById(request.applicantId);        // no SQL
        Loan loan = new Loan(request.amount, applicant.getCreditRate(), request.months);

        if (applicant.canAfford(loan.calculateMonthlyPayment())) {
            output.presentApproval(applicant.getName(), loan);           // no HTTP, no console
        } else {
            output.presentRejection(applicant.getName(), "Monthly payment exceeds 40% of income");
        }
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

### Code example

```java
// Presenter is TESTABLE — pure logic, no screen
class LoanPresenter implements OutputPort {
    LoanViewModel viewModel = new LoanViewModel();

    public void presentApproval(String applicantName, Loan loan) {
        viewModel.headline = "Loan APPROVED for " + applicantName;
        viewModel.detail   = "Monthly payment: $"
                           + String.format("%.2f", loan.calculateMonthlyPayment())
                           + " for " + loan.getTermMonths() + " months";
    }
}

// A test needs no Spring, no DB, no HTTP — just the presenter (JUnit shown here)
@Test
void presents_approval_correctly() {
    LoanPresenter presenter = new LoanPresenter();
    presenter.presentApproval("Sokha", new Loan(10000, 0.12, 24));

    assertEquals("Loan APPROVED for Sokha", presenter.viewModel.headline);
    assertEquals("Monthly payment: $470.73 for 24 months", presenter.viewModel.detail);
}

// The VIEW is the Humble Object — it copies strings to the screen and nothing else
class ConsoleView {
    void render(LoanViewModel vm) {
        System.out.println(vm.headline);   // reads, doesn't compute
        System.out.println(vm.detail);
    }
}
```

The pattern: push all testable logic into a thin layer next to the humble object, leaving the humble object with nothing but pass-through code.

---

## Partial Boundaries

A full boundary is expensive. You need an interface on each side, plain data structures to carry across, and enough discipline to keep the two sides separately compilable. Sometimes you suspect you *might* need a boundary one day, but cannot justify that cost now. The book offers three cheaper versions.

**1. Skip the last step.** Do all the design work for a full boundary — interfaces, data structures, everything — but keep both sides in the same component. You pay for the design but not for separate deployment. The risk: with nothing enforcing the line, dependencies quietly leak across it.

**2. One-dimensional boundary (Strategy).** Put an interface on one side only. The client uses `ServiceBoundary`; `ServiceImpl` implements it.

![A one-dimensional boundary: the Client depends on a ServiceBoundary interface that ServiceImpl implements. The dashed arrow is the shortcut nothing prevents](./assets/partial-boundary-strategy.png)

You have seen this shape since session 6. Its weak point is the dashed arrow: nothing stops a tired developer from calling `ServiceImpl` directly.

**3. Facade.** Even simpler: no interface at all. A `Facade` class lists the services as methods and passes each call on to classes the client is not supposed to touch.

![A Facade as a boundary: the Client calls the Facade, which forwards to Service1 to Service4](./assets/partial-boundary-facade.png)

The catch is that the client still depends, through the facade, on every service class behind it. A change to one of them can force the client to recompile.

Which one to pick? The honest answer from the book: you guess, you watch, and you upgrade to a full boundary when the pain of not having one shows up. Building every boundary in full "just in case" is its own mistake — over-engineering costs real time too.

> **Pause.** In this session's exercise project, the use case talks to the database through `LoanRepository`. Which of the three partial boundaries is that closest to? What would make it a *full* boundary?

---

## Services: Great and Small

"We split it into microservices, so the architecture is clean." Not necessarily. A service is a way of **deploying** code. A boundary is about which code is allowed to **know** about which other code. You can have either without the other.

The book takes apart two common beliefs:

- **"Services are decoupled."** They are decoupled at the level of variables, but they still share data. Add one field to a record that passes between five services and all five change, in step.
- **"Services can be developed and deployed independently."** Only as far as the first belief holds. If they share data or behavior, their teams have to coordinate anyway.

The example is the taxi aggregator from session 4, built as a handful of services. Then marketing announces a new feature: delivering *kittens*. Finding a driver, choosing one, dispatching, billing — every service has to change, because the new feature cuts across all of them.

The fix is not "more services". It is the same thing you have practised for fourteen sessions: inside each service, put the part that varies behind an abstraction and let the new feature plug in as a new class (the OCP), with dependencies pointing at the stable policy (the DIP). The boundaries that matter are drawn **inside and across** services, following the Dependency Rule. A service is just one possible box to draw them on.

---

## The Test Boundary

Tests are part of the system, and they obey the Dependency Rule like everything else. Picture them as the **outermost circle**: tests depend on the code; nothing in the code depends on the tests. They are also the most independently deployable component there is — you never ship them to production.

That position creates a trap, the **fragile tests problem**. If tests are tightly coupled to the system, a small change breaks hundreds of them. The classic case is checking a business rule by driving the screen: move one button and a test about interest calculation fails. Developers then become afraid to change the code, which is the opposite of what tests are for.

Two habits keep tests on the right side of the boundary:

- **Do not test through volatile things.** Test business rules by calling the use case, not the GUI. That is exactly why the Presenter above was separated from the View.
- **Give tests their own way in.** The book calls it a *testing API*: a set of entry points that lets a test reach the business rules directly, skipping the slow and awkward parts — the database, security checks, the network. In our loan project, `ProcessLoanApplication` with an in-memory repository and a fake `OutputPort` *is* that way in.

> **Pause.** You want to test "a loan is rejected when the payment is more than 40% of income". Which classes from the exercise project does your test create? Which ones does it not need at all?

---

## The Main Component

`main()` is the lowest-level policy in the system — it is in the outermost circle. It creates all the concrete implementations, wires up the dependency graph (who implements which interface), and hands off to the application.

```java
// Main() is a plugin — the lowest-level policy
public class Main {
    public static void main(String[] args) {
        // Wire up the dependency graph: the only place concrete classes are named
        InMemoryLoanRepository repo = new InMemoryLoanRepository();   // or a SQL one
        LoanPresenter presenter     = new LoanPresenter();
        ConsoleView view            = new ConsoleView();

        // Inner circles know nothing about this wiring
        ProcessLoanApplication useCase = new ProcessLoanApplication(repo, presenter);
        LoanController controller      = new LoanController(useCase, presenter, view);

        // Hand off. In a web app this is where the framework would take over.
        controller.submit("A-100", "10000", "24");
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

Mini-project #2 is due this session: your small app using at least 4 design patterns (assigned in session 11). Bring your code and a brief write-up naming which class plays which role in each pattern.

---

## Capstone project — assigned

**Capstone:** Refactor a provided medium-sized legacy app toward Clean Architecture, applying SOLID principles and at least 5 design patterns. Unzip `capstone.zip` and open the `capstone` folder in IntelliJ. Its `src/main/java/TrainingCenter.java` is a single large class with mixed concerns that works and prints a known output. The project's `README.md` has the full brief. Your goal is to:
1. Identify and name the violations (which SOLID principles are broken, which patterns are missing).
2. Refactor toward Clean Architecture — separate entities, use cases, adapters.
3. Apply at least 5 patterns (Strategy, Observer, Factory, Decorator, etc.) where they genuinely improve the design.
4. Keep the behavior: your version must print exactly what `expected-output.txt` in the capstone project contains.
5. Document the before-and-after with a component diagram.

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

## Exercise — Finish a Clean Architecture project (~35 min)

Open this exercise folder in IntelliJ IDEA. For the first time in this course the code under `src/main/java` is split into **packages**, one per circle:

| Folder | Circle | Contents |
|---|---|---|
| `entities/` | Entities | `Loan`, `Applicant` |
| `usecases/` | Use Cases | `ProcessLoanApplication`, plus the interfaces it owns: `LoanRepository`, `OutputPort`, and the plain-data `LoanRequest` |
| `adapters/` | Interface Adapters | `LoanController`, `LoanPresenter`, `LoanViewModel`, `ConsoleView`, `InMemoryLoanRepository` |
| `main/` | Frameworks & Drivers | `Main` — wires everything |

### Step 1 — read the imports (~5 min)

Before writing anything, open every file and look only at its `import` lines. Fill in this table:

| Package | Imports from |
|---|---|
| `entities` | ? |
| `usecases` | ? |
| `adapters` | ? |
| `main` | ? |

Every arrow should point inward. `entities` should import nothing at all.

### Step 2 — the use case (~10 min)

Implement `ProcessLoanApplication.apply(...)` following the `// TODO:` steps. You may only use the types already imported at the top of that file.

### Step 3 — the presenter (~10 min)

Implement the two methods of `LoanPresenter`. All formatting belongs here, not in `ConsoleView`.

### Step 4 — run it

In IntelliJ, open `src/main/java/main/Main.java` and press the green ▶ next to `main`.

Expected output:

```
Loan APPROVED for Sokha
Monthly payment: $470.73 for 24 months

Loan REJECTED for Dara
Reason: Monthly payment exceeds 40% of income

```

### Step 5 — prove the boundary works (~10 min)

Write a second repository, `src/main/java/adapters/FileLoanRepository.java`, that returns one hard-coded applicant of your own (pretend it read a file). Change **one line** in `Main` to use it. Then answer: how many files in `entities/` and `usecases/` did you open? It should be zero.

A finished version of Steps 2–4 is in the solution (handed out after class).

**Reading:** CA chapters 22–32.

**On paper, if you have time:**
1. Draw the dependency diagram of a 3-layer system you know (e.g., Spring REST API → Service → Repository). Which direction do the dependencies point? Which direction *should* they point in Clean Architecture?
2. Identify one "humble object" in that system.
3. Write the interface a use case would call if it needs to send an email — without importing any email library. Where would the interface live? Where would the implementation live?
