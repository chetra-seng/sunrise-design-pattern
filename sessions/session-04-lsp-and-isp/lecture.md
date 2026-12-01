# Session 4 — LSP & ISP: Liskov Substitution and Interface Segregation

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Complete sessions 1–3. LSP gives substitutability rules for the hierarchies you build; ISP gives rules for the interfaces you depend on.

**By the end you'll be able to:**
- State the LSP in plain language and identify a violation by its tell-tale symptom (type-detection in callers).
- Explain why the Square/Rectangle example violates LSP even though a square *is* a rectangle mathematically.
- State the ISP and identify fat interfaces by their coupling effect.
- Segregate a fat interface into per-client interfaces.

---

## LSP — The Liskov Substitution Principle

### Definition

Barbara Liskov, 1988:

> "What is wanted here is something like the following substitution property: If for each object o1 of type S there is an object o2 of type T such that for all programs P defined in terms of T, the behavior of P is unchanged when o1 is substituted for o2 then S is a subtype of T."

Plain-language version: **if a caller is written to use a type T, it should be able to use any subtype S of T without knowing the difference and without breaking.**

### A conforming example

![License, and its derivatives, conform to LSP](./assets/lsp-license-conforms.png)

`License` has a method `calcFee()`. Two subtypes, `PersonalLicense` and `BusinessLicense`, each compute fees differently. `Billing` calls `calcFee()` on whatever `License` it holds.

This conforms to LSP because:
- `Billing` does not inspect which subtype it holds.
- Substituting `PersonalLicense` for `BusinessLicense` (or vice versa) does not change `Billing`'s logic — only the fee value changes.

The substitutability is real.

### The canonical violation — Square/Rectangle

![The infamous square/rectangle problem](./assets/lsp-square-rectangle.png)

Mathematically, every square is a rectangle. So a developer makes `Square` extend `Rectangle`:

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

Now consider a user written for `Rectangle`:

```java
Rectangle r = getShape(); // might be a Square
r.setWidth(5);
r.setHeight(2);
assert r.area() == 10;   // fails if r is a Square!
```

If `r` is a `Square`, setting height to 2 also sets width to 2, so `area()` returns 4, not 10. The assertion fails. The caller's assumption — *I can set width and height independently* — is an invariant of `Rectangle` that `Square` breaks.

The only "fix" a caller can make is:

```java
if (r instanceof Square) {
    // special case
}
```

But that `instanceof` check **proves that Square is not substitutable for Rectangle**. The types are not in an LSP-conforming relationship. The mathematical "is-a" does not map to a behavioral "is-a."

> **Pause.** Why is the `instanceof` check evidence of an LSP violation rather than a solution to it?

### At the architecture level

LSP extends beyond class hierarchies. Wherever multiple implementations must honor the same interface — REST service endpoints, plugin adapters, data-source swaps — the LSP applies. If one implementation requires special-casing in the caller, the architecture has been violated. The caller should never need to know which concrete implementation it is talking to.

The book's example: you are building an aggregator for many taxi companies. To dispatch a driver, your system calls that company's REST service, and every company agreed to the same URL format:

`purplecab.com/driver/Bob/pickupAddress/24 Maple St./pickupTime/153/destination/ORD`

Then one company, Acme, hires programmers who do not read the spec carefully. They shorten `destination` to `dest`. Acme is the biggest company in town, so you cannot simply drop them. What happens to your code?

```java
// The special case nobody wanted to write
if (driver.getDispatchUri().startsWith("acme.com")) {
    // build the URL with "dest" instead of "destination"
}
```

That `if` is the same smell as `instanceof Square`. Acme's service is **not substitutable** for the others, so the caller now has to know which company it is talking to. The contract — not just the interface name, but the *behavior* callers expect — must be honored by every implementation.

> **Pause.** Name an example from any domain where a "mathematical is-a" breaks a "behavioral is-a": e.g., a Circle is a Shape, but does that mean a Circle is always substitutable for every Shape in every context?

---

## ISP — The Interface Segregation Principle

### The fat-interface problem

![The fat-interface OPS class](./assets/isp-fat-interface.png)

`OPS` has three methods: `op1()`, `op2()`, `op3()`. Three users, each using exactly one operation:
- `User1` calls only `op1()`
- `User2` calls only `op2()`
- `User3` calls only `op3()`

