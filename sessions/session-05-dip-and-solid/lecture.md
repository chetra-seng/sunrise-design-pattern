# 5. The Dependency Inversion Principle, and SOLID in Practice

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Complete sessions 1–4. Today's principle is the last letter of SOLID. It is the tool that lets the other four work together.
- Mini-project #1 is assigned at the end of this session.

**By the end you'll be able to:**
- Say what the **D** in SOLID stands for, and name all five SOLID principles.
- State the Dependency Inversion Principle, and tell a safe dependency (on something **stable**) from a risky one (on something **volatile**, that changes often).
- Apply the four coding rules of Dependency Inversion.
- Use the Abstract Factory pattern to keep `new ConcreteClass()` out of your business code.
- Explain how all five SOLID principles work together in one small service.

---

## The five SOLID principles

| Letter | Full name | Plain words |
|---|---|---|
| S | Single Responsibility Principle | A class serves one group of people. |
| O | Open-Closed Principle | Add behavior by adding code, not editing it. |
| L | Liskov Substitution Principle | A child class must work anywhere its parent is expected. |
| I | Interface Segregation Principle | Don't make a class depend on methods it doesn't use. |
| **D** | **Dependency Inversion Principle** | Important business code should not depend on details like the database. |

This lesson is about the last one, in bold. Books shorten it to **DIP**; here we mostly write it out.

### Words we need first

- **Depends on.** Class A *depends on* class B if A's source code names B — in an `import`, a variable type, or a `new B()`. If B changes, A may have to change or be rebuilt.
- **Concrete class** — a normal class you can create with `new`, such as `MySqlOrderRepo`.
- **Abstraction** — an `interface` or `abstract class`. It names *what* can be done, not *how*. Example: `OrderRepository`.
- **High-level code** — the business rules, the reason the program exists ("when an order is placed, confirm it by email").
- **Low-level code** — the details: which database, which mail server, which screen.
- **Stable** — rarely changes. **Volatile** — changes often.

---

## D — The Dependency Inversion Principle

### The idea in plain words

**Important business code should not name the details it uses. It should talk to interfaces, and the details should implement those interfaces.**

The classic way to state it has two rules:
1. High-level code should not depend on low-level code. Both should depend on abstractions.
2. Abstractions should not depend on details. Details (the concrete classes) should depend on abstractions.

Think of baking a cake. The recipe (high-level) says "use butter." It doesn't say "use Anchor Butter from aisle 5." The recipe names the *kind* of ingredient — the abstraction. You can change brands without rewriting the recipe. Dependency Inversion says write code the same way: your business code says "use a payment gateway," not "use Stripe."

> **Pause.** Look at this one import: `import com.stripe.Stripe;` at the top of your business logic class. Which of the two rules above does it break, and why?

The book's wording:

> "The Dependency Inversion Principle (DIP) tells us that the most flexible systems are those in which source-code dependencies refer only to abstractions, not to concretions."

("Concretions" just means concrete classes.) In Java: every `import` and every variable type in your business code should name an interface or abstract class — not a concrete class — whenever that concrete class is likely to change.

### Volatile vs. stable

The rule can't be absolute. `String` is a concrete class, and we use it everywhere. That's fine, because `String` is *extremely stable* — it almost never changes. Depending on stable things is safe.

What we want to avoid:

> "It is the **volatile** concrete elements of our system that we want to avoid depending on."

A volatile class is one that is still being worked on: your own `MySqlOrderRepo`, the `PDFReportGenerator` you wrote last week, the wrapper around another company's service that your colleague is still redesigning. These change often. Every class that names them gets dragged along each time.

> **Pause.** In your last project, name two concrete classes that changed more than once in a month. For each, find every class that imports it. How many classes had to be rebuilt (and retested) each time it changed?

### Why interfaces are the stable thing

Every change to an interface forces a change to every class that implements it. But a change inside one implementing class almost never forces a change to the interface. So interfaces change **less often** than the classes behind them.

Good designers work to keep interfaces still, and add behavior by adding new implementations. That is why the rule is "depend on abstractions": you choose to depend on the thing that moves least.

