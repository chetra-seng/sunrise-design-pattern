---
layout: section
---

# 4. LSP & ISP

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

<img :src="'/lsp-license-conforms.png'" style="max-height: 220px; margin: 0 auto;" />

`Billing` calls `calcFee()` on a `License`.  
`PersonalLicense` and `BusinessLicense` each compute fees differently.  

`Billing` never inspects which subtype it holds → **full substitutability** → LSP conforms ✓

---
layout: default
---

# LSP — The Canonical Violation

<img :src="'/lsp-square-rectangle.png'" style="max-height: 200px; margin: 0 auto;" />

`Square extends Rectangle`. The caller assumes independent width/height:

```java
r.setWidth(5);
r.setHeight(2);
assert r.area() == 10;  // fails if r is a Square
```

The "fix" is `if (r instanceof Square) { … }` — which **proves non-substitutability**.  
The types are not in an LSP relationship.

---
layout: default
---

# Pause — Discuss

> Why is the `instanceof` check evidence of an LSP violation rather than a solution to it?

---
layout: default
---

# LSP Is Not Only About Inheritance

A taxi aggregator dispatches drivers through each company's REST service. Every company uses one URL format:

`purplecab.com/driver/Bob/pickupAddress/24 Maple St./pickupTime/153/destination/ORD`

Acme's programmers shorten `destination` to `dest`. Now the caller needs:

```java
if (driver.getDispatchUri().startsWith("acme.com")) {
    // build the URL the Acme way
}
```

Same smell as `instanceof Square`: Acme's service is **not substitutable**.

---
layout: default
---

# LSP — The Fix in Java

Stop saying "a Square is a Rectangle". Both are Shapes, and neither promises more than it can keep.

```java
public interface Shape {
    int area();
}

public class Rectangle implements Shape {
    protected int width, height;
    public void setWidth(int w)  { this.width = w; }
    public void setHeight(int h) { this.height = h; }
    public int area() { return width * height; }
}

public class Square implements Shape {           // NOT extends Rectangle
    private int side;
    public void setSide(int side) { this.side = side; }
    public int area() { return side * side; }
}
```

`stretch(new Square(5))` no longer compiles. The compiler now catches the bug.

---
layout: default
---

# Pause — Discuss

> Name an example from any domain where a "mathematical is-a" breaks a "behavioral is-a": e.g., a Circle is a Shape, but does that mean a Circle is always substitutable for every Shape in every context?

---
layout: two-cols
layoutClass: gap-12
---

# ISP — Fat Interface

<img :src="'/isp-fat-interface.png'" style="height: 220px; max-width: 100%; object-fit: contain;" />

`OPS` has `op1`, `op2`, `op3`.  
Each user uses **only one** operation.  

In Java: `User1` imports `OPS` → depends on all three → recompiled when `op2` changes.

::right::

# ISP — Segregated

<img :src="'/isp-segregated.png'" style="height: 220px; max-width: 100%; object-fit: contain;" />

Separate interfaces per user.  
`User1` imports only `U1Ops` → only recompiled when `op1` changes.

> "It is harmful to depend on modules that contain more than you need."

---
layout: default
---

# Pause — Discuss

> Does the ISP problem exist in Python or Ruby? Why or why not? (*Hint: think about when a source-code dependency actually forces recompilation.*)

---
layout: default
---

# ISP at the Architecture Level

<img :src="'/isp-architecture-level.png'" style="max-height: 150px; margin: 0 auto;" />

System **S** uses Framework **F**. F is bound to Database **D**.

- D has features F never uses, so S does not care about them
- A change to those features can still force F, then S, to be redeployed
- A failure in them can break F and S

---
layout: default
---

# ISP — The Fix in Java

```java
public interface Printer         { void print(String doc); }
public interface DocumentScanner { void scan(String doc);  }
public interface Fax             { void fax(String doc);   }

public class SimplePrinter implements Printer {           // only what it can do
    public void print(String doc) {
        System.out.println("Printing: " + doc);
    }
}

// a device that really does all three says so
public class OfficeMachine implements Printer, DocumentScanner, Fax { /* ... */ }
```

Before, `SimplePrinter` had to throw `UnsupportedOperationException` from `scan()` and `fax()`.
Now a caller holding a `Printer` *cannot* ask it to scan.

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

In IntelliJ, press ▶ next to `main` in `Main.java` first. The project compiles and shows the bug:

```
Rectangle area: 10 (expected 10)
Square area: 4 (expected 10)   <-- LSP violation
```

1. Declare `int area();` in `Shape`
2. `Rectangle implements Shape`
3. `Square implements Shape` — one `side` field, **does not extend** `Rectangle`
4. `stretch(new Square(5))` no longer compiles. Good. Follow the TODO in `Main`

Expected:
```
Rectangle area: 10
Square area: 25
```

---
layout: default
---

# Exercise — Part B: Segregate SimplePrinter

`MultiFunctionDevice` forces `SimplePrinter` to stub `scan()` and `fax()`:

```
Printing: Annual Report
SimplePrinter cannot scan   <-- forced to implement a method it cannot honor
```

1. Declare one method each in `Printer`, `DocumentScanner`, `Fax`
2. `SimplePrinter implements Printer` only; delete the two stubs
3. In `Main`, hold it as a `Printer` and delete the `try` block

Expected:
```
Printing: Annual Report
```

---
layout: default
---

# Recap

- **LSP**: subtypes must be substitutable. The symptom of violation is an `instanceof` check in the caller.
- Mathematical "is-a" ≠ behavioral "is-a". `Square` breaks Rectangle's width/height independence invariant.
- **ISP**: don't force clients to depend on methods they don't use. Split fat interfaces into per-client ones.
- At the architecture level: don't bring in a module that carries more than you need — the same idea, one level up.
