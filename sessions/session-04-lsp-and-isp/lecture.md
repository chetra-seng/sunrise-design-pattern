# 4. The Liskov Substitution Principle and the Interface Segregation Principle

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Complete sessions 1–3. Today's first principle is about the parent/child class families you build. The second is about the interfaces your classes use.

**By the end you'll be able to:**
- Say what the **L** and the **I** in SOLID stand for.
- State the Liskov Substitution Principle in plain words, and spot a break by its warning sign: the caller checks which class it really has (`instanceof`).
- Explain why `Square extends Rectangle` breaks the Liskov Substitution Principle, even though in maths a square *is* a rectangle.
- State the Interface Segregation Principle and spot a "fat interface" — one with more methods than its users need.
- Split a fat interface into small interfaces, one per user.

---

## The five SOLID principles

| Letter | Full name | Plain words |
|---|---|---|
| S | Single Responsibility Principle | A class serves one group of people. |
| O | Open-Closed Principle | Add behavior by adding code, not editing it. |
| **L** | **Liskov Substitution Principle** | A child class must work anywhere its parent is expected. |
| **I** | **Interface Segregation Principle** | Don't make a class depend on methods it doesn't use. |
| D | Dependency Inversion Principle | Important business code should not depend on details like the database. |

This lesson is about the two in bold. Books shorten them to **LSP** and **ISP** — you will see those in the *Clean Architecture* chapter titles and in the exercise output. Here we mostly write them out.

### Words we need first

- **Parent type / child type.** If `Square extends Rectangle`, `Rectangle` is the parent and `Square` is the child. If `PersonalLicense implements License`, `License` is the parent type and `PersonalLicense` is the child type. The book calls a child type a **subtype**.
- **Caller** (or **client** / **user**). Any code that uses a class or interface. If `Billing` calls `license.calcFee()`, `Billing` is the caller.
- **Interface.** A Java `interface`: a list of method names a class promises to provide.

---

## L — The Liskov Substitution Principle

### The idea in plain words

**If your code works with a parent type, it must keep working when you hand it *any* child of that type, without checking which child it got.**

"Substitution" means swapping one thing in for another. A child class must be safe to swap in for its parent.

The principle is named after Barbara Liskov, who described it in 1988. Her original wording is very formal; you do **not** need to memorize it:

> "What is wanted here is something like the following substitution property: If for each object o1 of type S there is an object o2 of type T such that for all programs P defined in terms of T, the behavior of P is unchanged when o1 is substituted for o2 then S is a subtype of T."

It says the same thing as the plain version: if swapping a child (S) in for the parent (T) never changes how the program behaves, then S is a proper child of T.

### An example that follows the rule

![License, and its derivatives, conform to LSP](./assets/lsp-license-conforms.png)

`License` has a method `calcFee()`. Two child types, `PersonalLicense` and `BusinessLicense`, each work out the fee in their own way. `Billing` calls `calcFee()` on whatever `License` it is given.

This follows the Liskov Substitution Principle because:
- `Billing` never checks which kind of license it has.
- Swapping `PersonalLicense` for `BusinessLicense` (or the other way round) does not change `Billing`'s code — only the fee amount changes.

### The classic break — Square and Rectangle

![The infamous square/rectangle problem](./assets/lsp-square-rectangle.png)

In maths, every square is a rectangle. So a developer makes `Square` extend `Rectangle`:

```java
public class Rectangle {
    protected int width;
    protected int height;

    public void setWidth(int w)  { this.width = w; }
    public void setHeight(int h) { this.height = h; }
    public int area()            { return width * height; }
}

public class Square extends Rectangle {
    @Override
    public void setWidth(int w)  { this.width = w;  this.height = w; }
    @Override
    public void setHeight(int h) { this.width = h;  this.height = h; }
}
```

Now look at a caller written for `Rectangle`:

```java
Rectangle r = getShape(); // might be a Square
r.setWidth(5);
r.setHeight(2);
assert r.area() == 10;   // fails if r is a Square!
```

If `r` is really a `Square`, setting the height to 2 also sets the width to 2, so `area()` returns 4, not 10. The check fails.