### The four coding rules

1. **Don't refer to volatile concrete classes.** Refer to interfaces instead. (This means you need another way to create objects — see Abstract Factory below.)
2. **Don't extend volatile concrete classes.** Inheritance is the strongest, most rigid kind of dependency; only extend stable things.
3. **Don't override concrete methods.** When you override a concrete method, you still inherit everything it depends on. Instead, make the method abstract in an interface and write several implementations.
4. **Never mention the name of anything concrete and volatile.** This just restates the principle: if a volatile concrete class name appears in your business code, the rule is broken.

### The break in Java

```java
public class OrderProcessor {
    private final MySqlOrderRepo repo = new MySqlOrderRepo();   // names a volatile concrete class
    private final SmtpMailer mailer   = new SmtpMailer();       // and another

    public void process(int orderId, String customerEmail) {
        String order = repo.findById(orderId);
        mailer.sendConfirmation(customerEmail, order);
    }
}
```

`OrderProcessor` is the business rule. `MySqlOrderRepo` talks to a MySQL database; `SmtpMailer` talks to a mail server. What it costs:

- You can't test `process()` without a real database and a real mail server.
- Switching to a different database (say PostgreSQL) means editing the **business rule**.
- Every change inside `MySqlOrderRepo` forces `OrderProcessor` to be rebuilt.

The business rule depends on the details. We want the opposite.

---

## Abstract Factory — keep `new` out of business code

To use an object of type `ConcreteImpl`, *someone* must write `new ConcreteImpl()`. That `new` is a dependency on the concrete class. You can't get rid of it — but you can move it to one place.

![Abstract Factory pattern for managing the DIP](./assets/dip-abstract-factory.png)

How the pattern works:
- `Service` is an **interface** — what the application needs done.
- `ServiceFactory` is an **interface** with a method `makeSvc()` that returns a `Service`.
- `ServiceFactoryImpl` is a class that implements `ServiceFactory`. It is the one place that says `new ConcreteImpl()`.
- `Application` imports only `Service` and `ServiceFactory` — both interfaces.
- `main` creates a `ServiceFactoryImpl` and hands it to the application as a `ServiceFactory`.

The curved line in the diagram is an **architectural boundary** — a border between the important code (above) and the details (below). Every dependency arrow crosses it pointing *up*, toward the interfaces. But when the program runs, the calls go the other way: from `Application`, through the interface, down to `ConcreteImpl`.

The dependency arrows point opposite to the direction the calls travel. That flip is the "inversion" in Dependency Inversion. (You first saw this in session 2, where `ReportService` talked to the `ReportWriter` interface instead of `ConsoleReportWriter`.)

### The fix in Java

```java
public class OrderProcessor {
    private final OrderRepository repo;     // interface
    private final Mailer mailer;            // interface

    public OrderProcessor(OrderRepository repo, Mailer mailer) {
        this.repo   = repo;
        this.mailer = mailer;
    }

    public void process(int orderId, String customerEmail) {
        String order = repo.findById(orderId);
        mailer.sendConfirmation(customerEmail, order);
    }
}

public class AppFactoryImpl implements AppFactory {   // the only place with "new"
    public OrderProcessor createOrderProcessor() {
        return new OrderProcessor(new MySqlOrderRepo(), new SmtpMailer());
    }
}
```

`OrderProcessor` now names no concrete class. Only `AppFactoryImpl` knows about MySQL and the mail server.

### Where the concrete names live — `main`

You can never remove every dependency on concrete classes. The goal is to gather them in one place:

> "DIP violations can't be entirely removed, but they can be gathered into a small number of concrete components and kept separate from the rest of the system."

That place is **`main`**. The book calls it the place where everything is created and connected; you'll also hear it called the **composition root**. `main` is allowed to know every concrete class — that is its whole job:

```java
public class Main {
    public static void main(String[] args) {
        AppFactory factory = new AppFactoryImpl();          // the one concrete name
        OrderProcessor processor = factory.createOrderProcessor();
        processor.process(42, "alice@example.com");
    }
}
```

