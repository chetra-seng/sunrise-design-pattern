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

- Explain the **Singleton Pattern** with a chocolate boiler

</v-click>
<v-click>

- Make a Singleton safe when **two threads** ask at the same moment

</v-click>
<v-click>

- Say when Singleton is **not** a good idea

</v-click>
<v-click>

- Explain the **Command Pattern** with an order slip in a diner

</v-click>
<v-click>

- Turn a request into an object, so you can store it and **undo** it

</v-click>

---
layout: section
---

# Part 1 — The Singleton Pattern

---
layout: two-cols
layoutClass: gap-6
---

# The Story — A Chocolate Factory

**Choc-O-Holic** makes chocolate bars. They have **one** big boiler.

A computer controls it, and the class is careful:

- `fill()` never fills a full boiler
- `boil()` never boils an empty one
- `drain()` never drains a mixture that isn't boiled

**A good class.** Nothing is wrong yet.

::right::

<img :src="'/chocolate-boiler.png'" style="max-height: 420px; margin: 0 auto; display: block;" />

---
layout: default
---

# Two Shifts, One Boiler

| Shift | It calls | What the boiler does |
|---|---|---|
| Morning | `fill()` | Fills up with milk and chocolate |
| Evening | `fill()` | **Nothing.** It's already full. |
| Evening | `boil()`, then `drain()` | Boils the mixture and sends it on |

<v-click>

The boiler **remembers** that it's full.

That only works if both shifts talk to **the same object**.

</v-click>

---
layout: default
---

# First Attempt — One Boiler, and a Rule

```java
public class ChocolateFactory {

    // THE RULE: we have one boiler, and this is it.
    // Everybody uses this one. Please never create another one!
    public static ChocolateBoiler boiler = new ChocolateBoiler();
}
```

```java
// in the morning shift, and in the evening shift
ChocolateBoiler boiler = ChocolateFactory.boiler;
boiler.fill();
```

<v-click>

**It works!** Both shifts use the same boiler. The customer is happy. We go home.

</v-click>

---
layout: default
---

# Monday — "There's Chocolate All Over the Floor!"

A new colleague wrote the night shift, and never read the comment:

```java
ChocolateBoiler boiler = new ChocolateBoiler();   // a second object!
boiler.fill();                                    // "I'm empty", it says. So it fills.
```

<v-click>

- The new **object** thinks it's empty. The real **boiler** was already full.
- Java didn't complain.

</v-click>

---
layout: default
---

# Then the Phone Rings Again

**Wednesday:** "It happened again!" Somebody wanted to *reset* the boiler:

```java
ChocolateFactory.boiler = new ChocolateBoiler();  // the field is public
```

<v-click>

| Day | What happened | What stopped the mistake? |
|---|---|---|
| Monday | Somebody created a second boiler | Nothing. Only a comment said no. |
| Wednesday | Somebody replaced the boiler | Nothing. The field is `public`. |

</v-click>

---
layout: default
---

# What Went Wrong?

The rule "there is only one boiler" is **in our heads**, and not in the code.

A comment can't stop anybody.

<v-click>

In the last sessions we asked *"what varies?"*

Here the question is the opposite: **what must never vary?**

</v-click>
<v-click>

The number of boilers. It's always **one**.

</v-click>

---
layout: statement
---

# How can we write a class that nobody can create a second object of?

---
layout: default
---

# You Already Know the Answer — The Principal

1. A school has **one** principal.
2. You can't choose your own principal because you have a question.
3. You go to the **office** and ask: "Who is the principal?"
4. Everybody who asks gets **the same person**.

<v-click>

The very first day? There's no principal yet. The office chooses one, **once**, and writes the name down.

</v-click>
<v-click>

Who protects the rule? **The office.** Not a comment, and not the visitors.

</v-click>

---
layout: default
---

# Same Story, Different Names

| The school | The pattern | Chocolate factory |
|---|---|---|
| The principal | the only object | the boiler |
| "You can't choose your own principal" | a `private` constructor | `private ChocolateBoiler()` |
| The name that the office wrote down | a `static` field | `uniqueInstance` |
| "Ask the office" | a `static` method | `ChocolateBoiler.getInstance()` |

