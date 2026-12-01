# Session 9 — Adapter, Facade & Template Method

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Sessions 1–5 (SOLID) are prerequisites — especially OCP and DIP.
- Session 7 (Factory) helps with the Facade section (subsystem hiding).

**By the end you'll be able to:**
- Implement the Adapter Pattern to bridge incompatible interfaces.
- Apply the Facade Pattern to simplify a complex subsystem.
- Explain the Principle of Least Knowledge (Law of Demeter).
- Build a Template Method that locks an algorithm's skeleton while deferring steps.
- Distinguish hooks from abstract steps in template methods.

---

## Part 1 — The Adapter Pattern

### Square peg, round hole

You have existing code that works with a `Duck` interface:

```java
public interface Duck {
    void quack();
    void fly();
}
```

A vendor gives you a `Turkey` class:

```java
public interface Turkey {
    void gobble();
    void fly();
}
```

Your existing code expects a `Duck`. You cannot change your code or the vendor's code. You need to make a `Turkey` act like a `Duck`.

> **Pause.** Think of a real-world adapter — like a power outlet converter. The AC adapter doesn't change the wall socket or your laptop's plug; it sits between them. Which object is the "wall socket," which is the "laptop," and which is the "adapter" in the Turkey example?

---

### Building the Adapter

```java
public class TurkeyAdapter implements Duck {
    Turkey turkey;

    public TurkeyAdapter(Turkey turkey) {
        this.turkey = turkey;
    }

    public void quack() {
        turkey.gobble();     // translate the request
    }

    public void fly() {
        for (int i = 0; i < 5; i++) {
            turkey.fly();    // turkeys fly short distances — five times to match a duck
        }
    }
}
```

Now you can pass a `TurkeyAdapter` anywhere code expects a `Duck`. The adapter translates `quack()` → `gobble()` and adjusts the fly distance.

---

### The Adapter Pattern defined

> **The Adapter Pattern** converts the interface of a class into another interface the clients expect. Adapter lets classes work together that couldn't otherwise because of incompatible interfaces.

![Adapter Pattern class diagram](./assets/adapter-class-diagram.png)

Three roles:

| Role | Turkey example |
|---|---|
| **Target** | `Duck` interface — what the client expects |
| **Adapter** | `TurkeyAdapter` — implements Target, wraps Adaptee |
| **Adaptee** | `Turkey` — the incompatible class being adapted |

> **Pause.** The exercise at the end asks you to wrap a third-party API behind an Adapter you control. Why is that valuable? What happens when the vendor changes their API?

---

### Object vs. class adapters

This chapter uses **object adapters** (composition — the adapter holds a reference to the adaptee). There are also **class adapters** (multiple inheritance — adapter subclasses both Target and Adaptee), but Java doesn't support multiple inheritance, so object adapter is the Java idiom.

---

## Part 2 — The Facade Pattern

### Home theater setup — without a facade

Watching a movie means:

```java
popper.on();
popper.pop();
lights.dim(10);
screen.down();
projector.on();
projector.wideScreenMode();
amp.on();
amp.setStreamingPlayer(player);
amp.setSurroundSound();
amp.setVolume(5);
player.on();
player.play(movie);
```

Every client that wants to watch a movie must know all these steps and all these classes. That's tight coupling to a complex subsystem.

---

### The Facade simplifies it

```java
public class HomeTheaterFacade {
    Amplifier      amp;
    Projector      projector;
    Screen         screen;
    PopcornPopper  popper;
    StreamingPlayer player;
    TheaterLights  lights;

    // constructor receives all subsystem components

    public void watchMovie(String movie) {
        System.out.println("Get ready to watch a movie...");
        popper.on();  popper.pop();
        lights.dim(10);
        screen.down();
        projector.on();  projector.wideScreenMode();
        amp.on();  amp.setStreamingPlayer(player);
        amp.setSurroundSound();  amp.setVolume(5);
        player.on();  player.play(movie);
    }

    public void endMovie() {
        System.out.println("Shutting movie theater down...");
        popper.off();  lights.on();
        screen.up();   projector.off();
        amp.off();     player.stop();  player.off();
    }
}
```

