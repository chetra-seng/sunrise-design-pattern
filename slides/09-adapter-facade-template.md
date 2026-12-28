---
layout: section
---

# 9. Adapter, Facade & Template Method

---
layout: default
---

# Learning Objectives

After this session you should be able to:

<v-click>

- Explain the **Adapter Pattern** with a power plug

</v-click>
<v-click>

- Explain the **Facade Pattern** with the front desk of a hotel

</v-click>
<v-click>

- Explain the **Principle of Least Knowledge**: talk only to your friends

</v-click>
<v-click>

- Write a **Template Method**: a form with empty lines

</v-click>
<v-click>

- Tell a **hook** from an abstract step

</v-click>

---
layout: default
---

# Three Short Stories

| Part | The problem | The answer |
|---|---|---|
| 1 | Two classes don't fit together | **Adapter** |
| 2 | Too many classes to do one simple thing | **Facade** |
| 3 | The same steps, copied again and again | **Template Method** |

---
layout: section
---

# Part 1 — The Adapter Pattern

---
layout: default
---

# The Story — A School App

A school wants to send SMS messages to its students. An SMS company, a **vendor**, gives us a class. **We can't change it.**

```java
public final class ThirdPartySmsClient {
    public int submitTextMessage(String countryCode, String localNumber, String text) { ... }
}
```

<v-click>

The vendor has its own rules:

1. The country code and the number are **two separate values**, without the `+`
2. A text longer than **160 characters** throws an exception
3. It returns a **status**: `200` means "sent"

</v-click>

---
layout: default
---

# What Must Happen for Each Message

| The school says | The vendor needs | What the student gets |
|---|---|---|
| "Send *Class starts at 6pm* to `+855 12345678`" | `"855"`, `"12345678"`, the text | The message |
| "Send this long homework to `+855 98765432`" | `"855"`, `"98765432"`, the text cut at 160 | The first 160 characters |
| "Send a message to `+855 123`" | `"855"`, `"123"`, the text | Nothing. The status is `400`. |

<v-click>

Left: what we **want to say**. Middle: what the vendor **wants to hear**.

</v-click>

---
layout: default
---

# First Attempt — Follow the Vendor's Rules

```java
public class ClassReminder {
    private ThirdPartySmsClient client;

    public void remind(String phone, String course) {
        String message = course + " class starts at 6pm. Bring your laptop.";

        String[] parts     = phone.split(" ", 2);        // "+855 12345678"
        String countryCode = parts[0].substring(1);      // rule 1
        String localNumber = parts[1];
        String text = message.length() > 160 ? message.substring(0, 160) : message;  // rule 2
        int status = client.submitTextMessage(countryCode, localNumber, text);
        if (status != 200) {                             // rule 3
            System.out.println("SMS failed with status " + status);
        }
    }
}
```

<v-click>

We copy it for `HomeworkNotice`. **It works!** The customer is happy. We go home.

</v-click>

---
layout: default
---

# Monday — "We Also Want to Send Exam Results"

We write a third class, and **copy** all the vendor's rules into it again.

<v-click>

Only **one line** in that method is about exams.

</v-click>
<v-click>

`ClassReminder` is about **reminding students**.

Why does it know the number 160?

</v-click>

---
layout: default
---

# Then the Phone Rings Again

**Wednesday:** "The SMS company now allows only **140** characters."

<v-click>

→ Open every class that sends a message, and look for `160`. Forget one, and it crashes on the first long message.

</v-click>

**Friday:** "Next year we'll use a **different** SMS company. It's cheaper."

<v-click>

→ New class, new rules. Write every class again.

</v-click>

---
layout: default
---

# What Went Wrong?

The two sides have different shapes. They don't fit:

<img :src="'/vendor-does-not-fit.png'" style="max-height: 220px; margin: 0 auto; display: block;" />

We can't change the vendor's side. So we changed **our** side, in every class.

**What varies?** The vendor. And that's the part we copied everywhere.

---
layout: default
---

# Pause — Discuss

> `ClassReminder` depends on a concrete class from another company. Which SOLID principle does that break?

---
layout: statement
---

# How can two classes work together, if we can't change one and don't want to change the other?

---
layout: default
---

# You Already Know the Answer — A Power Plug

You take a US laptop to Britain. The plug doesn't fit.

<img :src="'/power-adapter.png'" style="max-height: 250px; margin: 0 auto; display: block;" />

<v-click>

You don't cut the plug. You don't break the wall. You put an **adapter** in between.

The wall didn't change. The laptop didn't change.

</v-click>

---
layout: default
---

# The Same with Classes

