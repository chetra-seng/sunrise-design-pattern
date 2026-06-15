# Session 15 — Capstone Reviews & Better Living with Patterns

*The final session. Today is presentation day and synthesis.*

**Today's agenda:**
1. Capstone presentations: 5–10 minutes each, with peer feedback.
2. Discussion: "Better Living with Patterns" — when NOT to use a pattern; anti-patterns; what comes next.

---

## Part 1 — Capstone Presentations

The capstone is a synthesis exercise: you are handed a large, messy Java class (or several), and your job is to recognize the problems and refactor toward a cleaner design. Today you present what you found and what you did about it.

### How to prepare a good presentation (5–10 min)

- **Slide 1 — Before:** Show a snippet of the worst part. Name the smell: which SOLID principle is violated? Which symptom (rigidity, fragility, immobility)?
- **Slide 2 — Diagnosis:** Show your component diagram of the original design. Where are the cycles? Where does the dependency arrow point the wrong way?
- **Slide 3 — Patterns applied:** For each of the 5+ patterns: show the interface + one concrete class. Explain in one sentence what problem it solves here.
- **Slide 4 — After:** Show the component diagram of the refactored design. Does it satisfy the Dependency Rule?
- **Slide 5 — What you'd do differently:** The most valuable learning is what you'd change if you started over.

### What each presenter covers