Now the client does:

```java
homeTheater.watchMovie("Raiders of the Lost Ark");
```

![Facade Pattern class diagram](./assets/facade-class-diagram.png)

---

### The Facade Pattern defined

> **The Facade Pattern** provides a unified interface to a set of interfaces in a subsystem. Facade defines a higher-level interface that makes the subsystem easier to use.

Note: Facade doesn't *prevent* advanced clients from reaching into the subsystem — it just provides a simpler default. The subsystem still exists and can be used directly.

---

### The Principle of Least Knowledge (Law of Demeter)

Facade introduces a new design principle:

> **Principle of Least Knowledge**: Talk only to your immediate friends. Don't call methods on objects returned from other objects.

```java
// Bad — calls getThermometer() and then getTemperature() on the result
float temp = station.getThermometer().getTemperature();

// Good — station knows how to ask the thermometer
float temp = station.getTemperature();
```

Guidelines: from any method, invoke only methods that belong to:
- The object itself
- Objects passed as parameters
- Objects the method creates
- Direct components (fields) of the object

This limits the number of classes you are coupled to and makes the system easier to change.

---

## Part 3 — The Template Method Pattern

### Coffee and Tea — duplicated steps

Coffee brewing:
1. Boil water
2. Brew coffee grounds in boiling water
3. Pour in cup
4. Add sugar and milk

Tea brewing:
1. Boil water
2. Steep the tea bag
3. Pour in cup
4. Add lemon

Steps 1 and 3 are identical. The structure is the same — only steps 2 and 4 vary. If you write separate `Coffee` and `Tea` classes without abstracting, you duplicate code that could change.

> **Pause.** Which SOLID principle is violated when you duplicate the "boil water" and "pour in cup" steps in both classes?

---

### Abstracting the recipe

Move the invariant steps up to an abstract base class `CaffeineBeverage`:

```java
public abstract class CaffeineBeverage {

    final void prepareRecipe() {    // template method — do NOT override
        boilWater();
        brew();
        pourInCup();
        addCondiments();
    }

    abstract void brew();           // subclass fills in step 2
    abstract void addCondiments();  // subclass fills in step 4

    void boilWater() {
        System.out.println("Boiling water");
    }

    void pourInCup() {
        System.out.println("Pouring into cup");
    }
}
```

Subclasses:

```java
public class Tea extends CaffeineBeverage {
    void brew()          { System.out.println("Steeping the tea"); }
    void addCondiments() { System.out.println("Adding lemon"); }
}

public class Coffee extends CaffeineBeverage {
    void brew()          { System.out.println("Dripping coffee through filter"); }
    void addCondiments() { System.out.println("Adding sugar and milk"); }
}
```

![Template Method structure](./assets/template-method-structure.png)

---

### The Template Method Pattern defined

> **The Template Method Pattern** defines the skeleton of an algorithm in a method, deferring some steps to subclasses. Template Method lets subclasses redefine certain steps of an algorithm without changing the algorithm's structure.

![Template Method class diagram](./assets/template-method-class-diagram.png)

The `final` keyword on `prepareRecipe()` is important: subclasses cannot change the algorithm's order of steps, only the implementations of specific steps.

---

### Hooks

A **hook** is a method declared in the abstract class with a default (usually empty) implementation. Subclasses may override it but don't have to:

```java
final void prepareRecipe() {
    boilWater();
    brew();
    pourInCup();
    if (customerWantsCondiments()) {  // hook controls whether step runs
        addCondiments();
    }
}

boolean customerWantsCondiments() {
    return true;  // default: add condiments
}
```

A `TeaWithHook` subclass can override `customerWantsCondiments()` to prompt the user. A subclass that doesn't care just inherits the default.

---

### Hollywood Principle

Template Method illustrates another OO principle:

> **Hollywood Principle**: Don't call us, we'll call you.

The high-level component (`CaffeineBeverage`) calls the low-level components (`Tea`, `Coffee`) — not the other way around. Low-level components never initiate calls to the superclass. This prevents "dependency rot" where everything depends on everything else.

---

## Exercise

Open this exercise project in IntelliJ IDEA. There are four small programs in the project; each has its own test drive.

