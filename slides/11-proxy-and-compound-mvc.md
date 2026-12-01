---
layout: section
---

# Session 11 — Proxy & Compound Patterns (MVC)

---
layout: default
---

# Learning Objectives

<v-click>

- Explain the **Proxy Pattern** — remote, virtual, protection

</v-click>
<v-click>

- Define what makes a **compound pattern** different from just "using multiple patterns"

</v-click>
<v-click>

- Decompose **MVC** into Observer + Strategy + Composite

</v-click>
<v-click>

- Trace a user action through a complete MVC system

</v-click>

---
layout: default
---

# Pause — Discuss

> What do you think should happen instead? The monitor still wants to call `machine.getCount()` and `machine.getState()`. What could stand in for the machine on the monitor's side?

---
layout: default
---

# Proxy — Three Flavors

> **The Proxy Pattern** provides a surrogate or placeholder for another object to control access to it.

<v-click>

**Remote proxy** — local stand-in for a remote object. Handles network marshalling.
*Example: RMI stub for a gumball machine in a distant store.*

</v-click>
<v-click>

**Virtual proxy** — lazy creation for expensive objects.
*Example: album cover placeholder while image loads from network.*

</v-click>
<v-click>

**Protection proxy** — filter access by role.
*Example: employee can read salary; only HR can write it.*

</v-click>

---
layout: default
---

# Remote Proxy in Action

**Problem:** CEO wants to monitor gumball machines in stores across the country from one screen.

```java
// The Subject interface — shared by real machine and proxy
interface GumballMachineRemote extends Remote {
    int getCount() throws RemoteException;
    String getLocation() throws RemoteException;
    State getState() throws RemoteException;
}
```

Monitor calls methods on `GumballMachineProxy` — it looks and acts like the real machine but relays calls over the network.

---
layout: image
image: /proxy-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Proxy — Definition

> **The Proxy Pattern** provides a surrogate or placeholder for another object to control access to it.

| Role | Meaning |
|---|---|
| Subject | the interface both share |
| RealSubject | the object that does the real work |
| Proxy | holds the RealSubject and **controls access** to it |

The client is written against the Subject, so a proxy can be swapped in without the client knowing.

---
layout: default
---

# Proxy vs. Decorator vs. Adapter

All three wrap another object. The intent differs:

| Pattern | Intent | Same interface? |
|---|---|---|
| Decorator | Add behavior | ✅ Yes |
| Adapter | Bridge incompatible interfaces | ❌ No |
| **Proxy** | **Control access** | ✅ Yes |

---
layout: default
---

# Virtual Proxy — Lazy Loading

```java
class ImageProxy implements Icon {
    ImageIcon realIcon;        // null until loaded
    boolean imageLoaded = false;

    public void paintIcon(Component c, Graphics g, int x, int y) {
        if (imageLoaded) {
            realIcon.paintIcon(c, g, x, y);
        } else {
            g.drawString("Loading album cover...", x+300, y+190);
        }
    }
}
```

Real icon created only when the image finishes downloading. Caller never knows it's a proxy.

---
layout: default
---

# Pause — Discuss

> Which of the three proxy types would you use to add caching — returning a stored result instead of calling a slow database method every time? Think about what "controlling access" means in that case before reading on.

---
layout: default
---

# What Is a Compound Pattern?

Two or more patterns combined into a solution to a **recurring, general** problem.

- Using Observer and Strategy in the same project is **not** a compound pattern
- The *combination itself* must be reusable, in the same shape, across many problems

The most important one you will meet: **Model – View – Controller**.

---
layout: default
---

# MVC — Big Picture

Music player: the classic MVC example.

- **Model** — song database, play state. No UI knowledge.
- **View** — displays controls and current state.
- **Controller** — handles user actions; tells model what to do.

<v-click>

User clicks Play →
1. View → Controller: "play button pressed"
2. Controller → Model: `model.play()`
3. Model changes state → notifies Views (Observer)
4. View → Model: fetches updated state → re-renders

</v-click>

---
layout: default
---

# Pause — Discuss

> Why does the Controller sit between the View and the Model? What would happen if the View called `model.play()` directly? Think about what you'd have to change if you wanted to add a remote control or a keyboard shortcut for the same action.

---
layout: image
image: /mvc-relationships.png
backgroundSize: contain
---

---
layout: image
image: /mvc-patterns-inside.png
backgroundSize: contain
---