- What SOLID violations did you find? (show a before snippet)
- How did you reorganise toward Clean Architecture? (entities, use cases, adapters)
- Which 5+ patterns did you apply? For each: which class is which role?
- Show one example where the pattern made the code genuinely simpler (or where it didn't and you removed it).

### Peer review checklist

- Does the structure scream the domain (Screaming Architecture)?
- Are entities free of framework imports?
- Do use cases test without Spring / the database?
- Is the Dependency Rule respected (all dependencies point inward)?

---

### Worked example — Before vs After

To illustrate the capstone task, here is a representative "god class" and what the refactored version looks like.

```java
// BEFORE — a god class from the legacy app
public class OrderManager {
    public void processOrder(Order order) {
        // 1. Tax calculation (hardcoded US)
        double tax = order.getTotal() * 0.08;

        // 2. Payment (hardcoded Stripe)
        StripeClient stripe = new StripeClient("sk_live_...");
        stripe.charge(order.getTotal() + tax, order.getCard());

        // 3. Email (hardcoded SMTP)
        SMTPMailer mailer = new SMTPMailer("smtp.sendgrid.net");
        mailer.send(order.getCustomerEmail(), "Order confirmed: " + order.getId());

        // 4. Inventory update (direct SQL)
        Connection conn = DriverManager.getConnection("jdbc:mysql://...");
        conn.prepareStatement("UPDATE inventory SET qty=qty-? WHERE id=?")
            .executeUpdate(order.getQuantity(), order.getProductId());

        // 5. Audit log (hardcoded file path)
        FileWriter log = new FileWriter("/var/log/orders.log");
        log.write("Order " + order.getId() + " processed at " + new Date());
    }
}
```

Count the violations: SRP (5 reasons to change), OCP (can't add PayPal without editing this), DIP (depends on Stripe, SMTP, MySQL concretely). Your capstone task: untangle this.

```java
// AFTER — each concern in its own place
public class ProcessOrder {
    TaxCalculator tax;      // interface — swap country, no code change
    PaymentGateway payment; // interface — swap Stripe for PayPal
    Mailer mailer;          // interface — swap SMTP for SES
    InventoryGateway inv;   // interface — swap MySQL for warehouse API
    AuditLog audit;         // interface — swap file for database

    public void execute(Order order) {
        double total = order.getTotal() + tax.calculate(order);
        payment.charge(total, order.getCard());
        mailer.send(order.getCustomerEmail(), confirmation(order));
        inv.decrement(order.getProductId(), order.getQuantity());
        audit.log("Order " + order.getId() + " processed");
    }
}
```

Pause: "How many patterns are implicit in the 'AFTER' version? Name them."

---

## Part 2 — Better Living with Patterns

### Keep it Simple

> *Design patterns are not the goal. Good design is the goal.*

Patterns are a vocabulary and a toolbox. Using five patterns where one would do is overengineering. The goal is always the simplest design that works and is maintainable.

![The mindset of a pattern-aware developer](./assets/pattern-mindset.png)

### You know you need a pattern when...

- You see that the problem you're solving is one you've solved before — or that the pattern's intent matches your situation.
- You identify *what varies* (session 1's first principle) and realise it needs to be encapsulated.
- You see a design smell: rigidity, fragility, needless complexity, duplication.

### You don't need a pattern when...

- The simpler design works and is readable without it.
- The pattern introduces indirection that obscures more than it reveals.
- You'd be adding the pattern for its own sake (pattern for pattern's sake = "patternitis").
- The code is unlikely to change in the direction the pattern prepares for.

> **Patternitis**: the compulsive urge to see patterns everywhere and apply them regardless of need. The cure: ask "What problem does this pattern solve in my specific code, right now?"

---

### Refactoring toward patterns

Patterns often emerge from refactoring, not from design up-front:
1. Start with simple code.
2. Let requirements arrive.
3. When you see duplication, apply the principle ("encapsulate what varies").
4. The pattern reveals itself — you're not forcing it, you're recognizing it.

> *Don't force patterns in. Let the forces in the problem do the work.*

#### Anti-example: Patternitis in action

```java
// Patternitis — pattern for pattern's sake
interface OrderProcessingStrategy {
    void process(Order order);
}

class StandardOrderProcessingStrategy implements OrderProcessingStrategy {
    public void process(Order order) {
        // ... only ever one implementation, never swapped
    }
}

class OrderProcessorFactory {
    public static OrderProcessingStrategy create() {
        return new StandardOrderProcessingStrategy();
    }
}
```

Three classes doing the job of one. No requirement exists that order processing ever varies. This is patternitis: patterns applied prophylactically, not in response to a real force.

Pause: "How do you know when a pattern is solving a problem vs. when you're adding it 'just in case'? What question should you ask?"

---

### Pattern categories — a tour of patterns we haven't covered

![All GoF patterns by category](./assets/pattern-categories.png)

Patterns we covered in depth: **Strategy, Observer, Decorator, Factory Method, Abstract Factory, Singleton, Command, Adapter, Facade, Template Method, Iterator, Composite, State, Proxy, MVC**.

Patterns we touched briefly or didn't cover: Builder, Bridge, Chain of Responsibility, Flyweight, Mediator, Memento, Prototype, Visitor, Interpreter — see HFDP Appendix. Each has a page with intent + class diagram.

For each one not covered: read the intent. Ask: "Does any code I've written resemble this problem?" If yes, read the full chapter when you need it.

---

### What comes next

**Domain-Driven Design (DDD):** Eric Evans. Where SOLID and GoF give you tools for individual classes and objects, DDD gives you tools for entire domains — bounded contexts, aggregates, repositories. It answers: how do you model a complex business domain so the code and the business people use the same language?

**Hexagonal Architecture (Ports and Adapters):** Alistair Cockburn. A practical, named form of what we've called 'Clean Architecture.' Ports = the interfaces in the inner layer. Adapters = the implementations in the outer layer. The application is in the center; the world plugs into it through ports.

**Event Sourcing and CQRS:** Instead of storing current state, store every event that led to the state. Command Query Responsibility Segregation separates read models from write models. Powerful when audit history or distributed systems are involved.

**Evolutionary Architecture** — Neil Ford et al. Building systems that can change over time. Fitness functions. Applies when architecture must adapt to emerging requirements.

**CUPID principles** — Dan North. A response to SOLID: Composable, Unix philosophy, Predictable, Idiomatic, Domain-based. A complement, not a replacement.

---

## Closing thoughts

You started this course with a duck that couldn't fly properly and a messy `orderPizza()` method. You've since learned to:
- Name and describe why things go wrong (SOLID).
- Recognize recurring solutions (GoF patterns).
- Organize systems at scale (component principles + Clean Architecture).
- Know when *not* to use a pattern.

The goal was never to know all the patterns. The goal was to develop judgment — to look at code and ask the right questions: *What varies? What should be stable? What depends on what?* Those questions never stop being useful.

---

## Recap

- Design patterns are a vocabulary and a toolbox — not the goal. Good design is the goal.
- Use a pattern when you can name the problem it solves in your specific code, right now.
- Don't use a pattern when the simpler design reads clearly, or when the indirection hides more than it reveals.
- Patterns often emerge from refactoring: start simple, let requirements arrive, encapsulate what varies.
- Patternitis — overuse of patterns — is a real failure mode, just as pattern-blindness is.

---

## Glossary

| Term | Meaning |
|---|---|
| Patternitis | Compulsive pattern use regardless of need — the opposite of "design smell" is not "add a pattern." |
| Anti-pattern | A commonly used approach that looks like a solution but makes things worse. |
| Compound Pattern | Two or more patterns combined to solve a recurring problem (e.g., MVC). |
| DDD | Domain-Driven Design: building models that speak the domain language. |
| Hexagonal Architecture | Ports and Adapters: the app is in the center, the world plugs in through interfaces. |
| God Class | A class that knows too much and does too much — the primary target of refactoring. |

---

## Final checklist

Before you leave the course, make sure you can:

- [ ] Draw the Duck from session 1 and explain what changed and why.
- [ ] Name the 5 SOLID principles and give a one-sentence definition of each.
- [ ] Name 8+ GoF patterns and describe each in one sentence.
- [ ] Explain the Dependency Rule in Clean Architecture.
- [ ] Look at a piece of code and identify which principle or pattern it violates or could benefit from.

---

## Take it home

Look at your capstone code. For each pattern you applied, write one sentence: "Without this pattern, I would have had to ____." If you can't finish that sentence, you may have a case of patternitis.