Everything else talks only in interfaces. Swap `AppFactoryImpl` for a `TestFactoryImpl` and the same business rule runs against fake versions — no database needed.

![The DB and UI depend on the business rules, not the other way round](./assets/dip-db-ui-depend-on-business-rules.png)

The payoff: your business rules never import the database code or the user interface (the screens). In the diagram, the database and the user interface point *at* the business rules. They are **plugins** — parts you can swap without touching the core.

> **Pause.** Session 2 showed dependency inversion with a tiny two-class example (`ReportService` → `ReportWriter` interface). How is Abstract Factory a bigger version of that idea? What does the factory add that the simple interface didn't?

---

## SOLID in Practice — all five at once

Here is the small order-processing service from the exercise. Each SOLID principle shows up in it.

| Class | Kind | What it knows about |
|---|---|---|
| `OrderProcessor` | business rule | only the two interfaces below |
| `OrderRepository` | interface | nothing — it is the abstraction |
| `Mailer` | interface | nothing — it is the abstraction |
| `MySqlOrderRepo` | concrete, implements `OrderRepository` | the database |
| `SmtpMailer` | concrete, implements `Mailer` | the mail server |
| `AppFactory` | interface (Abstract Factory) | `OrderProcessor` |
| `AppFactoryImpl` | concrete, implements `AppFactory` | every concrete class — the only place that says `new MySqlOrderRepo()` |
| `Main` | the starting point (composition root) | `AppFactoryImpl`, and nothing else concrete |

Compare with the Abstract Factory diagram above: `OrderProcessor` plays *Application*; `Mailer` and `OrderRepository` play *Service*; `SmtpMailer` and `MySqlOrderRepo` play *Concrete Impl*; `AppFactory` / `AppFactoryImpl` play *Service Factory* / *Service Factory Impl*. Everything concrete sits below the curved line.

- **S — Single Responsibility:** `OrderProcessor` serves one group (the business owner). `MySqlOrderRepo` serves the database team. `SmtpMailer` serves the team that runs the mail server. Each has one reason to change.
- **O — Open-Closed:** adding a new mailer (say, `SendGridMailer`) means writing one new class that implements `Mailer`. `OrderProcessor` never changes.
- **L — Liskov Substitution:** `MySqlOrderRepo` and any future `PostgresOrderRepo` can each be swapped in as an `OrderRepository`. `OrderProcessor` doesn't care which one it gets.
- **I — Interface Segregation:** `OrderRepository` has only what `OrderProcessor` needs — one method, `findById`. It doesn't expose database admin operations.
- **D — Dependency Inversion:** `OrderProcessor` imports only interfaces (`OrderRepository`, `Mailer`). The concrete classes live below the boundary and are created by `AppFactoryImpl`.

Here is a second, smaller example from Cambodian banking that shows all five:

