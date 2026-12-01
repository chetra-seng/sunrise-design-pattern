# Session 11 — Proxy & Compound Patterns (MVC)

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Sessions 6 (Strategy and Observer), 7 (Decorator and the factories), and 10 (Iterator/Composite) are all prerequisites — MVC weaves them together.
- **Mini-project #2 is assigned today** (due session 14).
- You should be comfortable with Java interfaces and the idea of one object delegating work to another.

**By the end you'll be able to:**
- Explain the Proxy Pattern and describe remote, virtual, and protection proxies.
- Write a skeleton Subject interface and Proxy class that looks identical to the RealSubject from the client's point of view.
- Describe what a compound pattern is and why MVC qualifies.
- Decompose MVC into its constituent patterns: Observer, Strategy, and Composite.
- Trace the flow of a user action through a complete MVC system and label each arrow with the pattern driving it.

---

## Part 1 — The Proxy Pattern

### The problem: reaching objects you can't touch directly

Imagine this scenario: your gumball machine business is now huge. Machines are installed in stores across the whole country. As CEO, you want a single screen that shows, in real time, the state and gumball count of every machine — from machines sitting in Phnom Penh to Siem Reap to Kampot.

Here is the naive approach a new programmer might try:

```java
// Naive: the monitor just holds a direct reference
GumballMachine machine = new GumballMachine("Phnom Penh", 100);
monitor.setMachine(machine);
```

This works fine when the monitor and the machine run in the same JVM on the same computer. But the machines in other cities are running in completely different JVMs on completely different hardware. You cannot pass a `new GumballMachine(...)` across a network. The direct reference breaks.

> **Pause.** What do you think should happen instead? The monitor still wants to call `machine.getCount()` and `machine.getState()`. What could stand in for the machine on the monitor's side?

The answer is a **proxy** — an object that sits on the monitor's side and *looks exactly like* a real gumball machine. The monitor calls `proxy.getCount()` and has no idea it's talking to a stand-in. The proxy quietly marshals that call over the network to the real machine and returns the result.

---

### How the Remote Proxy works in code

Both the real machine and the proxy implement the same interface. The monitor is programmed to that interface, so it cannot tell them apart:

```java
// The Subject — both RealSubject and Proxy implement this
interface GumballMachineRemote extends Remote {
    int getCount() throws RemoteException;
    String getLocation() throws RemoteException;
    State getState() throws RemoteException;
}
```

The `Remote` marker and `RemoteException` are Java RMI plumbing. The important thing for the pattern is: both `GumballMachine` (the real object, far away) and `GumballMachineProxy` (the local stand-in) implement `GumballMachineRemote`.

The monitor code never changes regardless of whether it talks to a local machine or a proxy across the country:

```java
// Monitor treats proxy identically to a local machine
void report(GumballMachineRemote machine) throws RemoteException {
    System.out.println("Location: " + machine.getLocation());
    System.out.println("Count: " + machine.getCount());
    System.out.println("State: " + machine.getState());
}
```

Pass it a `GumballMachine` — works. Pass it a `GumballMachineProxy` — still works, this time over the network. Same interface, transparent substitution.

---

### Three kinds of proxy

**Remote proxy** — acts as a local stand-in for an object in a different address space (another JVM, another machine). Marshals method calls over the network. Java RMI uses remote proxies: the client holds a stub, the stub sends calls to a skeleton on the server.

**Virtual proxy** — controls access to an object that is expensive to create. Creates the object lazily — only when truly needed. A classic example: an album-cover image that loads from the network. While the real image is downloading, the proxy shows a placeholder. Once the download finishes, the proxy hands off to the real image object.

Here is what that looks like in Java:

```java
class ImageProxy implements Icon {
    ImageIcon realIcon;        // null until the image finishes loading
    URL imageURL;
    boolean imageLoaded = false;

    public ImageProxy(URL url) { this.imageURL = url; }

    public int getIconWidth() {
        return imageLoaded ? realIcon.getIconWidth() : 800;
    }

    public int getIconHeight() {
        return imageLoaded ? realIcon.getIconHeight() : 600;
    }

    public void paintIcon(Component c, Graphics g, int x, int y) {
        if (imageLoaded) {
            realIcon.paintIcon(c, g, x, y);
        } else {
            g.drawString("Loading album cover, please wait...", x + 300, y + 190);
            // In a real implementation: start a background thread to load the image
            // When loading completes: realIcon = new ImageIcon(imageURL); imageLoaded = true;
        }
    }
}
```