<img :src="'/adapter-fits.png'" style="max-height: 330px; margin: 0 auto; display: block;" />

One side has the shape that **we** want. The other side has the **vendor's** shape.

---
layout: two-cols
layoutClass: gap-8
---

# We Need a Duck

Let's practise. Our program works with ducks:

```java
public interface Duck {
    void quack();
    void fly();
}
```

::right::

# We Have a Turkey

It's a bird too, but it says *gobble*:

```java
public interface Turkey {
    void gobble();
    void fly();      // a short distance
}
```

<v-click>

The two have **different shapes**. We need an adapter.

</v-click>

---
layout: default
---

# The Turkey Adapter

```java
public class TurkeyAdapter implements Duck {      // the shape that the program wants
    private Turkey turkey;                        // the thing that we really have

    public TurkeyAdapter(Turkey turkey) { this.turkey = turkey; }

    public void quack() {
        turkey.gobble();                          // translate the call
    }

    public void fly() {
        for (int i = 0; i < 5; i++) {             // five short flights
            turkey.fly();                         // make one duck flight
        }
    }
}
```

<v-click>

It **is a** `Duck` on the outside. It **has a** `Turkey` on the inside.

</v-click>

---
layout: default
---

# Follow One Call

<img :src="'/adapter-explained.png'" style="max-height: 330px; margin: 0 auto; display: block;" />

The program says `quack()`. The adapter says `gobble()`. The turkey prints `Gobble gobble`.

The program never finds out that there's a turkey.

---
layout: default
---

# Same Story, Different Names

| Travelling | The pattern | The turkey | The school |
|---|---|---|---|
| Your laptop | Client | the duck program | `ClassReminder`, `HomeworkNotice` |
| The shape of your plug | Target | `Duck` | `Notifier` |
| The adapter | Adapter | `TurkeyAdapter` | `SmsNotifierAdapter` |
| The British wall outlet | Adaptee | `Turkey` | `ThirdPartySmsClient` |

<v-click>

**Monday:** one small class. **Wednesday:** open the adapter. **Friday:** write a new adapter.

</v-click>

---
layout: default
---

# Pause — Discuss

> You can choose the shape of your own plug! If the school could have any method it likes for sending a message, what would that method look like?

---
layout: default
---

# An Interface That We Own

```java
public interface Notifier {
    void notifyUser(String phoneNumber, String message);
}
```

Nothing about SMS, country codes or 160 characters.

<img :src="'/adapter-in-place.png'" style="max-height: 220px; margin: 0 auto; display: block;" />

---
layout: image
image: /adapter-class-diagram.png
backgroundSize: contain
---

---
layout: section
---

# Exercise
## Refactor the School's SMS Messages

---
layout: default
---

# The School's SMS Messages

Open the **`adapter`** folder in IntelliJ and follow its `README.md`. It starts from our first attempt. **Change the design, not the output.**

**Step 1 (~4 min)** — press ▶ next to `main` in `SchoolApp.java`. Then send `message` instead of `text` in `HomeworkNotice`. What happens? Change it back.

**Step 2 (~15 min)** — README Steps 1 to 4: create `Notifier` and `SmsNotifierAdapter`. The test stays green.

**Step 3 (~6 min)** — README Step 5: a new SMS company. **You may not open `ClassReminder.java` or `HomeworkNotice.java`.**

How many lines did you change in those two classes? It should be **zero**.

---
layout: default
class: text-sm
---

# Review — The Adapter

```java
public class SmsNotifierAdapter implements Notifier {     // OUR shape
    private ThirdPartySmsClient client;                   // THEIR class

    public SmsNotifierAdapter(ThirdPartySmsClient client) { this.client = client; }

    public void notifyUser(String phoneNumber, String message) {
        String[] parts     = phoneNumber.split(" ", 2);
        String countryCode = parts[0].substring(1);
        String localNumber = parts[1];
        String text = message.length() > 160 ? message.substring(0, 160) : message;

        int status = client.submitTextMessage(countryCode, localNumber, text);
        if (status != 200) {
            System.out.println("SMS failed with status " + status);
        }
    }
}
```

The same lines as before, but now **only here**. And `ClassReminder` says `notifier.notifyUser(phone, message)`.

---
layout: default
---

# The Adapter Pattern, Defined

> **The Adapter Pattern** converts the interface of a class into another interface the clients expect. Adapter lets classes work together that couldn't otherwise because of incompatible interfaces.

<v-click>

**Isn't that a decorator?** Both are wrappers. Look at the **shape**:

- A decorator has the **same** shape on both sides. It adds something.
- An adapter has **two different** shapes. It translates.

</v-click>
<v-click>

