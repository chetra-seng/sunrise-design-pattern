# Session 5 — DIP & SOLID in Practice

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Complete sessions 1–4. DIP is the capstone of the SOLID arc. It names the mechanism that makes SRP, OCP, LSP, and ISP work together.
- Mini-project #1 is assigned at the end of this session.

**By the end you'll be able to:**
- State the DIP and identify which dependencies are acceptable (stable) vs. dangerous (volatile).
- Apply the four DIP coding rules.
- Use Abstract Factory to remove a concrete dependency from the inside of a class.
- Explain how all five SOLID principles cooperate in a single, well-designed service.

---

## DIP — The Dependency Inversion Principle

### Definition

> "The Dependency Inversion Principle (DIP) tells us that the most flexible systems are those in which source-code dependencies refer only to abstractions, not to concretions."

In Java: every `import` and every variable declaration should name an interface or abstract class — not a concrete class — wherever that concrete class is volatile (likely to change).

### Volatile vs. stable concretions

The rule cannot be absolute. `String` is a concrete class, and we depend on it everywhere. But `String` is *extremely stable* — it never changes without years of warning and a major language version. We tolerate dependencies on stable things.

What we want to avoid:

> "It is the **volatile** concrete elements of our system that we want to avoid depending on."

A volatile element is one under active development: your own `MySqlOrderRepository`, the `PDFReportGenerator` you wrote last sprint, the third-party API wrapper your colleague is still redesigning. These change frequently. A source-code dependency on them is a time bomb.

> **Pause.** In your last project, name two concrete classes that changed more than once in the last month. For each, identify every class that imports it. How many classes would have to be recompiled (and retested) each time it changed?

### Stable abstractions

Every change to an abstract interface implies changes to its implementations — but changes to implementations rarely require changes to the interface. Interfaces are inherently more stable than their implementations.

Good practice: design interfaces once, add functionality to implementations without touching the interface. Callers never feel the change.

### The four DIP coding rules

1. **Don't refer to volatile concrete classes.** Refer to abstract interfaces instead. This forces you to use factories for object creation (see below).
2. **Don't derive from volatile concrete classes.** Inheritance is the strongest and most rigid source relationship; use it only with stable abstractions.
3. **Don't override concrete functions.** You inherit the concrete function's dependencies. Declare the function abstract on the interface and provide multiple implementations.
4. **Never mention the name of anything concrete and volatile.** A restatement of the principle itself — if the name of a volatile concrete appears in your source file, you have a DIP violation.

---

## Abstract Factory

DIP has two rules:
1. High-level modules should not depend on low-level modules. Both should depend on abstractions.
2. Abstractions should not depend on details. Details (concrete implementations) should depend on abstractions.

Think of baking a cake: the recipe (high-level) says "use butter." It doesn't say "use Anchor Butter from aisle 5." The ingredient list is the abstraction. You can change brands without changing the recipe. DIP says write code the same way — your business logic says "use a payment gateway," not "use Stripe."

> **Pause.** Look at this one import: `import com.stripe.Stripe;` at the top of your business logic class. How many of the two DIP rules does this violate, and why?

The problem: to use an object of type `ConcreteImpl`, *someone* must write `new ConcreteImpl()`. That `new` is a source-code dependency on the concrete class. You cannot avoid it entirely — but you can confine it.

![Abstract Factory pattern for managing the DIP](./assets/dip-abstract-factory.png)

The pattern:
- Define a `ServiceFactory` **interface** with a method `makeSvc()` that returns a `Service` (also an interface).
- Write a `ServiceFactoryImpl` class that implements `ServiceFactory` and contains the `new ConcreteImpl()`.
- The `Application` imports only `Service` and `ServiceFactory` — both abstractions.
- The `main` component instantiates `ServiceFactoryImpl` and places it behind the `ServiceFactory` interface.

The curved line in the diagram is an **architectural boundary**. All source-code dependencies cross it pointing toward the abstract side (left). The flow of control crosses it the other way — from `Application` through the interface to `ServiceFactoryImpl` and `ConcreteImpl` at runtime.

That inversion — source dependency opposite to flow of control — is exactly what the name "Dependency Inversion" refers to.

### Where concrete dependencies live

DIP violations cannot be eliminated entirely. The goal is to gather them in one place:

> "DIP violations can't be entirely removed, but they can be gathered into a small number of concrete components and kept separate from the rest of the system."

That place is **`main`** (or an equivalent bootstrapper / composition root). `main` knows everything: it instantiates all the concrete factories and wires them together. Everything else stays abstract.

![The DB and UI depend on the business rules, not the other way round](./assets/dip-db-ui-depend-on-business-rules.png)

The payoff: your business rules never import your database or your UI. The database and UI are *plugins* to the business rules, not the other way around.

> **Pause.** Session 2 showed dependency inversion with a tiny two-class example (`ReportService` → `ReportWriter` interface). How is Abstract Factory a generalization of that idea? What does the factory add that the simple interface didn't?

---

## SOLID in Practice — all five at once

Here is a small order-processing service. Each SOLID principle appears explicitly.

| Class | Kind | What it knows about |
|---|---|---|
| `OrderProcessor` | business rule | only the two interfaces below |
| `OrderRepository` | interface | nothing — it is the abstraction |
| `Mailer` | interface | nothing — it is the abstraction |
| `MySqlOrderRepo` | concrete, implements `OrderRepository` | the database |
| `SmtpMailer` | concrete, implements `Mailer` | the mail server |
| `AppFactory` | interface (Abstract Factory) | `OrderProcessor` |
| `AppFactoryImpl` | concrete, implements `AppFactory` | every concrete class — the only place that says `new MySqlOrderRepo()` |
| `Main` | composition root | `AppFactoryImpl`, and nothing else concrete |

Compare this with the Abstract Factory figure above: `OrderProcessor` plays *Application*, `Mailer` and `OrderRepository` play *Service*, `SmtpMailer` and `MySqlOrderRepo` play *Concrete Impl*, and `AppFactory` / `AppFactoryImpl` play *Service Factory* / *Service Factory Impl*. Everything concrete sits below the curved line.

- **SRP**: `OrderProcessor` answers to one actor (the business owner). `MySqlOrderRepo` answers to the DBA team. `SmtpMailer` answers to the infrastructure team. Each has one reason to change.
- **OCP**: adding a new `Mailer` (say, `SendGridMailer`) requires only a new class that implements `Mailer`. `OrderProcessor` never changes.
- **LSP**: `MySqlOrderRepo` and any future `PostgresOrderRepo` are fully substitutable implementations of `OrderRepository`. `OrderProcessor` doesn't care which one it gets.
- **ISP**: `OrderRepository` declares only what `OrderProcessor` needs — a single method, `findById`. It does not expose administrative DB operations.
- **DIP**: `OrderProcessor` imports only interfaces (`OrderRepository`, `Mailer`). `MySqlOrderRepo` and `SmtpMailer` live on the other side of the architectural boundary, instantiated by `AppFactoryImpl` in `main`.

---

## SOLID as a system

The five principles reinforce each other. When you violate one, you often violate others:

- SRP violation → classes that change for multiple reasons → merge conflicts, accidental coupling.
- OCP violation → need to modify existing classes for new requirements → every new feature is a liability.
- LSP violation → substitution fails → callers need instanceof checks → fragility.
- ISP violation → fat interfaces → unnecessary recompilation when unrelated methods change.
- DIP violation → depend on concretions → can't test without the database → can't swap implementations.

**The test smell**: if you need a running database to test business logic, you've violated DIP. If you need to update ten files for a new payment method, you've violated OCP. If you need instanceof to call a method, you've violated LSP. Tests are the canary in the coal mine for SOLID violations.

> **Pause.** Take the processOrder() function from session 1. Name which SOLID principle each of its four violations breaks.

Here is a small Cambodian banking example that shows all five principles at once:

```java
// ISP: the calculator needs one thing from a loan type, so the interface has one method
public interface LoanType {
    double annualRate();
}

// OCP: a new loan type is a new class. LoanCalculator never changes.
// LSP: either one can stand in wherever a LoanType is expected.
public class PersonalLoan implements LoanType {
    public double annualRate() { return 0.12; }
}
public class MortgageLoan implements LoanType {
    public double annualRate() { return 0.045; }
}

// SRP: one reason to change — the loan calculation rule
// DIP: depends on LoanType (abstraction), never on PersonalLoan (concrete)
public class LoanCalculator {
    public double monthlyPayment(double principal, LoanType type, int months) {
        double r = type.annualRate() / 12;
        return principal * r / (1 - Math.pow(1 + r, -months));
    }
}

// Usage: a $10,000 personal loan over 24 months → about $470.73 a month
double payment = new LoanCalculator().monthlyPayment(10_000, new PersonalLoan(), 24);
```

