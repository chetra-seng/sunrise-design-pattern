---
layout: section
---

# 8. Singleton & Command

---
layout: default
---

# Learning Objectives

After this session you should be able to:

<v-click>

- Implement the **Singleton Pattern** with thread safety

</v-click>
<v-click>

- Explain when Singleton is justified — and its trade-offs

</v-click>
<v-click>

- Describe what the **Command Pattern** encapsulates

</v-click>
<v-click>

- Build a Command hierarchy: Invoker → Command → Receiver

</v-click>
<v-click>

- Use Command to enable **undo**, queuing, and macro-commands

</v-click>

---
layout: default
---

# Singleton — The Problem

Some objects should only ever exist once:

- Thread pool
- Configuration registry
- Hardware device driver
- Chocolate boiler (fill it twice → disaster)

**How do you enforce "only one"?**

<v-click>

```java
public class ChocolateBoiler {
    private static ChocolateBoiler uniqueInstance;

    private ChocolateBoiler() {}        // private constructor!

    public static ChocolateBoiler getInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new ChocolateBoiler();
        }
        return uniqueInstance;
    }
}
```

</v-click>

---
layout: default
---

# Pause — Discuss

> If no external code can call `new ChocolateBoiler()`, what kind of method *could* still create one from inside the class? (Hint: it must be callable without an instance.)

---
layout: image
image: /singleton-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Singleton — Definition

> **The Singleton Pattern** ensures a class has only one instance, and provides a global point of access to it.

Three parts make it work:

- a **private constructor** — nobody outside can say `new`
- a **static field** holding the one instance
- a **static method** that hands it out

---
layout: default
---

# Singleton — Thread Safety

Classic lazy init is **not thread-safe**. Two threads can both see `null` and both create an instance.

**Fixes** (two here, a third on the next slide):

<v-click>

**1. Synchronize** (simple but slow):
```java
public static synchronized Singleton getInstance() { ... }
```

</v-click>
<v-click>

**2. Eager init** (JVM guarantees one instance at class-load time):
```java
private static Singleton uniqueInstance = new Singleton();
```

</v-click>
---
layout: default
---

# Singleton — Double-Checked Locking

Fast after the first call: the lock is taken only while the instance does not exist yet.

```java
private volatile static Singleton uniqueInstance;
public static Singleton getInstance() {
    if (uniqueInstance == null) {
        synchronized (Singleton.class) {
            if (uniqueInstance == null) { uniqueInstance = new Singleton(); }
        }
    }
    return uniqueInstance;
}
```

`volatile` is required: without it another thread can see a half-built object.


---
layout: default
---

# Pause — Discuss

> In eager initialization, when is the object created — on the first call to `getInstance()`, or earlier? What's the downside if the object is expensive to create but rarely used?

---
layout: default
---

# Singleton — The `enum` Way

The simplest fix, and the one *Head First Design Patterns* recommends:

```java
public enum Singleton {
    UNIQUE_INSTANCE;

    // fields and methods, like any class
    public void doSomething() { /* ... */ }
}

// usage
Singleton.UNIQUE_INSTANCE.doSomething();
```

- The JVM creates the constant **exactly once**, thread-safely
- Also safe against a second instance via **reflection** or **serialization**
- No private constructor trick, no static field, no `getInstance()`

The other three versions still matter: you will meet them in older code.

---
layout: default
---

# Singleton — When NOT to use it

Singleton creates **global mutable state** — same problems as global variables.

Modern preference: **Dependency Injection** containers (Spring, Guice) manage single instances without every class calling `getInstance()`.

> Use Singleton when the object is unique **by nature** (hardware resource), not by programmer preference.

---
layout: default
---

# Command — The Problem

Remote control, 7 slots, each controlling a different device:

```java
light.on();  light.off();
fan.startHigh();  fan.stopFan();
stereo.on(); stereo.setCD(); stereo.setVolume(11);
```

Remote must stay **general-purpose** — no `if (slot == Light) light.on()` hardcoding.

> New device arrives → remote code must NOT change.

---
layout: default
---

# Pause — Discuss

> Suppose the remote had `if/else` statements for every device. What happens when a new vendor class arrives with a `hottub.jetsOn()` method? Which file do you reopen and modify?

---
layout: two-cols
layoutClass: gap-12
---

# The Diner Analogy

**Waitress** takes an **Order Slip** from the **Customer**, passes it to the **Short-Order Cook**, who reads it and prepares the meal.

<img :src="'/command-diner-mapping.png'" style="max-height: 300px; object-fit: contain;" />

