---
layout: section
---

# 5. Dependency Inversion & SOLID in Practice

The **D** in SOLID — and all five together

---
layout: default
---

# Learning Objectives

<v-click>

- Say what the **D** in SOLID stands for, and name **all five** principles

</v-click>
<v-click>

- State the Dependency Inversion Principle: business code names only **interfaces**

</v-click>
<v-click>

- Tell **stable** (rarely changes) from **volatile** (changes often)

</v-click>
<v-click>

- Use **Abstract Factory** to keep `new ConcreteClass()` out of business code

</v-click>
<v-click>

- See all **five SOLID principles** working together in one service

</v-click>

---
layout: default
---

# The Five SOLID Principles

| Letter | Full name | Plain words |
|---|---|---|
| S | Single Responsibility | A class serves one group of people |
| O | Open-Closed | Add behavior by adding code, not editing it |
| L | Liskov Substitution | A child class works wherever its parent does |
| I | Interface Segregation | Don't depend on methods you don't use |
| **D** | **Dependency Inversion** | Business code doesn't depend on details |

This lesson: the last one, in bold. Books shorten it to **DIP**.

---
layout: default
---

# Words We Need First

**Depends on** — A's code names B (`import`, a variable type, `new B()`). If B changes, A may have to change.

**Concrete class** — a normal class you create with `new`: `MySqlOrderRepo`.  
**Abstraction** — an `interface` or `abstract class`: says *what*, not *how*: `OrderRepository`.

**High-level** — the business rules ("confirm each order by email").  
**Low-level** — the details: which database, which mail server, which screen.

**Stable** — rarely changes. **Volatile** — changes often.

---
layout: default
---

# D — The Idea in Plain Words

Business code should **not name the details** it uses. It talks to interfaces; the details implement them.

1. High-level code should not depend on low-level code. **Both depend on abstractions.**
2. Abstractions should not depend on details. **Details depend on abstractions.**

<br>

A recipe says "use butter" — not "use Anchor Butter from aisle 5".  
Your business code says "use a payment gateway" — not "use Stripe".

---
layout: default
---

# Pause — Discuss

> Look at this one import: `import com.stripe.Stripe;` at the top of your business logic class. Which of the two rules does it break, and why?

---
layout: statement
---

> "The most flexible systems are those in which source-code dependencies  
> refer only to abstractions, not to concretions."
>
> — Robert C. Martin, *Clean Architecture* ("concretions" = concrete classes)

---
layout: default
---

# Volatile vs. Stable

`java.lang.String` is concrete. We use it everywhere. That's fine — it's **extremely stable**.

**Volatile** = still being worked on: your own `MySqlOrderRepo`, the `PDFReportGenerator` your colleague is still redesigning.

Rule: **never name a volatile concrete class in business code**.

The four coding rules:
1. Don't **refer to** volatile concrete classes — use interfaces
2. Don't **extend** volatile concrete classes
3. Don't **override** concrete methods — make them abstract in an interface
4. Never **mention the name** of anything concrete and volatile

---
layout: default
---

# Why Interfaces Are the Stable Thing

Change an interface → every class that implements it must change.  
Change one implementing class → the interface usually does **not** change.

So interfaces change **less often** than the classes behind them.

Good designers keep interfaces still, and add behavior by adding new implementations.

"Depend on abstractions" = choose to depend on the thing that moves least.

---
layout: default
---

# Pause — Discuss

> In your last project, name two concrete classes that changed more than once in a month. For each, find every class that imports it. How many classes had to be rebuilt (and retested) each time it changed?

---
layout: default
---

# The Break in Java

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

What it costs:

- You can't test `process()` without a real database and mail server
- Switching to PostgreSQL means editing the **business rule**
- Every change inside `MySqlOrderRepo` forces `OrderProcessor` to be rebuilt

The business rule depends on the details. We want the opposite.

---
layout: default
---

# Abstract Factory — Keep `new` in One Place

<img :src="'/dip-abstract-factory.png'" style="max-height: 240px; margin: 0 auto;" />

`Application` imports only `Service` and `ServiceFactory` — both interfaces.  
`ServiceFactoryImpl` is the one place that says `new ConcreteImpl()` — below the line.

Curved line = **architectural boundary**. Dependency arrows cross it **upward**, toward the interfaces.  
Calls at runtime cross it **downward**. That flip is the **inversion**.

---
layout: default
---