The `JFrame` holds an `ImageProxy` as its icon. It calls `paintIcon()` on every repaint. The proxy shows a loading message until `imageLoaded` becomes true. The moment it's ready, subsequent repaints show the real image. The `JFrame` never changed — it still thinks it has an `Icon`.

**Protection proxy** — controls access based on the caller's role. A Java dynamic proxy can intercept every method call and check permissions before forwarding. For example: an employee can call `getSalary()` on their own record, but calling `setSalary()` throws an `IllegalAccessException` unless the caller has an HR role. The real salary object never sees the call.

> **Pause.** Which of the three proxy types would you use to add caching — returning a stored result instead of calling a slow database method every time? Think about what "controlling access" means in that case before reading on.

*(Answer: Virtual proxy is the closest fit — the real call is "expensive" and you substitute a cheaper stand-in. But protection proxy can also model it if you think of caching as "you don't need the real object right now, here's what I already have." The key point: either way, the caller's code doesn't change.)*

---

### The Proxy Pattern defined

> **The Proxy Pattern** provides a surrogate or placeholder for another object to control access to it.

![Proxy Pattern class diagram](./assets/proxy-class-diagram.png)

| Role | Gumball example |
|---|---|
| **Subject** | `GumballMachineRemote` interface |
| **RealSubject** | `GumballMachine` (the real machine in the store) |
| **Proxy** | `GumballMachineProxy` (runs on the monitor machine) |

The Proxy and RealSubject both implement the same Subject interface. Clients depend on the interface, not on either concrete class. That is what makes the substitution invisible.

---

### Proxy vs. Decorator vs. Adapter

All three patterns wrap another object. Students often confuse them. The difference is *intent*:

| | Intent | Changes interface? |
|---|---|---|
| **Decorator** | Add behavior | No — same interface |
| **Adapter** | Bridge incompatible interfaces | Yes — different interface |
| **Proxy** | Control access | No — same interface |

A Decorator adds behavior you asked for. A Proxy controls access you might not have asked about. An Adapter translates between two shapes that were never designed to work together. When you see a wrapper, ask: is it adding, translating, or guarding?

---

## Part 2 — Compound Patterns & MVC

### What is a compound pattern?

A compound pattern combines two or more patterns into a solution that solves a recurring general problem. The key word is *general* — simply reaching for Observer and Strategy in the same project is not a compound pattern. The combination must be reusable in its own right, applicable to many different problems in the same way.

The most important compound pattern you'll encounter is **Model-View-Controller (MVC)**.

---

### MVC: the big picture

Think of a music player:

- **Model** — the database of songs, playlists, and play state. Knows nothing about the UI. Doesn't know if the UI is a desktop window, a command line, or a web page.
- **View** — the on-screen controls: play button, progress bar, song title. Displays model state. Knows nothing about *how* to handle a button press — it just reports it.
- **Controller** — handles button presses, interprets them, and asks the model to change accordingly.

![MVC relationships](./assets/mvc-relationships.png)

Flow of a user action:

1. User clicks Play → **View** tells **Controller** "play button pressed"
2. **Controller** calls `model.play()`
3. **Model** updates its state and notifies all registered **Views** (Observer pattern)
4. **View** asks the model for its current state and re-renders

> **Pause.** Why does the Controller sit between the View and the Model? What would happen if the View called `model.play()` directly? Think about what you'd have to change if you wanted to add a remote control or a keyboard shortcut for the same action.

The answer: if the View calls the model directly, you can't swap behavior without changing the View. The Controller is the seam. Different controllers give different behaviors to the same View — a remote control controller, a voice-control controller, a test controller that records calls. The View stays unchanged.

---

### The patterns inside MVC

MVC is not invented from scratch — it is Observer, Strategy, and Composite assembled into one recurring solution.

![MVC = Observer + Strategy + Composite](./assets/mvc-patterns-inside.png)