The caller relied on a promise: *I can set width and height separately.* That kind of always-true promise is called an **invariant**. `Rectangle` keeps it. `Square` breaks it.

The only "fix" a caller can make is:

```java
if (r instanceof Square) {
    // special case
}
```

But that `instanceof` check **proves** that `Square` cannot be safely swapped in for `Rectangle`. The caller now has to know which child it has — exactly what the principle forbids. The lesson: "is-a" in maths does not mean "behaves like" in code.

> **Pause.** Why is the `instanceof` check evidence that the principle is broken, rather than a solution?

### The fix in Java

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

A method that needs separate width and height, such as `stretch(Rectangle r)`, can no longer be handed a `Square`: `stretch(new Square(5))` does not compile. The compiler now catches the bug for you, before the program runs.

### Not only about inheritance

The same rule applies whenever several pieces of code promise to behave the same way — not just parent and child classes.

The book's example: you are building an app that books taxis from many taxi companies. To send a driver, your app calls each company's **web service** — a program on the company's server that you call by visiting a URL. Every company agreed to the same URL format:

`purplecab.com/driver/Bob/pickupAddress/24 Maple St./pickupTime/153/destination/ORD`

Then one company, Acme, hires programmers who don't read the agreement carefully. They shorten `destination` to `dest`. Acme is the biggest taxi company in town, so you can't just drop them. What happens to your code?

```java
// The special case nobody wanted to write
if (driver.getDispatchUri().startsWith("acme.com")) {
    // build the URL with "dest" instead of "destination"
}
```

That `if` is the same warning sign as `instanceof Square`. Acme cannot be safely swapped in for the other companies, so your code now has to know which company it is talking to. Every version must keep the agreement — not just the method names, but the *behavior* callers rely on.

> **Pause.** Think of another case where "is-a" in real life breaks "behaves like" in code. For example: a Circle is a Shape — but can a Circle be swapped in for every Shape in every situation?

---

## I — The Interface Segregation Principle

### The idea in plain words

**Don't make a class depend on methods it doesn't use.** "Segregation" means separating. Split a big interface into small ones, so each user only sees the methods it actually calls.

### The problem — a "fat" interface

![The fat-interface OPS class](./assets/isp-fat-interface.png)

`OPS` has three methods: `op1()`, `op2()`, `op3()`. There are three users, and each uses exactly one method:
- `User1` calls only `op1()`
- `User2` calls only `op2()`
- `User3` calls only `op3()`

In Java, `User1` must `import OPS`. That import makes `User1` depend on the whole of `OPS` — including `op2()` and `op3()`, which `User1` never calls. Now:

- A change to `op2()` (made for `User2`) forces `User1` to be **recompiled** (rebuilt) and released again, even though nothing about `User1` changed.
- A bug added to `op3()` can still cause failures in the part of the program that contains `User1`.

The book's rule:

> "In general, it is harmful to depend on modules that contain more than you need."

### The fix — one small interface per user

![Segregated per-client interfaces](./assets/isp-segregated.png)

Make one interface for each user: `U1Ops` (has `op1`), `U2Ops` (has `op2`), `U3Ops` (has `op3`). The `OPS` class implements all three. Each user imports only its own interface:

- `User1` imports `U1Ops` — rebuilt only when `U1Ops` changes.
- `User2` imports `U2Ops` — rebuilt only when `U2Ops` changes.
- No user is tied to methods it doesn't use.

> **Pause.** Does this problem exist in Python or Ruby? Why or why not? (*Hint: in those languages, is there a compile step that rebuilds a file when something it imports changes?*)

### The fix in Java

Today's exercise has a printer that is forced to promise scanning and faxing. Split the fat interface:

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

Before, `SimplePrinter` had to throw `UnsupportedOperationException` from `scan()` and `fax()`. Now a caller holding a `Printer` *cannot* ask it to scan.

### The bigger picture — don't carry baggage

The principle is not only about recompiling. At a larger scale it means: **don't pull in a piece of software that carries more than you need.**

![A problematic architecture: System S depends on Framework F, which depends on Database D](./assets/isp-architecture-level.png)