# The Fix — Business Rule Names No Concrete Class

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

---
layout: default
---

# Main — Where Everything Is Created

```java
public class Main {
    public static void main(String[] args) {
        AppFactory factory = new AppFactoryImpl();          // the one concrete name
        OrderProcessor processor = factory.createOrderProcessor();
        processor.process(42, "alice@example.com");
    }
}
```

`Main` is allowed to know concrete classes. That is its whole job. (Also called the **composition root**.)

Everything else talks only in interfaces.
Swap `AppFactoryImpl` for a `TestFactoryImpl` and the same business rule runs against fakes.

---
layout: default
---

# Database and Screens Depend on Business Rules

<img :src="'/dip-db-ui-depend-on-business-rules.png'" style="max-height: 240px; margin: 0 auto;" />

Business rules name neither the database nor the user interface (the screens).  
Both are **plugins** to the business rules — swappable without touching the core.

---
layout: default
---

# Pause — Discuss

> Session 2 showed dependency inversion with a tiny two-class example (`ReportService` → `ReportWriter` interface). How is Abstract Factory a bigger version of that idea? What does the factory add that the simple interface didn't?

---
layout: default
---

# All Five SOLID Principles Together

| Class | Kind | Principle on show |
|---|---|---|
| `OrderProcessor` | business rule | **S** — serves one group; **D** — names only interfaces |
| `OrderRepository` | interface | **I** — one method, `findById` |
| `Mailer` | interface | **I** — one method |
| `MySqlOrderRepo`, `SmtpMailer` | concrete | **L** — can be swapped in for their interface |
| `AppFactory` | interface | **O** — new wiring without editing old code |
| `AppFactoryImpl` | concrete | **D** — the only class that says `new MySqlOrderRepo()` |

**S** Single Responsibility · **O** Open-Closed · **L** Liskov Substitution · **I** Interface Segregation · **D** Dependency Inversion

---
layout: default
---

# A Smaller Example — Cambodian Banking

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
```

$10,000 personal loan over 24 months → about **$470.73** a month.

---
layout: default
---

# SOLID as a Team — Break One, Break Others

| Break this… | …and you get |
|---|---|
| S — Single Responsibility | A change for one group breaks another; merge conflicts |
| O — Open-Closed | Every new feature means editing working classes |
| L — Liskov Substitution | Callers need `instanceof` checks |
| I — Interface Segregation | Classes rebuilt when unused methods change |
| D — Dependency Inversion | Can't test without the database; can't swap parts |

**Your tests give it away**: need a running database to test a business rule? **D** is broken.  
Ten files to add a payment method? **O** is broken. Need `instanceof`? **L** is broken.

---
layout: default
---

# Pause — Discuss

> Go back to `processOrder()` from session 1: the tax hard-coded for New York, `new StripeAPI("key_123")`, and `System.out.println`. For each problem, which SOLID letter does it break?

---
layout: section
---

# Exercise

## Wire it all together with Dependency Inversion

---
layout: default
---

# Exercise — All Five in One Service

`MySqlOrderRepo.java` and `SmtpMailer.java` are provided.  
`OrderProcessor.java` is an empty shell. The project does **not compile** until Step 3 is done.

**Step 1** (~15 min): fill in `OrderRepository.java` and `Mailer.java` (interfaces).

**Step 2** (~10 min): change `OrderProcessor` to take interface types in its constructor. Zero concrete class names.

**Step 3** (~10 min): fill in `AppFactory.java` (interface) and `AppFactoryImpl.java` (class that creates everything). `Main.java` is provided — don't change it.

Press ▶ next to `main` in `Main.java` in IntelliJ. Expected output:
```
Processing order 42 for alice@example.com
Found order: Order #42 - Standing Desk
Sending confirmation to alice@example.com: Order #42 - Standing Desk
Order 42 processed.
```

**Mini-project #1 assigned** — due session 8. See lecture for details.

---
layout: default
---

# Recap

- **D — Dependency Inversion**: business code names only interfaces. **Volatility** decides — stable things like `String` are fine to use directly.
- **Abstract Factory** puts `new ConcreteClass()` in one factory; `main` creates the factory.
- The boundary: dependency arrows point toward interfaces; runtime calls go the other way — that is the inversion.
- All five work together: **S** separates groups of people; **O** and **D** shield business rules; **L** keeps swaps safe; **I** keeps interfaces small.