### 1. Adapter — Turkey as a Duck (~10 min)

- `Duck.java`, `Turkey.java`, and `WildTurkey.java` are provided.
- `TurkeyAdapter.java` has `// TODO:` comments. Implement `quack()` and `fly()`.
- Press ▶ next to `main` in `DuckTestDrive.java` in IntelliJ. The adapter should gobble once and fly five short hops.

### 2. Adapter — wrap a third-party API (~20 min)

This is the adapter you will write most often in real work. `ThirdPartySmsClient` stands in for a vendor library: you cannot change it, and its method (`submitTextMessage(countryCode, localNumber, text)`) does not look like anything in your application. Your application wants to talk to `Notifier`, an interface **you** own.

- Implement `SmsNotifierAdapter.notifyUser(...)` following the `// TODO:` steps: split the phone number, cut long messages to 160 characters, call the vendor, check the status.
- Press ▶ next to `main` in `NotifierTestDrive.java` in IntelliJ. Expected output (the second line is cut at 160 `x` characters):

```
[vendor SMS] +855 12345678 : Design Patterns class starts at 6pm. Bring your laptop.
[vendor SMS] +855 98765432 : xxxxxxxx...
```

> **Pause.** Next year the school switches SMS vendors. Which files change? Which files do not even need to be recompiled?

### 3. Facade — home theater (~10 min)

- The six subsystem classes are finished. `HomeTheaterFacade.java` has two methods with `// TODO:` lists.
- Press ▶ next to `main` in `HomeTheaterTestDrive.java` in IntelliJ. `watchMovie` should print twelve subsystem lines after "Get ready to watch a movie...", and `endMovie` seven after "Shutting movie theater down...".

### 4. Template Method — Coffee and Tea (~10 min)

- `CaffeineBeverage.java` has the template method and abstract steps. Read it.
- `Tea.java` and `Coffee.java` are stubbed. Fill in `brew()` and `addCondiments()`.
- Press ▶ next to `main` in `BeverageTestDrive.java` in IntelliJ. Expected output:

```
Making tea...
Boiling water
Steeping the tea
Pouring into cup
Adding lemon

Making coffee...
Boiling water
Dripping coffee through filter
Pouring into cup
Adding sugar and milk
```

The solution for all four exercises is handed out after class.

---

## Recap

- **Adapter** converts the interface of one class into the interface a client expects. It wraps an existing object and translates calls.
- Object adapter (composition) vs class adapter (multiple inheritance, Java-only with interfaces): prefer the object adapter.
- **Facade** provides a simplified interface to a complex subsystem. It doesn't add behavior — it reduces interface complexity.
- Facade vs Adapter: Adapter makes two incompatible interfaces compatible. Facade makes a complex system simple. Both wrap, different intent.
- **Template Method** defines the skeleton of an algorithm in a method, deferring some steps to subclasses. Subclasses fill in the blanks without changing the algorithm's structure.
- **Hollywood Principle**: "Don't call us, we'll call you." The high-level component calls the low-level one — not the reverse. Prevents dependency rot.

---

## Glossary

| Term | Meaning |
|---|---|
| Adapter Pattern | Wraps an object to translate its interface into one the client expects. |
| Target | The interface the client expects to work with. |
| Adaptee | The existing class with the incompatible interface. |
| Object Adapter | Adapter wraps the Adaptee via composition. |
| Facade Pattern | Provides a simplified interface to a complex subsystem. |
| Facade | The single class the client talks to; hides subsystem complexity. |
| Template Method Pattern | Defines the algorithm skeleton in a method; subclasses fill in abstract steps. |
| Primitive Operation | An abstract step in a Template Method that subclasses must implement. |
| Hook | An optional method in a Template Method with a default no-op; subclasses may override. |
| Hollywood Principle | "Don't call us, we'll call you." High-level components call low-level ones, not the reverse. |

---

## Take it home

> Think of a library or SDK you've used that felt confusing to use directly (e.g., a low-level networking API, a database driver, a PDF library). Could a Facade simplify it? Sketch in two sentences: what the Facade's one method would be, and which three or four subsystem calls it would hide.
