---
layout: section
---

# Session 10 — Singleton & Command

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
layout: image
image: ./sessions/session-08-singleton-and-command/assets/singleton-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Singleton — Thread Safety

Classic lazy init is **not thread-safe**. Two threads can both see `null` and both create an instance.

**Three fixes:**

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
<v-click>

**3. Double-checked locking** (fast after first init):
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

</v-click>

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

# The Diner Analogy

<v-click>

**Waitress** takes an **Order Slip** from the **Customer**

→ passes it to the **Short-Order Cook**

→ Cook reads the slip and prepares the meal

</v-click>

<img src="./sessions/session-08-singleton-and-command/assets/command-diner-mapping.png" style="height: 240px; object-fit: contain; margin-top: 1rem;" />

<v-click>

| Diner | Command Pattern |
|---|---|
| Order Slip | Command object |
| `orderUp()` | `execute()` |
| Waitress | Invoker |
| Cook | Receiver |

</v-click>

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
image: ./sessions/session-08-singleton-and-command/assets/command-class-diagram.png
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

# Exercise

Open `session-08-singleton-and-command/src/`.

**Command TODO:**
1. Implement `LightOnCommand`, `LightOffCommand`, `StereoOnWithCDCommand`, `StereoOffCommand`
2. Fill in `RemoteLoader.main()` — assign commands to slots and press all buttons
3. Test undo: press slot 0 on → call `undoButtonWasPushed()` → light turns off

**Singleton (reference):** `ChocolateBoiler.java` is already a working Singleton — read it and understand why the constructor is private.
