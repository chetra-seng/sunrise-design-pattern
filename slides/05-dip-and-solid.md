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

# Abstract Factory — Confine the `new`

<img src="../public/dip-abstract-factory.png" style="max-height: 240px; margin: 0 auto;" />

`Application` imports only `Service` (interface) and `ServiceFactory` (interface).  
`ServiceFactoryImpl` holds the `new ConcreteImpl()` — on the concrete side of the boundary.

Curved line = architectural boundary. Source dependencies cross it **toward abstractions**. Flow of control crosses it the **other way**.

---
layout: default
---

# DB and UI Depend on Business Rules

<img src="../public/dip-db-ui-depend-on-business-rules.png" style="max-height: 240px; margin: 0 auto;" />

Business rules name neither the database nor the UI.  
DB and UI are **plugins** to the business rules — swappable without touching the core.

---
layout: default
---

# All Five SOLID Principles Together

```
OrderProcessor          ← SRP: one actor (business owner)
  │ depends on ▼
  ├── OrderRepository   ← ISP: only the two operations OrderProcessor needs
  │   ▲ implements      ← LSP: MySqlOrderRepo fully substitutable
  │   MySqlOrderRepo
  └── Mailer            ← ISP: one method only
      ▲ implements      ← LSP: SmtpMailer substitutable for any Mailer
      SmtpMailer

AppFactory (interface)  ← OCP: add new OrderProcessor wiring without editing old code
AppFactoryImpl          ← DIP: the ONLY class that names concrete types; lives in main
```

**SRP** — separate actors. **OCP** — open factory, closed processor. **LSP** — swap implementations. **ISP** — small interfaces. **DIP** — name only abstractions.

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
`OrderProcessor.java` currently imports them directly.

**Step 1** (~15 min): fill in `OrderRepository.java` and `Mailer.java` (interfaces).

**Step 2** (~10 min): refactor `OrderProcessor` to take interface types in its constructor. Zero concrete imports.

**Step 3** (~10 min): fill in `AppFactory.java` (interface) and `AppFactoryImpl.java` (concrete, wires everything). `Main.java` is provided — don't change it.

Expected output:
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
