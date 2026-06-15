---
layout: section
---

# Session 4 — LSP & ISP

---
layout: default
---

# Learning Objectives

<v-click>

- State the LSP: **subtypes must be substitutable** for their base types

</v-click>
<v-click>

- Identify LSP violations by the **type-detection symptom** (`instanceof`)

</v-click>
<v-click>

- Explain why **Square/Rectangle** violates LSP despite the math

</v-click>
<v-click>

- State the ISP and **segregate a fat interface** into per-client ones

</v-click>

---
layout: statement
---

> "If for each object o1 of type S there is an object o2 of type T  
> such that for all programs P defined in terms of T, the behavior of P  
> is unchanged when o1 is substituted for o2 — then S is a subtype of T."
>
> — Barbara Liskov, 1988

---
layout: default
---

# LSP — A Conforming Example

<img src="../public/lsp-license-conforms.png" style="max-height: 220px; margin: 0 auto;" />

`Billing` calls `calcFee()` on a `License`.  
`PersonalLicense` and `BusinessLicense` each compute fees differently.  

`Billing` never inspects which subtype it holds → **full substitutability** → LSP conforms ✓

---
layout: default
---

# LSP — The Canonical Violation

<img src="../public/lsp-square-rectangle.png" style="max-height: 200px; margin: 0 auto;" />

`Square extends Rectangle`. The caller assumes independent width/height:

```java
r.setWidth(5);
r.setHeight(2);
assert r.area() == 10;  // fails if r is a Square
```

The "fix" is `if (r instanceof Square) { … }` — which **proves non-substitutability**.  
The types are not in an LSP relationship.

---
layout: image
image: ../public/lsp-services-example.png
backgroundSize: contain
---

---
layout: two-cols
---

# ISP — The Fat Interface Problem

<img src="../public/isp-fat-interface.png" style="max-height: 220px;" />

`OPS` has `op1`, `op2`, `op3`.  
Each user uses **only one** operation.  

In Java: `User1` imports `OPS` → depends on all three → recompiled when `op2` changes.

::right::

# ISP — Segregated

<img src="../public/isp-segregated.png" style="max-height: 220px;" />

Separate interfaces per user.  
`User1` imports only `U1Ops` → only recompiled when `op1` changes.

> "It is harmful to depend on modules that contain more than you need."

---
layout: image
image: ../public/isp-architecture-level.png
backgroundSize: contain
---

---
layout: statement
---

> "The lesson here is that depending on something that carries **baggage that you don't need** can cause you troubles that you didn't expect."
>
> — Robert C. Martin, *Clean Architecture*

---
layout: section
---

# Exercise

## Fix an LSP violation; segregate a fat interface

---
layout: default
---

# Exercise — Part A: Fix Square/Rectangle

`Rectangle.java` and `Square.java` are provided. `Main.java` has an assertion that fails when `Square` is substituted for `Rectangle`.

Fill in `Shape.java` (interface with `area()`). Refactor both classes to implement `Shape` directly — **neither extends the other**.

Expected:
```
Rectangle area: 10
Square area: 25
LSP check passed.
```

**Part B: Segregate SimplePrinter**

`MultiFunctionDevice` forces `SimplePrinter` to stub `scan()` and `fax()`.

Fill in `Printer.java`, `Scanner.java`, `Fax.java`. Refactor `SimplePrinter` to implement only `Printer`.

Expected additional output:
```
Printing: Annual Report
SimplePrinter does not support scan or fax.
```

---
layout: default
---

# Recap

- **LSP**: subtypes must be substitutable. The symptom of violation is an `instanceof` check in the caller.
- Mathematical "is-a" ≠ behavioral "is-a". `Square` breaks Rectangle's width/height independence invariant.
- **ISP**: don't force clients to depend on methods they don't use. Split fat interfaces into per-client ones.
- At the architecture level: don't bring in a module that carries more than you need — the same idea, one level up.