A team builds system **S** and wants to use framework **F**. The authors of F tied it to one particular database, **D**. So S depends on F, and F depends on D.

Now suppose D has features that F never uses, so S doesn't care about them either. A change to those features can still force F to be rebuilt and released, and then S too. Worse, a failure in one of those features can break F and S. It's the same lesson as the fat interface, one level up.

> "The lesson here is that depending on something that carries **baggage that you don't need** can cause you troubles that you didn't expect."
>
> — Robert C. Martin, *Clean Architecture*

---

## Exercise — Fix the Square, split the printer

Open the exercise project (this folder) in IntelliJ. The project compiles and runs as it is — and it shows both problems. First, press ▶ next to `main` in `Main.java`.

Output before you change anything (the program uses the short names LSP and ISP):

```
--- Part A: LSP ---
Rectangle area: 10 (expected 10)
Square area: 4 (expected 10)   <-- LSP violation
--- Part B: ISP ---
Printing: Annual Report
SimplePrinter cannot scan   <-- forced to implement a method it cannot honor
```

### Part A — Fix Square and Rectangle (Liskov Substitution, ~20 min)

`Square extends Rectangle`, and `Main.stretch(Rectangle r)` sets the width to 5 and the height to 2. With a real `Rectangle` the area is 10. With a `Square` it is 4.

1. Declare `int area();` in `Shape.java`.
2. Make `Rectangle` implement `Shape`.
3. Change `Square` so that it implements `Shape` and **no longer extends** `Rectangle`. Give it one `side` field, a `setSide(int)` method and its own `area()`.
4. Go back to `Main`. The line `stretch(new Square(5));` no longer compiles. Good — the compiler now stops the bug that used to appear only when the program ran. Follow the `// TODO (Part A)` comments to print each area through the `Shape` interface instead.

### Part B — Split the fat interface (Interface Segregation, ~15 min)

`MultiFunctionDevice` has three methods: `print`, `scan` and `fax`. `SimplePrinter` can only print, so it throws `UnsupportedOperationException` for the other two.

1. Declare one method in each of `Printer.java`, `DocumentScanner.java` and `Fax.java`.
2. Change `SimplePrinter` so it implements only `Printer`, and delete its `scan()` and `fax()` stubs.
3. In `Main`, follow the `// TODO (Part B)` comments: hold the printer as a `Printer` and delete the `try` block. It no longer compiles, because a `Printer` has no `scan()` to call.

### Expected output when both parts are done

```
--- Part A: LSP ---
Rectangle area: 10
Square area: 25
--- Part B: ISP ---
Printing: Annual Report
```

The solution will be handed out after class — look only after you have tried.

---

## Recap

- **L — Liskov Substitution:** a child type must work anywhere its parent type is expected. The warning sign of a break is the caller checking which class it really has (`instanceof`).
- Square and Rectangle: "is-a" in maths is not "behaves like" in code. `Square` breaks Rectangle's promise that width and height can be set separately.
- **I — Interface Segregation:** don't make a class depend on methods it doesn't use. Split fat interfaces into small ones, one per user, so a change for one user doesn't force others to be rebuilt.
- At a larger scale, both say the same thing: don't tie together things that change for different reasons.

## Glossary

| Term | Meaning |
|---|---|
| Subtype (child type) | A class that extends another class or implements an interface |
| Caller / client | Code that uses a class or interface |
| Liskov Substitution Principle (LSP) | A child type must be usable anywhere its parent type is expected, without breaking the caller |
| Invariant | A promise a class keeps at all times (e.g. Rectangle's width and height can be set separately) |
| Substitutability | Being able to swap one object for another of a different type without the caller noticing |
| Interface Segregation Principle (ISP) | Don't make a class depend on methods it doesn't use |
| Fat interface | An interface with more methods than any single user needs |
| Recompile | Rebuild a file from source because something it depends on changed |

## Take it home

Find a Java (or C#, TypeScript) interface in a codebase that has more than five methods. List which classes use it. Does every class use every method? If not, sketch the smaller interfaces you would split it into — how many would there be, and what would you name each one?