**Observer** — the Model is the Subject; Views are Observers. When model state changes, every registered View gets notified automatically. You learned this in session 6: the model calls `notifyObservers()`, each View's `update()` method fires. The model has no idea which Views are attached.

**Strategy** — the Controller is a strategy for the View. The View is programmed to a `ControllerInterface`, not to a concrete controller. You can swap in a different Controller without changing a single line of View code. This is the Strategy pattern from session 6, used at the seam between View and Model.

**Composite** — complex UIs are trees of components. A `JPanel` holds `JButton`s, which hold icons, which have borders. All are components. The View can treat a single button and a panel full of buttons the same way. This is the Composite pattern from session 10 at work inside the View layer.

---

### The Controller is a Strategy, not a function

The key insight: the View *delegates decisions* to the Controller. The View knows *how to render*; the Controller knows *what to do when the user acts*. This is Strategy in its purest form.

```java
// View delegates all user actions to whatever controller is installed
interface ControllerInterface {
    void play();
    void stop();
    void prevTrackClicked();
    void nextTrackClicked();
    void setBPM(int bpm);
}
```

A test controller might just record calls for assertion in a unit test. A real controller calls `model.play()`. A remote controller might forward the call over a socket. Same View, different strategies — and you switch them by calling `view.setController(newController)` without touching anything else.

---

### Additional patterns in a full MVC

Real-world MVC frameworks layer in more patterns on top of the core three:

| Pattern | Where in MVC |
|---|---|
| **Factory** (session 7) | Often creates controllers in a web MVC framework |
| **Adapter** (session 9) | Adapts model data to a format the view can display |
| **Decorator** (session 7) | Wraps views with extra behavior: scroll pane, border |
| **Template Method** | Framework provides the request-handling life cycle; subclasses fill in steps |

The compound pattern concept is flexible: MVC is a starting point, not a ceiling.

---

## Part 3 — The patterns we are not covering in depth

The Gang of Four catalog has 23 patterns. You now know 14 of them well. Here are the other nine, with the one question that should make you go and read about each. You do not need to memorize how they work — you need to recognize the moment.

| Pattern | Reach for it when... | You have already seen something close |
|---|---|---|
| **Bridge** | both an abstraction *and* its implementation need to vary independently (remote controls × TV brands) | Strategy, applied to a whole hierarchy |
| **Builder** | constructing an object takes many steps or many optional parts (a holiday planner, an HTTP request) | Factory — but step by step |
| **Chain of Responsibility** | several objects might handle a request and you do not want the sender to know which (email sorting, servlet filters) | a linked list of Commands |
| **Flyweight** | you have a huge number of nearly identical objects and memory is the problem (trees in a landscape, characters in a document) | — |
| **Interpreter** | you need to evaluate sentences of a small language of your own (a rule engine, a query filter) | Composite, with an `interpret()` operation |
| **Mediator** | many objects all talk to each other and the wiring has become a web (devices in a smart home, widgets in a form) | Facade, but two-way |
| **Memento** | you need to save and restore an object's state without exposing its insides (undo, save game) | Command's `undo()`, from the state side |
| **Prototype** | creating a new instance is expensive or complicated, so you copy an existing one | Factory — by cloning |
| **Visitor** | you need to add operations to a Composite structure without changing its classes (nutrition info across a menu tree) | Composite + Iterator |

> **Pause.** Pick one row. Without looking anything up, guess which SOLID principle it leans on most. Then read its two pages in the HFDP appendix and see if you were right.

---

## Exercise

Open the exercise project (this folder) in IntelliJ IDEA. The starter files for both programs are under `src/main/java`.

### Step 1 — Virtual proxy (~15 min)

`Image` is the Subject, `RealImage` the RealSubject, `ImageProxy` the Proxy. A `RealImage` is slow to create because it loads its file in the constructor.

- Implement `ImageProxy.display()`: create the `RealImage` the first time only, then forward the call.
- In IntelliJ, press ▶ next to `main` in `ProxyTestDrive.java`. Expected output:

```
Album opened. Covers in the list:
 - cover-1.png
 - cover-2.png
 - cover-3.png

User clicks the second cover:
   (loading cover-2.png from disk... slow)
Displaying cover-2.png

User clicks the second cover again:
Displaying cover-2.png
```

Three covers are in the album, but only one was ever loaded, and it was loaded once. `ProxyTestDrive` never mentions `RealImage` — it cannot tell a proxy from the real thing.

> **Pause.** Change `ProxyTestDrive` to build the list from `new RealImage(...)` instead. What changes in the output? What did the proxy save?

### Step 2 — A tiny MVC (~20 min)

Five classes: `PlayerModel`, `PlayerView`, `PlayerController`, plus the two interfaces that connect them (`PlayerObserver`, `ControllerInterface`).

- In `PlayerModel`, implement `notifyObservers()` (Observer).
- In `PlayerController`, make each click call the matching model method (the controller is the view's Strategy).
- In IntelliJ, press ▶ next to `main` in `MvcTestDrive.java`. Expected output:

```
[user clicks PLAY]
  View shows: PLAYING - Track A
[user clicks NEXT]
  View shows: PLAYING - Track B
[user clicks STOP]
  View shows: STOPPED - Track B
```

### Step 3 — Trace the flow (pairs, ~10 min)

Using the code you just finished, follow one click of PLAY and write down each call in order: which object calls which method on which object. Label each step with the pattern at work:

- View → Controller: **Strategy** (the view delegates the decision)
- Controller → Model: a plain method call that changes state
- Model → View: **Observer** (the model notifies; it does not know what a view is)
- View → Model: getters (the view *pulls* what it needs to redraw)

Then answer: which classes would you change to add a second view that shows only the track name? Which would you *not* change?

### Step 4 — Identify the proxy type (solo, ~5 min)

For each scenario below, name the proxy type (Remote, Virtual, or Protection):

1. A web browser renders an iframe whose content loads from another server. The main page's JavaScript can't access the iframe's DOM directly — it goes through a `postMessage` relay.
2. A PDF viewer shows the first page immediately but generates the rest on demand, only when you scroll to them.
3. A file system API allows reading files freely but blocks any write if the current user doesn't own the file.

The solution will be handed out after class.

---

## Mini-project #2 (assigned now, due session 14)

Build a small app — a text editor, a drawing tool, or a stock ticker — that intentionally uses at least **four** patterns. Hand in the code plus one page that names, for each pattern, which class plays which role and what would have been harder without it. See the syllabus for grading detail.

---

## Recap

- The **Proxy Pattern** provides a surrogate that controls access to another object.
- **Remote proxy**: marshals calls across a network. **Virtual proxy**: lazy-creates expensive objects. **Protection proxy**: enforces access rights.
- Proxy and RealSubject implement the same interface — clients cannot tell the difference. This is what makes substitution transparent.
- **MVC is a compound pattern**: Observer (model notifies views) + Strategy (controller is swappable) + Composite (view hierarchy).
- The **Controller** sits between View and Model so you can swap behavior without touching the rendering code.
- When you see a wrapper object, ask three questions: Is it adding? Is it translating? Is it guarding? The answer tells you whether you're looking at a Decorator, Adapter, or Proxy.

---

## Glossary

| Term | Meaning |
|---|---|
| Proxy | A surrogate that controls access to another object. |
| Remote Proxy | A local stand-in for an object in a different JVM or address space. |
| Virtual Proxy | Creates an expensive object lazily, only when truly needed. |
| Protection Proxy | Controls access based on the caller's role or rights. |
| Compound Pattern | Two or more patterns combined to solve a recurring general problem. |
| MVC | Model-View-Controller: Observer + Strategy + Composite working together. |
| Subject (in MVC) | The Model — holds state, notifies observers when it changes. |
| Strategy (in MVC) | The Controller — a swappable object the View delegates decisions to. |
| RMI | Java Remote Method Invocation — the plumbing behind Java remote proxies. |

---

## Take it home (optional — for your pattern-spotting journal)

Find a framework or app you use — a web framework, a game engine, or your phone's OS. Identify one place where a proxy is already at work. It might be called a "stub," a "mock," a "handle," or a "lazy reference."

Write two sentences: what is the real object, and what does the proxy do instead of it?