Our adapter **holds** the other object: an *object adapter*. A *class adapter* inherits from both sides, and Java classes can't have two parents.

</v-click>

---
layout: section
---

# Part 2 — The Facade Pattern

---
layout: default
---

# The Story — Movie Night

You built a cinema at home. Every device has its own class:

<img :src="'/home-theater-classes.png'" style="max-height: 390px; margin: 0 auto; display: block;" />

---
layout: two-cols
layoutClass: gap-6
---

# You Want One Thing

Friends are coming tonight.

You sit down on the sofa, and you want to do **one** thing:

**Watch a movie.**

::right::

<img :src="'/movie-the-hard-way.png'" style="max-height: 330px; margin: 0 auto; display: block;" />

---
layout: default
---

# One Movie, from Sofa to Screen

<img :src="'/home-theater-steps.png'" style="max-height: 370px; margin: 0 auto; display: block;" />

**Six** devices, in the right order. And later, everything off again.

---
layout: default
class: text-sm
---

# First Attempt — Put It Behind a Button

```java
public class WallPanel {
    // six fields: amp, projector, screen, popper, player, lights

    public void movieButtonWasPushed(String movie) {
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
    }
    // stopButtonWasPushed(): seven more steps
}
```

<v-click>

We copy it for a `VoiceAssistant`: "watch Finding Nemo". **It works!** We eat popcorn.

</v-click>

---
layout: default
---

# Then the Phone Rings

**Monday:** "It's too loud. Start at volume 3."

<v-click>

→ One number, two classes. Forget one, and the movie is quiet with the button but loud with your voice.

</v-click>

**Wednesday:** "We bought a new projector. It needs a `warmUp()` first."

<v-click>

→ One new step, in the right place, in both classes.

</v-click>

**Friday:** "Can we have a phone app too?"

<v-click>

→ **Copy** everything a third time: six fields, a constructor, nineteen calls.

</v-click>

---
layout: default
---

# What Went Wrong?

A wall panel should know about **buttons**. A voice assistant should know about **sentences**.

But both know six devices, and all the steps, and the right order.

<v-click>

**What varies?** The devices, and the steps to use them.

**What stays the same?** Somebody wants to watch a movie, or stop the movie.

</v-click>

---
layout: statement
---

# How can we use six devices, and know only one?

---
layout: default
---

# You Already Know the Answer — A Hotel

Behind the doors: a kitchen, a cleaning team, a laundry, a driver...

You want breakfast at eight, and a taxi at nine. Who do you call?

<v-click>

**The front desk.** One call. They know who to ask, and in which order.

</v-click>
<v-click>

- The front desk doesn't **cook**. It only knows who does.
- The hotel gets a new driver? You don't notice.
- The kitchen is still there, if you want to talk to the cook.

</v-click>

---
layout: default
---

# Same Story, Different Names

| The hotel | The pattern | Movie night |
|---|---|---|
| The front desk | Facade | `HomeTheaterFacade` |
| Kitchen, driver, laundry | Subsystem | `Projector`, `Screen`, `Amplifier`, ... |
| The guest | Client | `WallPanel`, `VoiceAssistant` |
| "Breakfast at eight, please" | One simple method | `watchMovie("Finding Nemo")` |

<v-click>

A **facade** is the front of a building: one nice, simple wall, and not all the pipes behind it.

</v-click>

---
layout: default
---

# One Simple Class in Front

<img :src="'/home-theater-facade.png'" style="max-height: 420px; margin: 0 auto; display: block;" />

---
layout: two-cols
layoutClass: gap-6
---

# The Steps, in One Place

```java
public class HomeTheaterFacade {
    // six fields and a constructor

    public void watchMovie(String movie) {
        popper.on();
        popper.pop();
        lights.dim(10);
        screen.down();
        // ... all the steps
        player.play(movie);
    }

    public void endMovie() { ... }
}
```

::right::

# Every Client Is Small

```java
public class WallPanel {
    private HomeTheaterFacade homeTheater;

    public void movieButtonWasPushed(
            String movie) {
        homeTheater.watchMovie(movie);
    }

    public void stopButtonWasPushed() {
        homeTheater.endMovie();
    }
}
```

<v-click>

**Monday, Wednesday:** open the facade, once. **Friday:** a small class, nothing copied.

</v-click>

---
layout: default
---

# The Facade Pattern, Defined

<img :src="'/facade-class-diagram.png'" style="max-height: 250px; margin: 0 auto; display: block;" />

> **The Facade Pattern** provides a unified interface to a set of interfaces in a subsystem. Facade defines a higher-level interface that makes the subsystem easier to use.

