# 8. Singleton & Command

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Complete session 7. This lesson works the same way: first a story, then the problem, then the pattern.
- Remember two ideas: `static` and `private` in Java, and **Open-Closed** from session 3 (add new code, don't edit old code).
- **Mini-project #1 is due today.**

**By the end you'll be able to:**
- Explain the Singleton Pattern with a chocolate boiler: one object, and one way to get it.
- Make a Singleton safe when two threads ask at the same moment.
- Say when Singleton is *not* a good idea, and what to do instead.
- Explain the Command Pattern with an order slip in a diner.
- Turn a request into an object, so you can store it, undo it, and put many of them behind one button.

---

## Part 1 — The Singleton Pattern

### The story: a chocolate factory

**Choc-O-Holic** makes chocolate bars. They have one big boiler. It takes in milk and chocolate, boils the mixture, and sends it to the next machine.

![The chocolate boiler](./assets/chocolate-boiler.png)

A computer controls the boiler. The class has three jobs, and it's careful with all of them:

```java
public class ChocolateBoiler {
    private boolean empty  = true;
    private boolean boiled = false;

    public void fill() {
        if (empty) {                    // never fill a full boiler
            empty  = false;
            boiled = false;
        }
    }

    public void boil() {
        if (!empty && !boiled) {        // never boil an empty boiler
            boiled = true;
        }
    }

    public void drain() {
        if (!empty && boiled) {         // never drain a mixture that isn't boiled
            empty = true;
        }
    }
}
```

This is a good class. Nothing is wrong yet.

### Two shifts, one boiler

Two teams work in the factory. Here is what must *happen* on a normal day:

| Shift | It calls | What the boiler does |
|---|---|---|
| Morning | `fill()` | Fills up with milk and chocolate |
| Evening | `fill()` | **Nothing.** It's already full. |
| Evening | `boil()`, then `drain()` | Boils the mixture and sends it on |

Look at the second line. The evening shift calls `fill()` too, just to be sure. It's safe, because the boiler **remembers** that it's full. But that only works if both shifts talk to **the same object**.

### First attempt: one boiler, and a rule

So we create one boiler, put it where everybody can reach it, and write down the rule:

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

**This works.** Both shifts use the same boiler. The customer is happy, and we go home.

### Then the phone rings

**Monday. "There's chocolate all over the floor!"** A new colleague wrote the night shift, and never read the comment:

```java
ChocolateBoiler boiler = new ChocolateBoiler();   // a second object!
boiler.fill();                                    // "I'm empty", it says. So it fills.
```

The new *object* thinks it's empty. The real *boiler* was already full. Java didn't complain.

**Wednesday. "It happened again!"** This time nobody wrote a new shift. Somebody wanted to "reset" the boiler in the middle of the day:

```java
ChocolateFactory.boiler = new ChocolateBoiler();  // the field is public, so anybody can do this
```

| Day | What happened | What stopped the mistake? |
|---|---|---|
| Monday | Somebody created a second boiler | Nothing. Only a comment said no. |
| Wednesday | Somebody replaced the boiler | Nothing. The field is `public`. |

### What went wrong

The code did work. The problem is **who protects the rule**. A comment can't stop anybody. The rule "there is only one boiler" is in our heads, and not in the code.

In the last sessions we always asked *"what varies?"* Here the question is the opposite: **what must never vary?** The number of boilers. It's always one.

So we need something that sounds impossible: **a class that nobody can create a second object of.** How?

---

### An idea from school

You already know something that works this way. Think of the principal of a school:

1. A school has **one** principal.
2. You can't make yourself a new principal because you have a question.
3. You go to the **office** and ask: "Who is the principal?"
4. Everybody who asks gets **the same person**.

And on the very first day of a new school? Somebody asks for the principal, and there isn't one yet. So the office chooses one, **once**, and writes the name down. After that, it only reads the name.

Notice who protects the rule: **the office**. Not a comment, and not the visitors.

### Back to the chocolate factory

It's the same story with different names:

| The school | The pattern | Chocolate factory |
|---|---|---|
| The principal | the only object | the boiler |
| "You can't choose your own principal" | a `private` constructor | `private ChocolateBoiler()` |
| The name that the office wrote down | a `static` field | `uniqueInstance` |
| "Ask the office" | a `static` method | `ChocolateBoiler.getInstance()` |

> **Pause.** If the constructor is `private`, nobody outside the class can write `new ChocolateBoiler()`. So who can? And what kind of method can you call when you don't have an object yet?

---

### The solution — the class looks after its only object

The answer to the Pause: code **inside** the class can still write `new`. And a `static` method belongs to the class, so you can call it without an object. Put the two together:

```java
public class ChocolateBoiler {
    private static ChocolateBoiler uniqueInstance;     // the name that the office wrote down

    private boolean empty  = true;
    private boolean boiled = false;

    private ChocolateBoiler() { }                      // nobody outside can say "new"

    public static ChocolateBoiler getInstance() {      // the office
        if (uniqueInstance == null) {                  // nobody asked before?
            uniqueInstance = new ChocolateBoiler();    // create it, once
        }
        return uniqueInstance;                         // always the same one
    }

    // fill(), boil() and drain() don't change
}
```

Every shift asks the class:

```java
ChocolateBoiler boiler = ChocolateBoiler.getInstance();
boiler.fill();
```

And the two phone calls?

- **Monday, a second boiler:** `new ChocolateBoiler()` doesn't compile outside the class. Java stops the mistake for us.
- **Wednesday, replacing the boiler:** `uniqueInstance` is `private`. Nobody outside can touch it.

### The pattern defined

Here is the general picture. A pattern with only one class in it:

![Singleton with a static uniqueInstance and a static getInstance()](./assets/singleton-class-diagram.png)

> **The Singleton Pattern** ensures a class has only one instance, and provides a global point of access to it.

An *instance* is an object. "A global point of access" means that any code can call `getInstance()`.

---

### Friday: the phone rings again

**"Chocolate on the floor. AGAIN!"** But now we have a Singleton! How is that possible?

![A man looks at a boiler that leaks chocolate: "The new Singleton code was running fine. We just added some optimizations that make use of multiple threads"](./assets/boiler-spill.png)

The factory got faster. Now the two shifts run **at the same time**, in two threads. A *thread* is one worker who goes through the code, line by line. Two threads are two workers in the same code.

Think of the school office again, on the very first day. Two visitors come in at the same moment, and they talk to two different clerks. Clerk one looks at the list: no principal yet. Clerk two looks at the list: no principal yet. So **both** choose one. Now the school has two principals.

The same thing in code. Read this picture from top to bottom:

![Thread one and thread two both see null, and each one creates a ChocolateBoiler](./assets/two-threads.png)

Both threads ask `uniqueInstance == null` **before** either of them has created the boiler. Both see `null`, and both create one.

### Four ways to fix it

**1. `synchronized`: one visitor at a time.** Put one word in the method. While one thread is inside `getInstance()`, the others wait at the door.

```java
public static synchronized ChocolateBoiler getInstance() { ... }
```

This is simple and it always works. The price: everybody waits at the door, every time, even years after the boiler was created. For our factory that's no problem.

**2. Create it early: choose the principal before the school opens.**

```java
private static ChocolateBoiler uniqueInstance = new ChocolateBoiler();
```

Java runs this line once, when it loads the class, before any thread can ask.

> **Pause.** When is this object created: on the first call to `getInstance()`, or earlier? What's the downside if the object is slow to create, and today nobody needs it?

**3. Double-checked locking: look first, and wait only if you must.**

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

It's fast, but easy to get wrong. Without the word `volatile`, another thread can see a boiler that isn't finished yet. You'll meet this version in older code.

**4. An `enum`: let Java do it.** This is the one that *Head First Design Patterns* recommends today:

```java
public enum ChocolateBoiler {
    UNIQUE_INSTANCE;

    // fields and methods go here, like in any class
}

// usage
ChocolateBoiler.UNIQUE_INSTANCE.fill();
```

Java promises that `UNIQUE_INSTANCE` is created exactly once, even with many threads. There's no `null`, no `getInstance()` and no `synchronized`.

| | Safe with threads? | Remember |
|---|---|---|
| The first version | **No** | Fine to learn from, but don't use it with threads |
| `synchronized` | Yes | Simple; everybody waits at the door |
| Create it early | Yes | Simple; created even if nobody needs it |
| Double-checked locking | Yes, with `volatile` | Fast; easy to get wrong |
| `enum` | Yes | Shortest; start here in new code |

---

### When not to use Singleton

Singleton is the pattern with the worst reputation. Here's why. We write a test, and the test needs a **new, empty** boiler:

```java
ChocolateBoiler boiler = ChocolateBoiler.getInstance();
// Full? Empty? It depends on which test ran before this one.
```

We can't get a fresh one. That was the whole point! Any code can reach the boiler from anywhere and change it, and nobody can see that from the outside. It's a *global variable* in nicer clothes.

Very often, you don't need the class to protect the rule. Create **one** object in `main`, and **pass it** to everybody who needs it:

```java
ChocolateBoiler boiler = new ChocolateBoiler();     // one, created in main
MorningShift morning = new MorningShift(boiler);    // now we can see who uses it
EveningShift evening = new EveningShift(boiler);
```

A test can pass its own boiler. This is called **dependency injection**, and big frameworks such as Spring do it for you.

| Use a Singleton when... | Pass one object around when... |
|---|---|
| there is only one **in the real world**: a boiler, a printer, a device | you only *want* one, because it's easy to reach |
| a second object would break something | a second object would be fine, for example in a test |

---

## Exercise — Refactor the chocolate boiler (homework, ~25 min)

Unzip `session-08-singleton-and-command.zip`. In IntelliJ, choose **File → Open…** and open the **`singleton`** folder. Follow the `README.md` inside it; this is a summary.

The program starts at our **first attempt**: one boiler, and a comment that says *"please never create another one"*. It works. Your job is to refactor it to the Singleton Pattern **without changing what it prints**. A test, `OutputTest`, checks that for you.

### Step 1 — see the problem (~5 min)

Press ▶ next to `main` in `ChocolateFactory.java`:

```
The morning shift starts.
Filling the boiler with a milk/chocolate mixture.
The evening shift starts.
The boiler is already full.
Bringing the mixture to a boil.
Draining the boiled milk and chocolate.
```

Then write `new ChocolateBoiler()` in the evening shift and run it again. The boiler is filled twice, and Java doesn't complain. Change it back.

### Step 2 — refactor (~10 min)

README Steps 1 to 3. Add `getInstance()`, use it in both shifts, and make the constructor `private`. Run the test after every step. The output must stay the same. Now Java refuses the second boiler.

### Step 3 — two shifts at the same moment (~5 min)

README Step 4: Friday's phone call. Twenty threads ask for the boiler together. This test is **red** with your first `getInstance()`, and that's what we want to see. One word fixes it.

### Step 4 — challenge: the enum (~5 min)

README part 6. Turn the boiler into an `enum`. Which lines disappear?

---

## Part 2 — The Command Pattern

### The story: a remote control

A company called **Home Automation or Bust** saw our weather station and liked it. They send us a new job: a remote control for the whole house.

![A remote with seven slots, an on and an off button for each slot, and one undo button](./assets/remote-control.png)

It has **seven slots**. Each slot has an **on** button and an **off** button. The customer decides which device goes on which slot. At the bottom there's one **undo** button. It takes back the last thing you did.

### What they give us

The devices come from many different companies, so we can't change their classes. Here are some of them:

![Classes for lights, a stereo, a garage door, a hot tub and more; they all have different methods](./assets/vendor-classes.png)

Look at the names of the methods. A light has `on()` and `off()`. But a garage door has `up()` and `down()`, and a hot tub has `jetsOn()`. And next year there will be devices that nobody knows yet.

### What must happen when you push a button

Today the customer has a light on slot 0 and a stereo on slot 1:

| Push | What must happen |
|---|---|
| Slot 0, on | The light goes on |
| Slot 1, on | The stereo goes on, **and** plays the CD, **and** sets the volume to 11 |
| Undo | The stereo goes off again |
| Slot 5, on | Nothing. The slot is empty. |

Every button is the same for the *user*: push it. But what happens behind it is different every time.

### First attempt: ask which slot it is

```java
public class RemoteControl {
    private Light  light;
    private Stereo stereo;
    // plus two fields that remember the last button, for undo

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

    public void offButtonWasPushed(int slot) {
        if (slot == 0) {
            light.off();
        } else if (slot == 1) {
            stereo.off();
        }
        // ... remember this button for undo
    }

    // undoButtonWasPushed() asks the same questions again, and does the opposite
}
```

**This works.** Every button does the right thing, and undo works too. The customer is happy, and we go home.

### Then the phone rings

**Monday. "I bought a garage door. Put it on slot 2, please."** We open `RemoteControl` and change it in five places: a new field, the constructor, the on button, the off button and the undo button. If we make a mistake here, the light that already worked can stop working.

**Wednesday. "The stereo is too loud. It should start at volume 5."** We open `RemoteControl` again. Why does a class about *buttons* change when somebody's *music* is too loud?

**Friday. "I want one button for a party: the light *and* the stereo."** We need another `else if`, and we **copy** the lines for the light and the stereo into it. And for undo, we copy them again, backwards.

| Day | Request | What goes wrong | Symptom (session 1) |
|---|---|---|---|
| Monday | Add a device | Edit `RemoteControl` in five places, and risk the buttons that work | Rigidity, fragility |
| Wednesday | Change what one device does | Edit the class that all the devices share | Fragility |
| Friday | One button, many devices | Can't reuse a button, so we copy it | Immobility |

### What went wrong

The code did work. The problem is what `RemoteControl` **knows**. It knows the **name** of every device, **every method** of every device, and **which slot** it's on. So every change in the house becomes a change to the remote.

Ask the session 1 question, *"what varies?"* Here it's **what happens** when you push a button. And that's exactly the part we wrote into the remote. What stays the same? You push a button, and the remote remembers it for undo.

> **Pause.** A new hot tub arrives. It has a method called `jetsOn()`. Which file do you open? Which SOLID principle does that break?

So we need something that sounds impossible: **the remote must turn on the light, without knowing that lights exist.** How?

---

### An idea from a restaurant

You already know something that works this way. The book calls it the Objectville Diner. (A *diner* is a small, simple restaurant.)

![A customer gives an order slip to the waitress; the waitress takes it to the cook; the cook makes the meal](./assets/diner-steps.png)

1. You, the customer, say what you want. It's written on an **order slip**.
2. The waitress takes the slip to the kitchen and says: "Order up!"
3. The cook reads the slip and makes the meal.

Does the waitress know how to make a burger? No. Does she even need to read the slip? No. She does the same thing with every slip: **take it, and say "Order up!"**

The clever part is the slip. It's a **request that became a thing**. You can hold it, put it in a line with other slips, or keep it for later.

### Back to the remote control

What if each slot held an order slip? It's the same story with different names:

| The diner | The pattern | Remote control |
|---|---|---|
| The order slip | Command | `LightOnCommand`, ... |
| "Order up!" | `execute()` | what the button calls |
| The waitress | Invoker | `RemoteControl` |
| The cook | Receiver | `Light`, `Stereo` |
| The customer | Client | `RemoteLoader`: it decides which slip goes where |

The book draws the same picture twice, first with people and then with objects. This is the second one:

![The client creates a command, gives it to the invoker with setCommand(); later the invoker calls execute(), and the command calls the receiver](./assets/command-diner-mapping.png)

And the three phone calls?

- **Monday, a garage door:** write new slips for it. The remote doesn't change.
- **Wednesday, the volume:** open the slip that turns on the stereo, and nothing else.
- **Friday, the party button:** one slip that says "do all of these other slips".

> **Pause.** The waitress says "Order up!" to every slip, whether it's a burger or a salad. What must all the slips have in common, so that she can do that?

---

### The solution — put the request in an object

The answer to the Pause: every slip needs **the same method**. A promise that a class has a certain method is an **interface**:

```java
public interface Command {
    void execute();
}
```

A command holds two things: **who** does the work (the receiver), and **what** to ask for:

![A command with a receiver inside it; execute() calls receiver.action()](./assets/encapsulated-request.png)

Now each slot of the remote gets a command. The remote only calls `execute()`:

![Each slot holds a command; the button calls execute(), and the command calls the device](./assets/remote-with-commands.png)

Here are all the classes together. Compare it with the first attempt: `RemoteControl` has one arrow, to `Command`. It has no arrow to any device.

![RemoteLoader, RemoteControl, the Command interface, LightOnCommand, LightOffCommand and Light](./assets/remote-class-diagram.png)

### And the undo button?

Who knows how to take back "light on"? The command that did it! So we put one more method on every slip:

```java
public interface Command {
    void execute();
    void undo();      // the opposite of execute()
}
```

The remote only has to remember the **last command**. When you push undo, it says `undo()` to that one.

### And an empty slot?

Slot 5 is empty. An empty place in an array is `null`, and `null.execute()` crashes. We could write `if (command != null)` in every button. But there's a nicer way: put an **empty order slip** in every empty slot.

```java
public class NoCommand implements Command {
    public void execute() { }     // do nothing
    public void undo()    { }     // do nothing
}
```

An object that does nothing, so nobody has to check for `null`, is called a **Null Object**.

---

### The remote control implementation

**1. A command: who, and what.**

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

**2. A bigger command.** One button, three steps. The remote never finds out.

```java
public class StereoOnWithCDCommand implements Command {
    private Stereo stereo;

    public StereoOnWithCDCommand(Stereo stereo) {
        this.stereo = stereo;
    }

    public void execute() {
        stereo.on();
        stereo.setCD();
        stereo.setVolume(11);
    }

    public void undo() { stereo.off(); }
}
```

**3. The remote: no `if`, and no device names.**

```java
public class RemoteControl {
    private Command[] onCommands  = new Command[7];
    private Command[] offCommands = new Command[7];
    private Command   lastCommand = new NoCommand();

    public RemoteControl() {
        for (int slot = 0; slot < 7; slot++) {
            onCommands[slot]  = new NoCommand();        // empty order slips
            offCommands[slot] = new NoCommand();
        }
    }

    public void setCommand(int slot, Command onCommand, Command offCommand) {
        onCommands[slot]  = onCommand;
        offCommands[slot] = offCommand;
    }

    public void onButtonWasPushed(int slot) {
        onCommands[slot].execute();                     // "Order up!"
        lastCommand = onCommands[slot];
    }

    public void offButtonWasPushed(int slot) {
        offCommands[slot].execute();
        lastCommand = offCommands[slot];
    }

    public void undoButtonWasPushed() {
        lastCommand.undo();
    }
}
```

**4. The client puts the slips in the slots.**

```java
Light light = new Light("Living Room");

RemoteControl remoteControl = new RemoteControl();
remoteControl.setCommand(0, new LightOnCommand(light), new LightOffCommand(light));

remoteControl.onButtonWasPushed(0);     // Living Room light is on
remoteControl.undoButtonWasPushed();    // Living Room light is off
```

### Follow one button through the code

Here is everything that happens after `remoteControl.onButtonWasPushed(0)`:

1. The remote takes the command in slot 0. It doesn't know what kind of command it is.
2. It calls `execute()` on that command.
3. The command is a `LightOnCommand`. It calls `light.on()`.
4. The light prints `Living Room light is on`.
5. The remote saves the command in `lastCommand`, for undo.

The remote stops caring after step 2. What a command does is the command's business.

### And the party button?

Friday's customer gets a command that is made of **other commands**:

![Every remote needs a party mode: Sue thinks we need a button for each device; Mary says we can do this without changing the remote at all](./assets/party-mode.png)

```java
public class MacroCommand implements Command {
    private Command[] commands;

    public MacroCommand(Command[] commands) {
        this.commands = commands;
    }

    public void execute() {
        for (Command command : commands) {
            command.execute();
        }
    }

    public void undo() {                                  // backwards: the last one first
        for (int i = commands.length - 1; i >= 0; i--) {
            commands[i].undo();
        }
    }
}
```

To the remote, a whole party is just another `Command`. **Zero lines change in `RemoteControl`.**

---

### The pattern defined

Here is the general picture, for any program and not just a remote control:

![Client, Invoker, the Command interface, ConcreteCommand and Receiver](./assets/command-class-diagram.png)

| Role | Its job | In the remote control |
|---|---|---|
| Client | Creates the commands and says which device they use | `RemoteLoader` |
| Invoker | Holds commands, and calls `execute()` | `RemoteControl` |
| Command | The interface that all commands share | `Command` |
| Concrete command | Knows who does the work, and what to ask for | `LightOnCommand`, `StereoOffCommand`, ... |
| Receiver | Really does the work | `Light`, `Stereo`, `GarageDoor` |

Now the formal definition should be easy to read. "Parameterize" means that you can give the same remote different commands:

> **The Command Pattern** encapsulates a request as an object, thereby letting you parameterize other objects with different requests, queue or log requests, and support undoable operations.

### Why "queue or log"?

A cook with many slips works through them one by one. A program can do that too. Put commands in a line (a *queue*), and let a few threads take them out and call `execute()`:

![Commands wait in a job queue; threads take them out one by one and execute them](./assets/command-queue.png)

The threads don't know if a command downloads a file or calculates something. They only call `execute()`. You can also write every command to a file (a *log*), and run them all again after a crash. None of this is possible with a plain method call like `light.on()`: you can't put a method call in a list, but you can put an **object** in a list.

---

## Exercise — Refactor the remote control

In IntelliJ, choose **File → Open…** and open the **`command`** folder. Follow the `README.md` inside it; this is a summary.

The program starts at our **first attempt**: a remote that knows every device, with an `if`/`else` for each button. It works. Your job is to refactor it to the Command Pattern **without changing what it prints**. `OutputTest` checks that for you.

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

README Steps 1 to 4. Create `Command`, then the four commands for the light and the stereo. Give the remote seven slots, filled with `NoCommand`. Then delete the `if`/`else` from the buttons. Run the test after every step. The code has errors until all four parts of Step 4 are done. That's expected. At the end, the output must be the same.

### Step 3 — prove it was worth it (homework, ~10 min)

README Step 5: Monday's phone call. Put a garage door on slot 2, with one rule: **you may not open `RemoteControl.java`**.

Count the lines you changed in `RemoteControl` to add the garage door. It should be **zero**.

### Step 4 — challenge: party mode (homework, ~15 min)

README part 6: Friday's phone call. Write `MacroCommand`, and don't open `RemoteControl`.

The solutions for both projects will be handed out after class.

---

## Recap

- **The Singleton Pattern** makes sure that a class has only one object, and gives everybody one way to get it: a private constructor, a static field and `getInstance()`.
- With two threads, the simple version can create two objects. Fix it with `synchronized`, by creating the object early, with double-checked locking, or with an `enum`.
- Use Singleton only when there is really just one in the world. Most of the time, create one object and pass it around.
- **The Command Pattern** puts a request in an object. The one who asks (the invoker) doesn't know who does the work (the receiver).
- Because a request is an object, you can store it, undo it, put it in a queue, and combine many into one (`MacroCommand`).
- A **Null Object** such as `NoCommand` does nothing, so nobody has to check for `null`.

## Glossary

| Term | Meaning |
|---|---|
| Singleton Pattern | A class has only one object, and gives everybody one way to get it. |
| Instance | Another word for an object of a class. |
| Thread | One worker that goes through the code. Two threads can be in the same code at the same moment. |
| `synchronized` | Only one thread at a time can be inside this method. |
| Double-checked locking | Look first without waiting; wait only if the object doesn't exist yet. |
| Dependency injection | Create an object outside, and pass it to everybody who needs it. |
| Command Pattern | Puts a request in an object, so the one who asks doesn't know who does the work. |
| Invoker | Holds a command and calls `execute()` (the remote control). |
| Receiver | The object that really does the work (the light). |
| Client | Creates the commands and puts them in the invoker. |
| Undo | Take back the last command: the command itself knows its opposite. |
| Null Object | An object that does nothing, so nobody has to check for `null`. |
| MacroCommand | A command that is made of other commands. |

## Take it home

Singleton: find a class in code you know that is a Singleton, but doesn't really need to be. Write two sentences: what would change if you created one object in `main` and passed it to the constructors instead?

Command: think of a program with an undo button, such as a text editor or a drawing app. Write three sentences: what is one command, what does its `execute()` do, and what must it remember to `undo()` it?