---

## Exercise — Wire it all together with DIP

Open the exercise project (this folder) in IntelliJ.

`MySqlOrderRepo.java` and `SmtpMailer.java` are provided and fully implemented (simple stubs for this exercise). `OrderProcessor.java` is an empty shell, and the three interfaces have no methods yet.

> **Heads-up:** this project does **not compile** until you finish Step 3, because `Main` already calls `factory.createOrderProcessor()`. Work through the steps in order; the compile errors disappear one by one.

### Step 1 — introduce the abstractions (~15 min)

Fill in `// TODO:` in `OrderRepository.java` and `Mailer.java` (the interfaces). Declare exactly the methods `OrderProcessor` needs:
- `OrderRepository`: `findById(int id)` returns a `String` (the order description).
- `Mailer`: `sendConfirmation(String email, String order)`.

### Step 2 — fix OrderProcessor (~10 min)

Fill in `// TODO:` in `OrderProcessor.java` so that it:
- Takes an `OrderRepository` and a `Mailer` in its constructor (not the concrete types).
- Has a `process(int orderId, String customerEmail)` method that finds the order and sends a confirmation.
- Names zero concrete classes.

### Step 3 — wire with Abstract Factory (~10 min)

Fill in `// TODO:` in `AppFactory.java` (the interface, declare `createOrderProcessor()`) and `AppFactoryImpl.java` (the implementation, instantiate the concrete classes and return an `OrderProcessor`).

`Main.java` already exists and calls `AppFactory factory = new AppFactoryImpl()`. You should not need to change it.

Press ▶ next to `main` in `Main.java` in IntelliJ. The solution will be handed out after class.

Expected output:
```
Processing order 42 for alice@example.com
Found order: Order #42 - Standing Desk
Sending confirmation to alice@example.com: Order #42 - Standing Desk
Order 42 processed.
```

---

## Mini-project #1 (assigned now, due session 8)

Take a real or provided legacy class of 200–400 lines. Apply all five SOLID principles:
1. Identify the actors — split by SRP.
2. Find the hot spots — make them open for extension by introducing abstractions (OCP).
3. Check every hierarchy for substitutability — fix LSP violations.
4. Audit every interface — segregate fat ones (ISP).
5. Invert every volatile concrete dependency — move them behind interfaces and into factories (DIP).

Submit a before/after class diagram and annotated code explaining which principle each change implements and why.

---

## Recap

- **DIP**: source dependencies should point only to abstractions. Volatile concretions should not be named in business-rule code.
- Volatility is the criterion: stable things (standard library, mature frameworks) may be depended on concretely. Your own fast-changing code should be hidden behind interfaces.
- **Abstract Factory** isolates the `new ConcreteType()` call, confining DIP violations to `main`.
- All five SOLID principles cooperate: SRP separates actors; OCP/DIP protect high-level policy from low-level change; LSP ensures substitutability; ISP prevents accidental coupling through fat interfaces.

## Glossary

| Term | Meaning |
|---|---|
| DIP | Source-code dependencies should refer only to abstractions, not volatile concretions |
| Volatile | Subject to frequent change — the concrete classes you wrote this sprint |
| Stable abstraction | An interface that changes rarely; implementations change without affecting callers |
| Abstract Factory | A pattern that confines `new ConcreteType()` to one concrete component, keeping abstractions clean |
| Composition root | The single place (`main`) where all concrete types are instantiated and wired |
| Architectural boundary | The curved line in a DIP diagram: source dependencies cross it pointing toward abstractions; control flow crosses it the other way |

## Take it home

Find a service class in a project you've worked on. List every `import` statement. Classify each import as:
- (a) A stable abstraction (interface or stable library type) — acceptable DIP
- (b) A volatile concrete class — DIP violation

For each (b), write one sentence describing the interface you would introduce and what you would name it.