In a statically typed language (Java), `User1` must `import OPS`. That import creates a **source-code dependency** on all of `OPS` — including `op2()` and `op3()` which `User1` never calls. Now:

- A change to `op2()` (for `User2`) forces `User1` to be recompiled and redeployed even though `User1`'s behavior didn't change.
- A bug introduced in `op3()` can cause failures in `User1`'s component.

The principle:

> "In general, it is harmful to depend on modules that contain more than you need."

### The fix — segregate per client

![Segregated per-client interfaces](./assets/isp-segregated.png)

Extract one interface per user: `U1Ops` (declares `op1`), `U2Ops` (declares `op2`), `U3Ops` (declares `op3`). `OPS` implements all three. Each user imports only its interface:

- `User1` imports `U1Ops` — recompiled only when `U1Ops` changes.
- `User2` imports `U2Ops` — recompiled only when `U2Ops` changes.
- No accidental coupling.

> **Pause.** Does the ISP problem exist in Python or Ruby? Why or why not? (*Hint: think about when a source-code dependency actually forces recompilation.*)

### The deeper principle

The ISP is not just about avoiding recompilation. At the architectural level it means: **do not bring in a module that carries more than you need.**

![A problematic architecture: System S depends on Framework F, which depends on Database D](./assets/isp-architecture-level.png)

An architect builds system **S** and wants to use framework **F**. The authors of F tied it to one particular database, **D**. So S depends on F, which depends on D.

Now suppose D has features that F never uses, and that S therefore does not care about. A change to those features can still force F to be redeployed, and then S. Worse, a failure in one of those features can break F and S. You are paying for baggage you never asked for — the same lesson as the fat interface, one level up.

---

## Exercise — Fix an LSP violation; segregate a fat interface

Open the exercise project (this folder) in IntelliJ. The project compiles and runs as it is — and it shows both problems. First, press ▶ next to `main` in `Main.java`.

Output before you change anything:

```
--- Part A: LSP ---
Rectangle area: 10 (expected 10)
Square area: 4 (expected 10)   <-- LSP violation
--- Part B: ISP ---
Printing: Annual Report
SimplePrinter cannot scan   <-- forced to implement a method it cannot honor
```

### Part A — Fix the Square/Rectangle LSP violation (~20 min)

`Square extends Rectangle`, and `Main.stretch(Rectangle r)` sets the width to 5 and the height to 2. With a real `Rectangle` the area is 10. With a `Square` it is 4.

1. Declare `int area();` in `Shape.java`.
2. Make `Rectangle` implement `Shape`.
3. Change `Square` so that it implements `Shape` and **no longer extends** `Rectangle`. Give it one `side` field, a `setSide(int)` method and its own `area()`.
4. Go back to `Main`. The line `stretch(new Square(5));` no longer compiles. Good — the compiler now stops the bug that used to appear only at runtime. Follow the `// TODO (Part A)` comments to print each area through the `Shape` interface instead.

### Part B — Segregate a fat interface (~15 min)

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

- **LSP**: subtypes must be substitutable for their base types. The tell-tale symptom of violation is a type-detection check (`instanceof`) in the caller.
- The Square/Rectangle problem: a mathematical "is-a" does not guarantee a behavioral "is-a." If substituting S for T breaks an invariant the caller relies on, S is not a proper subtype of T.
- **ISP**: don't force clients to depend on methods they don't use. Segregate fat interfaces into per-client ones so a change in one client's operation doesn't force recompilation of unrelated clients.
- At the architecture level, both principles say the same thing: don't couple things that change for different reasons.

## Glossary

| Term | Meaning |
|---|---|
| LSP | A subtype must be substitutable for its supertype without breaking programs written against the supertype |
| Invariant | A condition that a class guarantees will always hold (e.g., Rectangle's width and height are independent) |
| Substitutability | The ability to replace one object with another of a different type without the caller noticing |
| ISP | Clients should not depend on interfaces they do not use |
| Fat interface | An interface with more methods than any single client needs |
| Interface segregation | Splitting a fat interface into smaller, client-specific ones |

## Take it home

Find a Java (or C#, TypeScript) interface in a codebase that has more than five methods. List which client classes use it. Does every client use every method? If not, sketch the segregated interfaces — how many would there be, and what would each be named?