It doesn't **lock** anything. You can still call `popper.pop()` yourself.

---
layout: default
---

# Talk Only to Your Friends

<img :src="'/least-knowledge.png'" style="max-height: 120px; margin: 0 auto; display: block;" />

```java
// You go through your friend's pockets.
float temp = station.getThermometer().getTemperature();

// You ask your friend.
float temp = station.getTemperature();
```

<v-click>

**Your friends:** yourself, your parameters, the objects you create, your own fields.

**Not** an object that you got out of another object.

</v-click>

---
layout: default
---

# Three Wrappers — What Are They For?

<img :src="'/who-does-what.png'" style="max-height: 340px; margin: 0 auto; display: block;" />

**Decorator** adds. **Adapter** changes the shape. **Facade** makes it simple.

---
layout: section
---

# Homework
## Refactor the Home Theater

---
layout: default
---

# The Home Theater

Open the **`facade`** folder in IntelliJ and follow its `README.md`. It starts from our first attempt. **Change the design, not the output.**

**Step 1 (~4 min)** — press ▶ next to `main` in `HomeTheaterTestDrive.java`. Then delete `screen.down();` in `VoiceAssistant`. Who has no screen now? Put it back.

**Step 2 (~14 min)** — README Steps 1 to 4: create `HomeTheaterFacade`. The test stays green.

**Step 3 (~7 min)** — README Step 5: write a `PhoneApp`. **It may not contain the name of any device.**

---
layout: section
---

# Part 3 — The Template Method Pattern

---
layout: two-cols
layoutClass: gap-6
---

# The Story — Back to Starbuzz

Starbuzz Coffee calls again.

This time it's not about prices. It's about how to **make** the drinks.

They have a manual for new workers.

**Our job:** one class for coffee, one class for tea.

::right::

<img :src="'/barista-manual.png'" style="max-height: 420px; margin: 0 auto; display: block;" />

---
layout: two-cols
layoutClass: gap-6
---

# First Attempt — Coffee

```java
public class Coffee {
    void prepareRecipe() {
        boilWater();
        brewCoffeeGrinds();
        pourInCup();
        addSugarAndMilk();
    }
    // and the four methods
}
```

::right::

# ...and Tea

```java
public class Tea {
    void prepareRecipe() {
        boilWater();
        steepTeaBag();
        pourInCup();
        addLemon();
    }
    // and the four methods
}
```

<v-click>

**It works!** The coffee is good, and the tea is good. We go home.

</v-click>

---
layout: default
---

# Then the Phone Rings

**Monday:** "Always **warm the cup** before you pour."

<v-click>

→ One small step, in every class. Forget one, and half of the customers get a cold cup.

</v-click>

**Wednesday:** "We want to sell **hot chocolate**."

<v-click>

→ Copy the whole class again, and change two steps. Now every change means three edits.

</v-click>

---
layout: default
---

# Friday — "A New Worker Made a Mess!"

```java
void prepareRecipe() {
    boilWater();
    pourInCup();            // pours first...
    brewCoffeeGrinds();     // ...and brews later
    addSugarAndMilk();
}
```

<v-click>

Java doesn't complain. The customer gets a cup of hot water.

**Nothing protects the order of the steps.**

</v-click>

---
layout: default
---

# What Went Wrong?

<img :src="'/coffee-and-tea.png'" style="max-height: 220px; margin: 0 auto; display: block;" />

Steps 1 and 3 are the same. Steps 2 and 4 have different names, but they're the same **idea**.

<v-click>

**What varies?** How you brew, and what you add.

**What must stay the same?** Everything else, and the **order**.

</v-click>

---
layout: statement
---

# How can each drink choose its own two steps, but not the recipe?

---
layout: default
---

# You've Seen This Idea — The Form

The pizza stores had a form with **one** empty line. Here we need **two**:

1. Boil the water.
2. Make the drink: `__________________` ← *each drink fills this in*
3. Pour it into a cup.
4. Add something: `__________________` ← *each drink fills this in*

<v-click>

Nobody can change the order. It's already printed.

</v-click>

---
layout: default
---

# Two Recipes Become One

<img :src="'/generalize-recipes.png'" style="max-height: 430px; margin: 0 auto; display: block;" />

---
layout: default
---

# Same Story, Different Names

| The form | The pattern | Starbuzz |
|---|---|---|
| The printed form | Abstract class | `CaffeineBeverage` |
| The list of steps | Template method | `prepareRecipe()` |
| A printed line | A normal method | `boilWater()`, `pourInCup()` |
| An empty line | An abstract method | `brew()`, `addCondiments()` |
| A form that somebody filled in | Concrete class | `Tea`, `Coffee` |