---
layout: default
---

# Pause — Discuss

> If the constructor is `private`, nobody outside the class can write `new ChocolateBoiler()`. So who can? And what kind of method can you call when you don't have an object yet?

---
layout: default
---

# The Class Looks After Its Only Object

```java
public class ChocolateBoiler {
    private static ChocolateBoiler uniqueInstance;     // the name the office wrote down

    private ChocolateBoiler() { }                      // nobody outside can say "new"

    public static ChocolateBoiler getInstance() {      // the office
        if (uniqueInstance == null) {                  // nobody asked before?
            uniqueInstance = new ChocolateBoiler();    // create it, once
        }
        return uniqueInstance;                         // always the same one
    }
}
```

<v-click>

**Monday:** a second `new ChocolateBoiler()` doesn't compile.  
**Wednesday:** the field is `private`, so nobody can replace the boiler.

</v-click>

---
layout: default
---

# The Singleton Pattern, Defined

<img :src="'/singleton-class-diagram.png'" style="max-height: 280px; margin: 0 auto; display: block;" />

> **The Singleton Pattern** ensures a class has only one instance, and provides a global point of access to it.

---
layout: two-cols
layoutClass: gap-6
---

# Friday — "Chocolate on the Floor. AGAIN!"

But now we **have** a Singleton!

<v-click>

The factory got faster. The two shifts run **at the same time**, in two threads.

</v-click>
<v-click>

A **thread** is one worker who goes through the code, line by line.

Two threads are two workers in the same code.

</v-click>

::right::

<img :src="'/boiler-spill.png'" style="max-height: 400px; margin: 0 auto; display: block;" />

---
layout: two-cols
layoutClass: gap-6
---

# Two Visitors, Two Clerks

The first day of school. Two visitors come in at the same moment.

- Clerk one: "No principal yet."
- Clerk two: "No principal yet."

**Both** choose one.

<v-click>

Now read the picture from top to bottom.

Both threads see `null` **before** a boiler exists. Both create one.

</v-click>

::right::

<img :src="'/two-threads.png'" style="max-height: 400px; margin: 0 auto; display: block;" />

---
layout: default
---

# Fix 1 and Fix 2

**1. `synchronized`** — one visitor at a time. The others wait at the door.

```java
public static synchronized ChocolateBoiler getInstance() { ... }
```

Simple, and it always works. The price: everybody waits, every time.

<v-click>

**2. Create it early** — choose the principal before the school opens.

```java
private static ChocolateBoiler uniqueInstance = new ChocolateBoiler();
```

Java runs this line once, when it loads the class.

</v-click>

---
layout: default
---

# Pause — Discuss

> `private static ChocolateBoiler uniqueInstance = new ChocolateBoiler();`
>
> When is this object created: on the first call to `getInstance()`, or earlier? What's the downside if the object is slow to create, and today nobody needs it?

---
layout: default
---

# Fix 3 — Look First, Wait Only If You Must

This one is called **double-checked locking**.

```java
private volatile static ChocolateBoiler uniqueInstance;

public static ChocolateBoiler getInstance() {
    if (uniqueInstance == null) {                      // look first, without waiting
        synchronized (ChocolateBoiler.class) {         // only now: one at a time
            if (uniqueInstance == null) {              // look again
                uniqueInstance = new ChocolateBoiler();
            }
        }
    }
    return uniqueInstance;
}
```

Fast, but easy to get wrong. Without `volatile`, a thread can see a boiler that isn't finished yet.

---
layout: default
---

# Fix 4 — Let Java Do It

The one that *Head First Design Patterns* recommends today: an **`enum`**.

```java
public enum ChocolateBoiler {
    UNIQUE_INSTANCE;

    // fields and methods go here, like in any class
}

// usage
ChocolateBoiler.UNIQUE_INSTANCE.fill();
```

Java promises: `UNIQUE_INSTANCE` is created **exactly once**, even with many threads.

No `null`, no `getInstance()`, no `synchronized`.

---
layout: default
---

# When Not to Use Singleton

