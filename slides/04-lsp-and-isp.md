---
layout: section
---

# 4. Liskov Substitution & Interface Segregation

The **L** and the **I** in SOLID

---
layout: default
---

# Learning Objectives

<v-click>

- Say what the **L** and the **I** in SOLID stand for

</v-click>
<v-click>

- State the Liskov Substitution Principle: **a child type must work anywhere its parent does**

</v-click>
<v-click>

- Spot a break by its warning sign: the caller checks the class with **`instanceof`**

</v-click>
<v-click>

- Explain why **Square extends Rectangle** breaks it, even though the maths says yes

</v-click>
<v-click>

- State the Interface Segregation Principle and **split a fat interface** into one per user

</v-click>

---
layout: default
---

# The Five SOLID Principles

| Letter | Full name | Plain words |
|---|---|---|
| S | Single Responsibility | A class serves one group of people |
| O | Open-Closed | Add behavior by adding code, not editing it |
| **L** | **Liskov Substitution** | A child class works wherever its parent does |
| **I** | **Interface Segregation** | Don't depend on methods you don't use |
| D | Dependency Inversion | Business code doesn't depend on details |

This lesson: the two in bold. Books shorten them to **LSP** and **ISP**.

---
layout: default
---

# Words We Need First

**Parent type / child type** — `Square extends Rectangle`: `Rectangle` is the parent, `Square` the child.  
`PersonalLicense implements License`: `License` is the parent type. The book calls a child type a **subtype**.

**Caller** (or client, user) — any code that uses a class. `Billing` calls `license.calcFee()` → `Billing` is the caller.

**Interface** — a Java `interface`: a list of methods a class promises to provide.

---
layout: default
---

# L — The Idea in Plain Words

If your code works with a **parent type**, it must keep working when you hand it **any child** of that type —

**without checking which child it got.**

<br>

"Substitution" = swapping one thing in for another.  
A child class must be safe to swap in for its parent.

---
layout: statement
---

> "If for each object o1 of type S there is an object o2 of type T  
> such that for all programs P defined in terms of T, the behavior of P  
> is unchanged when o1 is substituted for o2 — then S is a subtype of T."
>
> — Barbara Liskov, 1988 *(the original wording — no need to memorize)*

---
layout: default
---

# L — An Example That Follows the Rule

<img :src="'/lsp-license-conforms.png'" style="max-height: 220px; margin: 0 auto;" />

`Billing` calls `calcFee()` on a `License`.  
`PersonalLicense` and `BusinessLicense` each work out the fee their own way.

`Billing` never checks which kind it has → **safe to swap** → follows the rule ✓

---
layout: default
---

# L — The Classic Break

<img :src="'/lsp-square-rectangle.png'" style="max-height: 200px; margin: 0 auto;" />

`Square extends Rectangle`. The caller expects width and height to be set separately:

```java
r.setWidth(5);
r.setHeight(2);
assert r.area() == 10;  // fails if r is a Square
```

The "fix" is `if (r instanceof Square) { … }` — which **proves** a `Square` can't be swapped in.  
"Is-a" in maths ≠ "behaves like" in code.

---
layout: default
---

# Pause — Discuss

> Why is the `instanceof` check evidence that the principle is broken, rather than a solution?

---
layout: default
---

# L — The Fix in Java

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
    public Square(int side) { this.side = side; }
    public void setSide(int side) { this.side = side; }
    public int area() { return side * side; }
}
```

`stretch(new Square(5))` no longer compiles. The compiler now catches the bug.

---
layout: default
---

# L — Not Only About Inheritance

A taxi-booking app sends drivers through each company's **web service** (a program you call by visiting a URL). Every company agreed on one URL format:

`purplecab.com/driver/Bob/pickupAddress/24 Maple St./pickupTime/153/destination/ORD`

Acme's programmers shorten `destination` to `dest`. Now the caller needs:

```java
if (driver.getDispatchUri().startsWith("acme.com")) {
    // build the URL the Acme way
}
```

Same warning sign as `instanceof Square`: Acme **can't be swapped in** for the others.

---
layout: default
---

# Pause — Discuss

> Think of another case where "is-a" in real life breaks "behaves like" in code. For example: a Circle is a Shape — but can a Circle be swapped in for every Shape in every situation?

---
layout: default
---

# I — The Idea in Plain Words

**Don't make a class depend on methods it doesn't use.**

<br>

"Segregation" = separating.  
Split a big interface into small ones, so each user only sees the methods it calls.

---
layout: two-cols
layoutClass: gap-12
---

# I — Fat Interface

<img :src="'/isp-fat-interface.png'" style="height: 220px; max-width: 100%; object-fit: contain;" />

`OPS` has `op1`, `op2`, `op3`.  
Each user uses **only one** of them.  

`User1` imports `OPS` → depends on all three → **rebuilt** when `op2` changes.

::right::

# I — Split

<img :src="'/isp-segregated.png'" style="height: 220px; max-width: 100%; object-fit: contain;" />

One small interface per user.  
`User1` imports only `U1Ops` → rebuilt only when `op1` changes.

> "It is harmful to depend on modules that contain more than you need."

---
layout: default
---

# Pause — Discuss

> Does this problem exist in Python or Ruby? Why or why not? (*Hint: in those languages, is there a compile step that rebuilds a file when something it imports changes?*)

---
layout: default
---

# I — The Fix in Java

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
layout: default
---

# I — The Bigger Picture

<img :src="'/isp-architecture-level.png'" style="max-height: 150px; margin: 0 auto;" />

System **S** uses framework **F**. F is tied to database **D**.

- D has features F never uses, so S doesn't care about them
- A change to those features can still force F, then S, to be rebuilt and released
- A failure in them can break F and S

Same lesson as the fat interface, one level up.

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

## Fix the Square, split the printer

---
layout: default
---

# Exercise — Part A: Fix Square and Rectangle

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

# Exercise — Part B: Split SimplePrinter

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

- **L — Liskov Substitution**: a child type must work anywhere its parent does. Warning sign: an `instanceof` check in the caller.
- "Is-a" in maths ≠ "behaves like" in code. `Square` breaks Rectangle's promise that width and height are set separately.
- **I — Interface Segregation**: don't depend on methods you don't use. Split fat interfaces into one per user.
- At a larger scale: don't pull in software that carries more than you need — same idea, one level up.