::right::

<br/><br/>

| Diner | Command Pattern |
|---|---|
| Order Slip | Command object |
| `orderUp()` | `execute()` |
| Waitress | Invoker |
| Cook | Receiver |
| Customer | Client |

The waitress does not know what is on the slip or who cooks it. She only knows it has an `orderUp()`.

---
layout: default
---

# Building the Pattern

```java
public interface Command { void execute(); void undo(); }
```

<v-click>

```java
public class LightOnCommand implements Command {
    Light light;
    public LightOnCommand(Light light) { this.light = light; }
    public void execute() { light.on(); }
    public void undo()    { light.off(); }
}
```

</v-click>

<v-click>

```java
public class RemoteControl {            // Invoker
    Command[] onCommands = new Command[7];
    // ...
    public void onButtonWasPushed(int slot) { onCommands[slot].execute(); }
    public void undoButtonWasPushed()       { lastCommand.undo(); }
}
```

</v-click>

---
layout: image
image: /command-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Command Pattern — Definition

> **The Command Pattern** encapsulates a request as an object, letting you parameterize other objects with different requests, queue or log requests, and support undoable operations.

| Role | Remote control example |
|---|---|
| Client | `RemoteLoader` |
| Invoker | `RemoteControl` |
| Command | `Command` interface |
| ConcreteCommand | `LightOnCommand`, `StereoOnWithCDCommand` |
| Receiver | `Light`, `Stereo` |

---
layout: default
---

# The Null Object

What should an empty slot do? Not crash, and not force `if (command != null)` everywhere.

```java
public class NoCommand implements Command {
    public void execute() { }
    public void undo()    { }
}
```

```java
// in RemoteControl's constructor
Command noCommand = new NoCommand();
for (int i = 0; i < 7; i++) {
    onCommands[i]  = noCommand;
    offCommands[i] = noCommand;
}
undoCommand = noCommand;
```

A do-nothing object that removes every null check.

---
layout: default
---

# Macro Commands

A command made of other commands. To the remote it is just another `Command`.

```java
public class MacroCommand implements Command {
    Command[] commands;

    public MacroCommand(Command[] commands) { this.commands = commands; }

    public void execute() {
        for (Command command : commands) {
            command.execute();
        }
    }

    public void undo() {                                   // reverse order
        for (int i = commands.length - 1; i >= 0; i--) {
            commands[i].undo();
        }
    }
}
```

Because requests are objects, they can also be **queued** and **logged**.

---
layout: default
class: text-sm
---

# Exercise — The Remote Control

Open the **`command`** folder in IntelliJ and follow its `README.md`. The remote already works. **Change the design, not the output.**

**Step 1 (~3 min)** — press ▶ next to `main` in `RemoteLoader.java`. Then swap the light and the stereo in `onButtonWasPushed` only. What does slot 0 do now? Change it back.

**Step 2 (~20 min)** — README Steps 1 to 4: refactor to Command. The test stays green.

**Homework** — README Step 5: put a garage door on slot 2. **You may not open `RemoteControl.java`.**

How many lines of `RemoteControl` did you change for the garage door? It should be **zero**.

**Challenge:** `MacroCommand`, a "party mode" that is undone in the opposite order.

---
layout: default
---

# Homework — The Chocolate Boiler

Open the **`singleton`** folder and follow its `README.md`. One boiler, two shifts, and only a comment says *"please never create another one"*.

1. Write `new ChocolateBoiler()` in the evening shift. What happens to the chocolate?
2. README Steps 1 to 3: refactor to Singleton. Now Java refuses the second boiler.
3. README Step 4: twenty threads ask for the boiler at the same moment. The test is **red**. One word fixes it.
4. **Challenge:** turn the boiler into an `enum`. Which lines disappear?

**Mini-project #1 is due today.**

---
layout: default
class: text-sm
---

# Recap

- **Singleton** ensures a class has only one instance and provides a global access point.
- Double-checked locking / `volatile` ensures thread safety in Java 5+.
- Singletons are controversial: they introduce global state, make testing harder, and can hide dependencies. Prefer dependency injection where possible; use Singleton only when a single shared resource is genuinely needed.
- **Command** encapsulates a request as an object, separating the invoker (who triggers the command) from the receiver (who carries it out).
- Commands can be stored, queued, logged, and undone — that's the payoff of treating requests as objects.
- The **Null Object pattern** (a no-op `NoCommand`) eliminates null checks at the invoker side.
- A **MacroCommand** composes multiple Commands — Command + Composite.

