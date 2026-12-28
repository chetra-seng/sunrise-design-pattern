# 8. Singleton & Command

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Sessions 1–3 are prerequisites for Singleton (static variables, access modifiers).
- Sessions 1, 3, and 6 are prerequisites for Command (OCP, encapsulation, Strategy's influence).
- **Mini-project #1 is due today.**

**By the end you'll be able to:**
- Implement the Singleton Pattern in Java with thread safety.
- Explain *when* Singleton is justified and common alternatives.
- Describe what the Command Pattern encapsulates and why.
- Build a working Command hierarchy (invoker / command / receiver).
- Explain how Command enables undo, queuing, and macro-commands.

---

## Part 1 — The Singleton Pattern

### One and only one

Some objects should only exist once: a thread pool, a configuration registry, a logging service, a device driver. Creating two instances of these would cause incorrect behavior — two thread pools doubling your load, two configs out of sync, two boiler controllers both filling the vat.

Java lets you write:

```java
public class ChocolateBoiler {
    private boolean empty;
    private boolean boiled;

    private ChocolateBoiler() {
        empty = true;
        boiled = false;
    }
    // ...
}
```

The `private` constructor means *nothing outside this class* can call `new ChocolateBoiler()`. But then how do you get an instance?

> **Pause.** If no external code can call `new ChocolateBoiler()`, what kind of method *could* still create one from inside the class? (Hint: it must be callable without an instance.)

---

### The classic implementation

```java
public class Singleton {
    private static Singleton uniqueInstance;

    private Singleton() {}

    public static Singleton getInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new Singleton();
        }
        return uniqueInstance;
    }
}
```

Key points:
- `private` constructor → no one can call `new Singleton()`
- `static` field holds the single instance
- `static getInstance()` creates it lazily on first call, then returns the same instance every time

---

### The Singleton Pattern defined

> **The Singleton Pattern** ensures a class has only one instance, and provides a global point of access to it.

![Singleton class diagram](./assets/singleton-class-diagram.png)

---

### Threading problems

The classic implementation is **not thread-safe**. Two threads can both check `uniqueInstance == null` simultaneously, both find it null, and each create an instance.

Three fixes:

**1. Synchronize `getInstance()`** — simplest, but synchronization is expensive and only needed on the first call:
```java
public static synchronized Singleton getInstance() { ... }
```

**2. Eager initialization** — create the instance when the class loads, before any thread calls `getInstance()`:
```java
private static Singleton uniqueInstance = new Singleton();
```

**3. Double-checked locking** — check first without locking, then lock only if needed:
```java
private volatile static Singleton uniqueInstance;

public static Singleton getInstance() {
    if (uniqueInstance == null) {
        synchronized (Singleton.class) {
            if (uniqueInstance == null) {
                uniqueInstance = new Singleton();
            }
        }
    }
    return uniqueInstance;
}
```

> **Pause.** In eager initialization, when is the object created — on the first call to `getInstance()`, or earlier? What's the downside if the object is expensive to create but rarely used?

**4. Use an `enum`** — the simplest of all, and the one *Head First Design Patterns* recommends in modern Java:

```java
public enum Singleton {
    UNIQUE_INSTANCE;

    // fields and methods go here, like in any class
    public void doSomething() { /* ... */ }
}

// usage
Singleton.UNIQUE_INSTANCE.doSomething();
```

The JVM guarantees an enum constant is created exactly once, safely, even with many threads. It also closes two doors the other versions leave open: creating a second instance through reflection, and through serialization. If you need a Singleton in Java, start here. The first three versions are still worth knowing because you will meet them in older code — and in interviews.

---

### When not to use Singleton

Singleton has a bad reputation because it creates global mutable state — the same problems as global variables, just packaged more politely. Modern Java prefers **dependency injection (DI) containers** (Spring, Guice) to manage single instances without hardcoding the `getInstance()` call everywhere. If you find yourself reaching for Singleton, first ask: could I inject this instead?

Use Singleton when: the object truly must be unique *by nature* (hardware driver, OS-level resource), not just by programmer preference.

---

## Part 2 — The Command Pattern

### The remote control problem

A home automation company gives you a remote control with 7 programmable button pairs (on/off). Vendor classes you must control are wildly inconsistent:

```java
light.on();         light.off();
fan.startHigh();    fan.stopFan();
stereo.on();        stereo.off();   stereo.setCD(); stereo.setVolume(11);
garageDoor.up();    garageDoor.down();
```

You cannot modify the remote's firmware and cannot modify the vendor classes. The remote must stay general-purpose — it can't hardcode `if (slot1 == Light) light.on()`.

> **Pause.** Suppose the remote had `if/else` statements for every device. What happens when a new vendor class arrives with a `hottub.jetsOn()` method? Which file do you reopen and modify?

---

### The diner analogy

Before we write code, consider how a diner works:

1. **Customer** places an order with the **Waitress**.
2. **Waitress** writes the **Order Slip** (the request).
3. **Waitress** passes the slip to the **Short-Order Cook** (the receiver).
4. **Cook** reads the slip and prepares the meal.

The Waitress is completely decoupled from the Cook. She doesn't know how to cook — she just passes slips. The slip is an object that encapsulates the request.

![Diner → Command mapping](./assets/command-diner-mapping.png)

Map the diner to the Command Pattern:

| Diner | Command Pattern |
|---|---|
| Customer | Client |
| Waitress | Invoker |
| Order Slip | Command object |
| `orderUp()` | `execute()` |
| Short-Order Cook | Receiver |

---

### Building the Command Pattern

**The Command interface:**
```java
public interface Command {
    void execute();
}
```

**A concrete command** bundles a receiver + the action:
```java
public class LightOnCommand implements Command {
    Light light;

    public LightOnCommand(Light light) {
        this.light = light;
    }

    public void execute() {
        light.on();
    }
}
```

**The invoker** (remote control) holds slots:
```java
public class RemoteControl {
    Command[] onCommands  = new Command[7];
    Command[] offCommands = new Command[7];

    public void setCommand(int slot, Command on, Command off) {
        onCommands[slot]  = on;
        offCommands[slot] = off;
    }

    public void onButtonWasPushed(int slot)  { onCommands[slot].execute(); }
    public void offButtonWasPushed(int slot) { offCommands[slot].execute(); }
}
```

The remote never imports `Light`, `Stereo`, or any vendor class. It knows only the `Command` interface.

---

### The Command Pattern defined

> **The Command Pattern** encapsulates a request as an object, thereby letting you parameterize other objects with different requests, queue or log requests, and support undoable operations.

![Command Pattern class diagram](./assets/command-class-diagram.png)

Five roles:

| Role | Remote control example |
|---|---|
| **Client** | `RemoteLoader` — creates commands and binds receivers to them |
| **Invoker** | `RemoteControl` — calls `execute()` |
| **Command** (interface) | `Command` — `execute()` |
| **ConcreteCommand** | `LightOnCommand`, `StereoOnWithCDCommand`, etc. |
| **Receiver** | `Light`, `Stereo`, `GarageDoor`, etc. |

---

### Undo support

Adding undo is straightforward: add `undo()` to the `Command` interface and store the last executed command:

```java
public interface Command {
    void execute();
    void undo();
}

public class LightOnCommand implements Command {
    Light light;
    public void execute() { light.on(); }
    public void undo()    { light.off(); }
}
```

The remote holds `lastCommand` and calls `undo()` when the undo button is pressed.

---

### The Null Object (NoCommand)

What should happen when a remote slot is empty and the user presses the button? Rather than checking `if (command != null)` in every button handler, initialize every slot with a `NoCommand` object:

```java
public class NoCommand implements Command {
    public void execute() {}
    public void undo()    {}
}
```

This is the **Null Object** pattern — a do-nothing stand-in that eliminates null checks.

---

## Exercise — Refactor the remote control

Unzip `session-08-singleton-and-command.zip`. In IntelliJ, choose **File → Open…** and open the **`command`** folder. Follow the `README.md` inside it; this is a summary.

The program starts with a remote that knows every device: slot 0 is the light, slot 1 is the stereo, and each button is an `if`/`else`. It works. Your job is to refactor it to the Command Pattern **without changing what it prints**. A test, `OutputTest`, checks that for you.

### Step 1 — see the problem (~3 min)

Press ▶ next to `main` in `RemoteLoader.java`:

```
--- Slot 0: on, off ---
Living Room light is on
Living Room light is off
--- Slot 1: on, off, undo ---
Living Room stereo is on
Living Room stereo is set for CD input
Living Room stereo volume set to 11
Living Room stereo is off
Living Room stereo is on
--- Slot 0: on, undo ---
Living Room light is on
Living Room light is off
--- Slot 5 is empty: on, undo ---
Nothing happened.
```

Then swap the light and the stereo in `onButtonWasPushed` only, and run it again. Slot 0 turns the stereo on and the light off. Change it back.

### Step 2 — refactor (~20 min)

README Steps 1 to 4. Create `Command`, then the four commands for the light and the stereo. Give the remote seven slots, filled with `NoCommand`. Then delete the `if`/`else` from the buttons. Run the test after every step. The output must stay the same.

### Step 3 — prove it was worth it (homework, ~10 min)

README Step 5. Put a garage door on slot 2, with one rule: **you may not open `RemoteControl.java`**.

Count the lines you changed in `RemoteControl` to add the garage door. It should be **zero**.

### Step 4 — challenge: party mode (homework, ~15 min)

README part 6. Write `MacroCommand`, a `Command` that holds an array of other commands. `execute()` runs them all in order; `undo()` undoes them in the **opposite** order. To the remote, a macro is just another `Command`.

---

## Exercise — Refactor the chocolate boiler (homework)

In IntelliJ, open the **`singleton`** folder and follow its `README.md`. This is a summary.

A chocolate factory has one boiler, and two shifts share it. It works, but only a comment says *"please never create another one"*. Refactor it to the Singleton Pattern without changing what it prints.

1. **See the problem (~5 min).** Write `new ChocolateBoiler()` in the evening shift. The boiler is filled twice, and Java doesn't complain.
2. **Refactor (~10 min).** README Steps 1 to 3: add `getInstance()`, use it in both shifts, and make the constructor `private`. Now Java refuses the second boiler.
3. **Two shifts at the same moment (~5 min).** README Step 4: twenty threads ask for the boiler together. This test is red with the lazy `getInstance()`. One word fixes it.
4. **Challenge (~5 min).** README part 6: turn the boiler into an `enum`. Which lines disappear?

The solutions for both projects will be handed out after class.

---

## Recap

- **Singleton** ensures a class has only one instance and provides a global access point.
- Double-checked locking / `volatile` ensures thread safety in Java 5+.
- Singletons are controversial: they introduce global state, make testing harder, and can hide dependencies. Prefer dependency injection where possible; use Singleton only when a single shared resource is genuinely needed.
- **Command** encapsulates a request as an object, separating the invoker (who triggers the command) from the receiver (who carries it out).
- Commands can be stored, queued, logged, and undone — that's the payoff of treating requests as objects.
- The **Null Object pattern** (a no-op `NoCommand`) eliminates null checks at the invoker side.
- A **MacroCommand** composes multiple Commands — Command + Composite.

---

## Glossary

| Term | Meaning |
|---|---|
| Singleton Pattern | Ensures a class has one instance and provides a global access point to it. |
| Double-checked locking | Synchronize only the first-time construction path; skip the lock after initialization. |
| Command Pattern | Encapsulates a request as an object, decoupling invoker from receiver. |
| Invoker | Holds the Command and triggers execute() (e.g., the remote control). |
| Receiver | The object that knows how to carry out the work (e.g., the Light). |
| Command | The interface with execute() and undo(). |
| Null Object | A do-nothing implementation that eliminates null checks. |
| MacroCommand | A Command that contains and executes a list of other Commands. |
| Undo | Reverting a command by recording enough state to reverse the action. |

---

## Take it home

> Singletons are the most overused pattern in Java. Find a class in code you've worked with that uses Singleton but doesn't truly need the guarantee of one instance. Write two sentences: what would change if you removed the Singleton constraint and just passed the object around as a constructor argument instead?