```java
// I: the calculator needs one thing from a loan type, so the interface has one method
public interface LoanType {
    double annualRate();
}

// O: a new loan type is a new class. LoanCalculator never changes.
// L: either one can be swapped in wherever a LoanType is expected.
public class PersonalLoan implements LoanType {
    public double annualRate() { return 0.12; }
}
public class MortgageLoan implements LoanType {
    public double annualRate() { return 0.045; }
}

// S: one reason to change — the loan calculation rule
// D: depends on LoanType (interface), never on PersonalLoan (concrete)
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

## SOLID as a team

The five principles support each other. Break one, and you often break others:

| Break this… | …and you get |
|---|---|
| S — Single Responsibility | Classes that change for several groups → merge conflicts, a change for one group breaks another |
| O — Open-Closed | Every new feature means editing working classes → every feature is a risk |
| L — Liskov Substitution | Swapping fails → callers need `instanceof` checks → fragile code |
| I — Interface Segregation | Fat interfaces → classes rebuilt when methods they don't use change |
| D — Dependency Inversion | Business code names concrete classes → can't test without the database, can't swap parts |

**Your tests give it away.** If you need a running database to test a business rule, Dependency Inversion is broken. If adding a payment method means editing ten files, Open-Closed is broken. If you need `instanceof` to call a method, Liskov Substitution is broken.

> **Pause.** Go back to `processOrder()` from session 1: the tax hard-coded for New York, `new StripeAPI("key_123")`, and `System.out.println`. For each problem, which SOLID letter does it break?

---

## Exercise — Wire it all together with Dependency Inversion

Open the exercise project (this folder) in IntelliJ.

`MySqlOrderRepo.java` and `SmtpMailer.java` are provided and fully implemented (simple stand-ins for this exercise). `OrderProcessor.java` is an empty shell, and the three interfaces have no methods yet.

> **Heads-up:** this project does **not compile** until you finish Step 3, because `Main` already calls `factory.createOrderProcessor()`. Work through the steps in order; the compile errors disappear one by one.

### Step 1 — add the interfaces (~15 min)

Fill in `// TODO:` in `OrderRepository.java` and `Mailer.java` (the interfaces). Declare exactly the methods `OrderProcessor` needs:
- `OrderRepository`: `findById(int id)` returns a `String` (the order description).
- `Mailer`: `sendConfirmation(String email, String order)`.

### Step 2 — fix OrderProcessor (~10 min)

Fill in `// TODO:` in `OrderProcessor.java` so that it:
- Takes an `OrderRepository` and a `Mailer` in its constructor (not the concrete classes).
- Has a `process(int orderId, String customerEmail)` method that finds the order and sends a confirmation.
- Names zero concrete classes.

### Step 3 — wire with Abstract Factory (~10 min)

Fill in `// TODO:` in `AppFactory.java` (the interface: declare `createOrderProcessor()`) and `AppFactoryImpl.java` (the class: create the concrete classes and return an `OrderProcessor`).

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
1. **S** — Find the groups of people the class serves, and split it so each class serves one.
2. **O** — Find the places where new features keep getting added, and make them open for extension by adding interfaces.
3. **L** — Check every parent/child family: can each child be swapped in for its parent? Fix the ones that can't.
4. **I** — Check every interface: split the fat ones.
5. **D** — Move every volatile concrete dependency behind an interface, and create the concrete classes in a factory.

Submit a before/after class diagram and code comments explaining which principle each change applies and why.

---

## Recap

- **D — Dependency Inversion:** business code should name only interfaces. Volatile concrete classes should not appear in business-rule code.
- Volatility decides: stable things (like `String` and the Java standard library) are fine to use directly. Your own fast-changing classes should hide behind interfaces.
- **Abstract Factory** moves `new ConcreteClass()` into one factory class, and `main` creates the factory.
- The boundary: dependency arrows point toward the interfaces; calls at runtime travel the other way. That flip is the "inversion."
- All five work together: **S** separates the groups of people; **O** and **D** shield business rules from details; **L** keeps swaps safe; **I** keeps interfaces small.

## Glossary

| Term | Meaning |
|---|---|
| Depends on | A names B in its source code (import, type, `new`), so a change to B can affect A |
| Concrete class | A normal class you can create with `new` |
| Abstraction | An interface or abstract class: says *what*, not *how* |
| Dependency Inversion Principle (DIP) | Business code should depend on abstractions, not on volatile concrete classes |
| Volatile | Changes often — e.g. the classes you wrote this week |
| Stable abstraction | An interface that rarely changes; the classes behind it can change without affecting callers |
| Abstract Factory | A pattern that puts `new ConcreteClass()` in one factory class, so the rest of the code stays abstract |
| Composition root | The one place (`main`) where all concrete classes are created and connected |
| Architectural boundary | The curved line in the diagram: dependencies cross it toward the interfaces; calls cross it the other way |

## Take it home

Find a service class in a project you've worked on. List every `import` statement. Mark each import as:
- (a) stable — an interface, or a stable library type like `String` — this is fine
- (b) a volatile concrete class — this breaks Dependency Inversion

For each (b), write one sentence describing the interface you would add and what you would name it.