We write a test. It needs a **new, empty** boiler:

```java
ChocolateBoiler boiler = ChocolateBoiler.getInstance();
// Full? Empty? It depends on which test ran before this one.
```

<v-click>

Any code can reach the boiler and change it. It's a **global variable** in nicer clothes.

</v-click>
<v-click>

Very often this is better: create **one** object in `main`, and **pass it** to everybody.

```java
ChocolateBoiler boiler = new ChocolateBoiler();     // one, created in main
MorningShift morning = new MorningShift(boiler);    // now we can see who uses it
```

This is called **dependency injection**.

</v-click>

---
layout: default
---

# Singleton, or Pass It Around?

| Use a Singleton when... | Pass one object around when... |
|---|---|
| there is only one **in the real world**: a boiler, a printer, a device | you only *want* one, because it's easy to reach |
| a second object would break something | a second object would be fine, for example in a test |

<v-click>

Not sure? **Pass it around.**

</v-click>

---
layout: section
---

# Homework
## Refactor the Chocolate Boiler

---
layout: default
---

# The Chocolate Boiler

Open the **`singleton`** folder in IntelliJ and follow its `README.md`. It starts from our first attempt. **Change the design, not the output.**

**Step 1 (~5 min)** — press ▶ next to `main` in `ChocolateFactory.java`. Then write `new ChocolateBoiler()` in the evening shift. What happens to the chocolate? Change it back.

**Step 2 (~10 min)** — README Steps 1 to 3: refactor to Singleton. Now Java refuses the second boiler.

**Step 3 (~5 min)** — README Step 4: twenty threads ask at the same moment. The test is **red**, and that's what we want to see. One word fixes it.

**Challenge** — README part 6: turn the boiler into an `enum`. Which lines disappear?

---
layout: section
---

# Part 2 — The Command Pattern

---
layout: two-cols
layoutClass: gap-6
---

# The Story — A Remote Control

**Home Automation or Bust** sends us a new job: one remote for the whole house.

- **Seven slots.** The customer decides which device goes where.
- An **on** and an **off** button for each slot.
- One **undo** button. It takes back the last thing you did.

::right::

<img :src="'/remote-control.png'" style="max-height: 420px; margin: 0 auto; display: block;" />

---
layout: two-cols
layoutClass: gap-6
---

# What They Give Us

The devices come from many companies. **We can't change these classes.**

<v-click>

Look at the methods:

- light: `on()`, `off()`
- garage door: `up()`, `down()`
- hot tub: `jetsOn()`, `jetsOff()`

</v-click>
<v-click>

And next year there will be devices that nobody knows yet.

</v-click>

::right::

<img :src="'/vendor-classes.png'" style="max-height: 420px; margin: 0 auto; display: block;" />

---
layout: default
---

# What Must Happen on Each Push

A light is on slot 0, and a stereo is on slot 1.

| Push | What must happen |
|---|---|
| Slot 0, on | The light goes on |
| Slot 1, on | The stereo goes on, **and** plays the CD, **and** sets the volume to 11 |
| Undo | The stereo goes off again |
| Slot 5, on | Nothing. The slot is empty. |

<v-click>

For the user, every button is the same. What happens behind it is different every time.

</v-click>

---
layout: default
---

# First Attempt — Ask Which Slot It Is

```java
public class RemoteControl {
    private Light  light;
    private Stereo stereo;

    public void onButtonWasPushed(int slot) {
        if (slot == 0) {
            light.on();
        } else if (slot == 1) {
            stereo.on();
            stereo.setCD();
            stereo.setVolume(11);
        }
        // ... remember this button for undo
    }
    // offButtonWasPushed() and undoButtonWasPushed() ask the same questions again
}
```

<v-click>

**It works!** Even undo works. The customer is happy. We go home.

</v-click>

---
layout: default
---

# Monday — "Put My Garage Door on Slot 2"

We open `RemoteControl` and change it in **five** places:

<v-click>

1. a new field
2. the constructor
3. the on button
4. the off button
5. the undo button

</v-click>
<v-click>

One mistake here, and the **light** that already worked can stop working.