---
layout: default
---

# Pause — Discuss

> Nobody may change the order of the steps, not even by mistake. Which word in Java stops a child class from overriding a method?

---
layout: default
---

# The Parent Has the Recipe

```java
public abstract class CaffeineBeverage {

    final void prepareRecipe() {      // the template method; nobody can change it
        boilWater();
        brew();                       // empty line
        pourInCup();
        addCondiments();              // empty line
    }

    abstract void brew();
    abstract void addCondiments();

    void boilWater() { System.out.println("Boiling water"); }
    void pourInCup() { System.out.println("Pouring into cup"); }
}
```

---
layout: default
---

# Each Drink Fills In Its Two Lines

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

<v-click>

- **Monday, warm the cup:** one new line in the parent
- **Wednesday, hot chocolate:** a new class with two methods
- **Friday, the wrong order:** `final`. Java stops the mistake for us

</v-click>

---
layout: image
image: /template-method-structure.png
backgroundSize: contain
---

---
layout: default
---

# Follow One Cup of Tea

<img :src="'/making-tea.png'" style="max-height: 420px; margin: 0 auto; display: block;" />

---
layout: image
image: /template-method-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# The Template Method Pattern, Defined

> **The Template Method Pattern** defines the skeleton of an algorithm in a method, deferring some steps to subclasses. Template Method lets subclasses redefine certain steps of an algorithm without changing the algorithm's structure.

- **Algorithm:** a list of steps
- **Skeleton:** the order of the steps

<v-click>

Factory Method from session 7 is the same form. There, the empty line **creates** something.

</v-click>

---
layout: default
---

# One More Call — "A Black Coffee, Please"

No sugar, no milk. Can a drink skip step 4? Add a **checkbox** to the form. It's already ticked:

```java
final void prepareRecipe() {
    boilWater();
    brew();
    pourInCup();
    if (customerWantsCondiments()) { addCondiments(); }     // look at the checkbox
}
boolean customerWantsCondiments() { return true; }          // the hook: already ticked
```

<v-click>

```java
public class BlackCoffee extends Coffee {
    boolean customerWantsCondiments() { return false; }     // no, thank you
}
```

</v-click>

---
layout: default
---

# Abstract Step or Hook?

| | Abstract step | Hook |
|---|---|---|
| On the form | An empty line | A checkbox that's already ticked |
| The child class | **must** write it | **may** override it |
| Example | `brew()` | `customerWantsCondiments()` |

---
layout: default
---

# Don't Call Us, We'll Call You

<img :src="'/hollywood-principle.png'" style="max-height: 110px; margin: 0 auto; display: block;" />

An actor goes to an audition, goes home, and **waits**. The film company decides who plays, and when.

<v-click>

<img :src="'/high-low-components.png'" style="max-height: 200px; margin: 0 auto; display: block;" />

`Tea` never says "now I'll boil the water". It waits until the parent calls its `brew()`.

</v-click>

---
layout: image
image: /caffeine-beverage-classes.png
backgroundSize: contain
---

---
layout: default
---

# Pause — Discuss

> You've seen this principle before. In session 6, who called `update()`: the screen, or `WeatherData`?

---
layout: section
---

# Homework
## Refactor Tea and Coffee

---
layout: default
---

# Tea and Coffee

Open the **`template-method`** folder in IntelliJ and follow its `README.md`. It starts from our first attempt. **Change the design, not the output.**

**Step 1 (~4 min)** — press ▶ next to `main` in `BeverageTestDrive.java`. Then give only the tea a paper cup. Does anybody tell you about the coffee? Change it back.

**Step 2 (~14 min)** — README Steps 1 to 4: move the recipe up into `CaffeineBeverage`. The test stays green.

**Step 3 (~7 min)** — README Step 5: add `HotChocolate`. **You may not open `CaffeineBeverage.java`.**

How many lines of `CaffeineBeverage` did you change? It should be **zero**.

**Challenge** — README part 6: a black coffee, with a hook.

---
layout: default
class: text-sm
---

# Recap

- **Adapter**: a power plug for classes. It has the shape that your code wants, and it holds the class that you can't change.

- **Facade**: the front desk of a hotel. One simple class in front of many.

- **Decorator adds, Adapter changes the shape, Facade makes it simple.**

- **Principle of Least Knowledge**: talk only to your friends.

- **Template Method**: a form with empty lines. The parent has the steps and their order, and the children fill in the lines.

- An **abstract step** must be filled in. A **hook** may be changed.

- **Hollywood Principle**: don't call us, we'll call you.
