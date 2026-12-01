---
layout: section
---

# Session 5 — DIP & SOLID in Practice

---
layout: default
---

# Learning Objectives

<v-click>

- State the DIP: source dependencies refer only to **abstractions**

</v-click>
<v-click>

- Distinguish **volatile** from **stable** concretions

</v-click>
<v-click>

- Apply **Abstract Factory** to confine DIP violations to `main`

</v-click>
<v-click>

- Identify all **five SOLID principles** working together in one service

</v-click>

---
layout: statement
---

> "The most flexible systems are those in which source-code dependencies  
> refer only to abstractions, not to concretions."
>
> — Robert C. Martin, *Clean Architecture*

---
layout: default
---

# Volatile vs. Stable Concretions

`java.lang.String` is concrete. We depend on it everywhere. That's fine — it's **extremely stable**.

**Volatile** = under active development: your own `MySqlOrderRepo`, the `PDFGenerator` your colleague is still redesigning.

Rule: **never name a volatile concrete class in business-rule code**.

The four DIP coding rules:
1. Don't **refer to** volatile concrete classes
2. Don't **derive from** volatile concrete classes
3. Don't **override** concrete functions
4. Never **mention the name** of anything concrete and volatile

---
layout: default
---

# Stable Abstractions

Every change to an interface forces a change to its implementations.
A change to an implementation usually does **not** force a change to the interface.

So interfaces are **less volatile** than implementations.

Good designers work to keep interfaces still, and add behavior by adding implementations.

That is why the rule is "depend on abstractions": you are choosing to depend on the thing that moves least.

---
layout: default
---

# Pause — Discuss

> In your last project, name two concrete classes that changed more than once in the last month. For each, identify every class that imports it. How many classes would have to be recompiled (and retested) each time it changed?

---
layout: default
---

# The Violation in Java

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

- You cannot test `process()` without a database and a mail server
- Switching to PostgreSQL means editing the **business rule**
- Every change inside `MySqlOrderRepo` recompiles `OrderProcessor`

The business rule depends on the details. We want the opposite.

---
layout: default
---

# Abstract Factory — Confine the `new`

<img src="/dip-abstract-factory.png" style="max-height: 240px; margin: 0 auto;" />

`Application` imports only `Service` (interface) and `ServiceFactory` (interface).  
`ServiceFactoryImpl` holds the `new ConcreteImpl()` — on the concrete side of the boundary.

Curved line = architectural boundary. Source dependencies cross it **toward abstractions**. Flow of control crosses it the **other way**.

---
layout: default
---

# Pause — Discuss

> Look at this one import: `import com.stripe.Stripe;` at the top of your business logic class. How many of the two DIP rules does this violate, and why?

---
layout: default
---

# DB and UI Depend on Business Rules

<img src="/dip-db-ui-depend-on-business-rules.png" style="max-height: 240px; margin: 0 auto;" />

Business rules name neither the database nor the UI.  
DB and UI are **plugins** to the business rules — swappable without touching the core.

---
layout: default
---

# All Five SOLID Principles Together

| Class | Kind | Principle on show |
|---|---|---|
| `OrderProcessor` | business rule | **SRP** — one actor; **DIP** — names only interfaces |
| `OrderRepository` | interface | **ISP** — one method, `findById` |
| `Mailer` | interface | **ISP** — one method |
| `MySqlOrderRepo`, `SmtpMailer` | concrete | **LSP** — substitutable for their interface |
| `AppFactory` | interface | **OCP** — new wiring without editing old code |
| `AppFactoryImpl` | concrete | **DIP** — the only class that says `new MySqlOrderRepo()` |

**SRP** — separate actors. **OCP** — open factory, closed processor. **LSP** — swap implementations. **ISP** — small interfaces. **DIP** — name only abstractions.

---
layout: default
---

# The Business Rule Names No Concrete Class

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

# Main — The Composition Root

```java
public class Main {
    public static void main(String[] args) {
        AppFactory factory = new AppFactoryImpl();          // the one concrete name
        OrderProcessor processor = factory.createOrderProcessor();
        processor.process(42, "alice@example.com");
    }
}
```

`Main` is allowed to know concrete classes. That is its whole job.

Everything above `Main` in the design speaks only in interfaces.
Swap `AppFactoryImpl` for a `TestFactoryImpl` and the same business rule runs against fakes.

---
layout: default
---

# Pause — Discuss

> Take the processOrder() function from session 1. Name which SOLID principle each of its four violations breaks.

---
layout: section
---

# Exercise

## Wire it all together with DIP

---
layout: default
---

# Exercise — DIP All-Five Kata

`MySqlOrderRepo.java` and `SmtpMailer.java` are provided.  
`OrderProcessor.java` is an empty shell. The project does **not compile** until Step 3 is done.

**Step 1** (~15 min): fill in `OrderRepository.java` and `Mailer.java` (interfaces).

**Step 2** (~10 min): refactor `OrderProcessor` to take interface types in its constructor. Zero concrete imports.

**Step 3** (~10 min): fill in `AppFactory.java` (interface) and `AppFactoryImpl.java` (concrete, wires everything). `Main.java` is provided — don't change it.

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

- **DIP**: source dependencies → abstractions only. **Volatility** is the criterion — stable things (stdlib) are fine concrete.
- **Abstract Factory** isolates `new ConcreteType()` in `main`; the rest stays abstract.
- The curved architectural boundary: source dependencies cross toward abstractions; control flow crosses the other way — that is the inversion.
- All five SOLID principles cooperate: SRP separates actors; OCP/DIP shield high-level policy; LSP ensures substitutability; ISP prevents fat coupling.