</v-click>

---
layout: default
---

# Then the Phone Rings Again

**Wednesday:** "The stereo is too loud. It should start at volume 5."

<v-click>

→ Open `RemoteControl` again. Why does a class about **buttons** change when the **music** is too loud?

</v-click>

**Friday:** "I want one button for a **party**: the light *and* the stereo."

<v-click>

→ Another `else if`, and we **copy** the lines for the light and the stereo into it. For undo, we copy them again, backwards.

</v-click>

---
layout: default
---

# What Went Wrong?

`RemoteControl` knows every device's **name**, **every method** of it, and **which slot** it's on.

So every change in the house is a change to the remote.

<v-click>

**What varies?** What *happens* when you push a button.

**What stays the same?** You push a button, and the remote remembers it for undo.

</v-click>

---
layout: default
---

# Pause — Discuss

> A new hot tub arrives. It has a method called `jetsOn()`. Which file do you open? Which SOLID principle does that break?

---
layout: statement
---

# How can the remote turn on the light without knowing that lights exist?

---
layout: two-cols
layoutClass: gap-6
---

# You Already Know the Answer — A Diner

1. You say what you want. It's written on an **order slip**.
2. The waitress takes the slip to the kitchen: **"Order up!"**
3. The cook reads the slip and makes the meal.

<v-click>

Can the waitress make a burger? **No.** Must she read the slip? **No.**

</v-click>
<v-click>

The slip is a **request that became a thing**. You can hold it, put it in a line, or keep it.

</v-click>

::right::

<img :src="'/diner-steps.png'" style="max-height: 330px; margin: 0 auto; display: block;" />

---
layout: default
---

# Same Story, Different Names

| The diner | The pattern | Remote control |
|---|---|---|
| The order slip | Command | `LightOnCommand`, ... |
| "Order up!" | `execute()` | what the button calls |
| The waitress | Invoker | `RemoteControl` |
| The cook | Receiver | `Light`, `Stereo` |
| The customer | Client | `RemoteLoader`: which slip goes where |

---
layout: image
image: /command-diner-mapping.png
backgroundSize: contain
---

---
layout: default
---

# Pause — Discuss

> The waitress says "Order up!" to every slip, whether it's a burger or a salad. What must all the slips have in common, so that she can do that?

---
layout: two-cols
layoutClass: gap-6
---

# Put the Request in an Object

Every slip has **the same method**. That's an **interface**:

```java
public interface Command {
    void execute();
}
```

<v-click>

A command holds two things:

- **who** does the work (the receiver)
- **what** to ask for

</v-click>

::right::

<img :src="'/encapsulated-request.png'" style="max-height: 380px; margin: 0 auto; display: block;" />

---
layout: default
---

# Each Slot Holds a Command

<img :src="'/remote-with-commands.png'" style="max-height: 420px; margin: 0 auto; display: block;" />

---
layout: image
image: /remote-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# And the Undo Button?

Who knows how to take back "light on"? **The command that did it.**

```java
public interface Command {
    void execute();
    void undo();      // the opposite of execute()
}
```

<v-click>

The remote only remembers the **last command**.

You push undo, and it says `undo()` to that one.

</v-click>

---
layout: default
---

# And an Empty Slot?

Slot 5 is empty. `null.execute()` crashes.

We could write `if (command != null)` in every button. Or we put an **empty order slip** in every empty slot:

```java
public class NoCommand implements Command {
    public void execute() { }     // do nothing
    public void undo()    { }     // do nothing
}
```

<v-click>

An object that does nothing, so nobody has to check for `null`, is called a **Null Object**.

</v-click>

---
layout: default
---

# A Command in Code

```java
public class LightOnCommand implements Command {
    private Light light;                         // who does the work

    public LightOnCommand(Light light) {
        this.light = light;
    }

    public void execute() { light.on(); }        // what to ask for
    public void undo()    { light.off(); }       // the opposite
}
```

<v-click>

`StereoOnWithCDCommand` does three things in `execute()`: on, CD, volume.

The remote never finds out.

</v-click>

---
layout: default
class: text-sm
---