---
layout: default
---

# Patterns Inside MVC

| Pattern | Where |
|---|---|
| **Observer** | Model notifies Views when state changes |
| **Strategy** | Controller is a swappable strategy for the View |
| **Composite** | View hierarchy: panels contain buttons contain icons |

The Controller is a **Strategy**:
```java
interface ControllerInterface { void play(); void stop(); void setBPM(int bpm); }
```
Swap the controller → same View, different behaviour. No view code changes.

---
layout: statement
---

# The Controller Is a Strategy

> Swap the controller — same view, different behaviour.
> The view knows *how to render*; the controller knows *what to do*.

---
layout: default
---

# MVC in 30 Lines of Java

```java
public class PlayerModel {                          // MODEL: state + Observer subject
    private final List<PlayerObserver> observers = new ArrayList<>();
    private boolean playing = false;

    public void play() { playing = true; notifyObservers(); }
    private void notifyObservers() {
        for (PlayerObserver o : observers) o.modelChanged();
    }
}

public class PlayerController implements ControllerInterface {   // CONTROLLER: the Strategy
    private final PlayerModel model;
    public void playClicked() { model.play(); }
}

public class PlayerView implements PlayerObserver {              // VIEW
    private ControllerInterface controller;
    public void userClicksPlay() { controller.playClicked(); }   // delegate
    public void modelChanged()   { /* pull state from the model and redraw */ }
}
```

---
layout: default
---

# A Virtual Proxy You Can Run

```java
public class ImageProxy implements Image {
    private final String fileName;
    private RealImage realImage;            // null until really needed

    public ImageProxy(String fileName) { this.fileName = fileName; }   // cheap

    public String getName() { return fileName; }   // no real image needed

    public void display() {
        if (realImage == null) {
            realImage = new RealImage(fileName);   // slow, done once
        }
        realImage.display();
    }
}
```

The client holds an `Image`. It cannot tell the proxy from the real thing.

---
layout: default
---

# The Patterns We Are Not Covering

| Pattern | Reach for it when... |
|---|---|
| **Bridge** | an abstraction *and* its implementation both vary |
| **Builder** | building an object takes many steps or optional parts |
| **Chain of Responsibility** | several objects might handle a request |
| **Flyweight** | a huge number of near-identical objects eats memory |

Recognize the moment. Read the two pages in the HFDP appendix when it comes.

---
layout: default
---

# The Patterns We Are Not Covering (2)

| Pattern | Reach for it when... |
|---|---|
| **Interpreter** | you evaluate sentences of a small language |
| **Mediator** | many objects all talk to each other |
| **Memento** | you save and restore state (undo, save game) |
| **Prototype** | creating is expensive, so you copy an existing one |
| **Visitor** | you add operations to a Composite without changing it |

Pick one row. Which SOLID principle does it lean on most?

---
layout: default
---

# Exercise

Open the exercise project in IntelliJ. Press ▶ next to `main` in each file below.

**1. Virtual proxy:** implement `ImageProxy.display()`. Run `ProxyTestDrive.java` — three covers listed, one loaded, once.

**2. Tiny MVC:** implement `PlayerModel.notifyObservers()` and the three `PlayerController` methods. Run `MvcTestDrive.java`:

```
[user clicks PLAY]
  View shows: PLAYING - Track A
```

**3. Trace** one PLAY click through your code. Label each call: Strategy, Observer, or plain call.

**Mini-project #2 assigned:** a small app using at least **4 patterns** on purpose.
- Text editor, drawing tool, or stock ticker work well
- Document which class plays which role in each pattern
- Due: **session 14**
---
layout: default
class: text-sm
---

# Recap

- The **Proxy Pattern** provides a surrogate that controls access to another object.
- **Remote proxy**: marshals calls across a network. **Virtual proxy**: lazy-creates expensive objects. **Protection proxy**: enforces access rights.
- Proxy and RealSubject implement the same interface — clients cannot tell the difference. This is what makes substitution transparent.
- **MVC is a compound pattern**: Observer (model notifies views) + Strategy (controller is swappable) + Composite (view hierarchy).
- The **Controller** sits between View and Model so you can swap behavior without touching the rendering code.
- When you see a wrapper object, ask three questions: Is it adding? Is it translating? Is it guarding? The answer tells you whether you're looking at a Decorator, Adapter, or Proxy.