# The Remote — No `if`, No Device Names

```java
public class RemoteControl {
    private Command[] onCommands  = new Command[7];
    private Command[] offCommands = new Command[7];
    private Command   lastCommand = new NoCommand();
    // the constructor puts a NoCommand in every slot

    public void setCommand(int slot, Command onCommand, Command offCommand) {
        onCommands[slot]  = onCommand;
        offCommands[slot] = offCommand;
    }

    public void onButtonWasPushed(int slot) {    // the off button works the same way
        onCommands[slot].execute();              // "Order up!"
        lastCommand = onCommands[slot];
    }

    public void undoButtonWasPushed() {
        lastCommand.undo();
    }
}
```

---
layout: default
---

# Follow One Button

`remoteControl.onButtonWasPushed(0)`

1. The remote takes the command in slot 0. It doesn't know what kind it is
2. It calls `execute()` on it
3. The command is a `LightOnCommand`. It calls `light.on()`
4. The light prints `Living Room light is on`
5. The remote saves the command in `lastCommand`, for undo

<v-click>

The remote stops caring after step 2. The rest is the command's business.

</v-click>

---
layout: image
image: /command-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# The Command Pattern, Defined

> **The Command Pattern** encapsulates a request as an object, thereby letting you parameterize other objects with different requests, queue or log requests, and support undoable operations.

| Role | Its job | In the remote control |
|---|---|---|
| Client | Creates the commands | `RemoteLoader` |
| Invoker | Holds commands, calls `execute()` | `RemoteControl` |
| Command | The interface they all share | `Command` |
| Concrete command | Knows who, and what to ask for | `LightOnCommand`, ... |
| Receiver | Really does the work | `Light`, `Stereo` |

---
layout: two-cols
layoutClass: gap-8
---

# The Party Button

A command that is made of **other commands**:

```java
public void execute() {
    for (Command command : commands) {
        command.execute();
    }
}

public void undo() {        // backwards
    int last = commands.length - 1;
    for (int i = last; i >= 0; i--) {
        commands[i].undo();
    }
}
```

`MacroCommand` is just another `Command`.  
Lines changed in `RemoteControl`: **zero**.

::right::

<img :src="'/party-mode.png'" style="max-height: 440px; margin: 0 auto; display: block;" />

---
layout: two-cols
layoutClass: gap-6
---

# A Line of Commands

You can't put a method call like `light.on()` in a list.

You **can** put an object in a list.

<v-click>

- **Queue:** commands wait in a line, and threads take them out and call `execute()`
- **Log:** write every command to a file, and run them again after a crash

</v-click>

::right::

<img :src="'/command-queue.png'" style="max-height: 430px; margin: 0 auto; display: block;" />

---
layout: section
---

# Exercise
## Refactor the Remote Control

---
layout: default
---

# The Remote Control

Open the **`command`** folder in IntelliJ and follow its `README.md`. It starts from our first attempt. **Change the design, not the output.**

**Step 1 (~3 min)** — press ▶ next to `main` in `RemoteLoader.java`. Then swap the light and the stereo in `onButtonWasPushed` only. What does slot 0 do now? Change it back.

**Step 2 (~20 min)** — README Steps 1 to 4: refactor to Command. The test is green again at the end.

**Homework** — README Step 5: the garage door on slot 2. **You may not open `RemoteControl.java`.**

How many lines of `RemoteControl` did you change for the garage door? It should be **zero**.

**Challenge** — README part 6: `MacroCommand`, the party button.

---
layout: default
class: text-sm
---

# Recap

- **Singleton**: a class has only one object, and everybody gets it in the same way: a private constructor, a static field and `getInstance()`.

- With two threads, the simple version can create **two** objects. Fix it with `synchronized`, or use an `enum`.

- Use Singleton only when there is really just one in the world. Most of the time, create one object and **pass it around**.

- **Command**: put a request in an object. The one who asks doesn't know who does the work.

- Because a request is an object, you can **store** it, **undo** it, put it in a **queue**, and combine many into one.

- A **Null Object** does nothing, so nobody has to check for `null`.

- **Mini-project #1 is due today.**
