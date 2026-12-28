# 9. Adapter, Facade & Template Method

*A guided lesson. Read it start to finish; work the code as you go; stop at the **Pause** prompts and actually answer them before reading on.*

**Before you start**
- Complete session 8. This lesson works the same way: first a story, then the problem, then the pattern.
- Remember two ideas: **Open-Closed** from session 3 (add new code, don't edit old code) and the **form with one empty line** from session 7 (Factory Method).

**By the end you'll be able to:**
- Explain the Adapter Pattern with a power plug, and wrap a class that you can't change.
- Explain the Facade Pattern with the front desk of a hotel.
- Explain the Principle of Least Knowledge: *talk only to your friends*.
- Write a Template Method: the parent has the steps, and the children fill in the empty lines.
- Tell a hook from an abstract step.

This lesson has three short stories:

| Part | The problem | The answer |
|---|---|---|
| 1 | Two classes don't fit together | Adapter |
| 2 | Too many classes to do one simple thing | Facade |
| 3 | The same steps, copied again and again | Template Method |

---

## Part 1 — The Adapter Pattern

### The story: a school app

A school asks us to write an app. It sends SMS messages to the students: "Class starts at 6pm", "Here is your homework".

We can't send an SMS ourselves. So the school pays an SMS company, a **vendor**, and the vendor gives us a class:

```java
// We can't change this class. It comes from the vendor.
public final class ThirdPartySmsClient {
    public int submitTextMessage(String countryCode, String localNumber, String text) { ... }
}
```

The class works, but it has its own rules:

1. The country code and the rest of the number are **two separate values**, without the `+`.
2. A text longer than **160 characters** throws an exception.
3. It returns a **status**. `200` means "sent". Anything else means "failed".

### What must happen for each message

The school doesn't think about country codes. It thinks like this:

| The school says | The vendor needs | What the student gets |
|---|---|---|
| "Send *Class starts at 6pm* to `+855 12345678`" | `"855"`, `"12345678"`, the text | The message |
| "Send this long homework to `+855 98765432`" | `"855"`, `"98765432"`, the text cut at 160 | The first 160 characters |
| "Send a message to `+855 123`" | `"855"`, `"123"`, the text | Nothing. The status is `400`. |

The left column is what we **want to say**. The middle column is what the vendor **wants to hear**.

### First attempt: follow the vendor's rules

The class that sends reminders does everything that the vendor asks for:

```java
public class ClassReminder {
    private ThirdPartySmsClient client;

    public ClassReminder(ThirdPartySmsClient client) {
        this.client = client;
    }

    public void remind(String phone, String course) {
        String message = course + " class starts at 6pm. Bring your laptop.";

        String[] parts     = phone.split(" ", 2);        // "+855 12345678"
        String countryCode = parts[0].substring(1);      // rule 1
        String localNumber = parts[1];

        String text = message.length() > 160 ? message.substring(0, 160) : message;   // rule 2

        int status = client.submitTextMessage(countryCode, localNumber, text);
        if (status != 200) {                             // rule 3
            System.out.println("SMS failed with status " + status);
        }
    }
}
```

Then we need a second class, `HomeworkNotice`. We copy the code and change the first line.

**This works.** The students get their messages. The customer is happy, and we go home.

### Then the phone rings

**Monday. "We also want to send exam results."** We write a third class, and we **copy** all of the vendor's rules into it again. Only one line in that method is about exams.

**Wednesday. "The SMS company now allows only 140 characters."** We open every class that sends a message, and look for `160`. If we forget one, that class crashes on the first long message.

**Friday. "Next year we'll use a different SMS company. It's cheaper."** The new vendor has a different class, with different rules. Every class that sends a message must be written again.

| Day | Request | What goes wrong | Symptom (session 1) |
|---|---|---|---|
| Monday | Send one more kind of message | Can't reuse the sending, so we copy it | Immobility |
| Wednesday | The vendor changes a rule | Edit every class; forget one, and it crashes | Fragility |
| Friday | A different vendor | Write every class again | Rigidity |

### What went wrong

The code did work. The problem is what our classes **know**. `ClassReminder` is about *reminding students*. Why does it know the number 160?

The two sides have different shapes. They don't fit:

![Your existing system and the vendor class have different shapes](./assets/vendor-does-not-fit.png)

We can't change the vendor's side. So we changed **our** side to fit the vendor, in every class. Ask the session 1 question, *"what varies?"* Here it's **the vendor**. And that's exactly the part we copied everywhere.

> **Pause.** `ClassReminder` depends on a concrete class from another company. Which SOLID principle does that break?

So we need something that sounds impossible: **two classes must work together, and we can't change the vendor, and we don't want to change our classes for every vendor.** How?

---

### An idea from travelling

You already know something that works this way. You take a laptop from the United States to Britain. You want to charge it, and the plug doesn't fit:

![A British wall outlet, an AC power adapter, and a US plug](./assets/power-adapter.png)

What do you do? You don't cut the plug off your laptop. You don't break the wall. You buy a small **adapter** and put it in between. One side fits the wall, and the other side fits your plug.

The wall didn't change. The laptop didn't change. And neither of them knows that there's an adapter.

We can do the same with classes:

![The adapter fits your system on one side and the vendor class on the other side](./assets/adapter-fits.png)

### First try: a turkey that looks like a duck

Let's practise on something small. Remember the ducks from session 1? We have a program that works with ducks:

```java
public interface Duck {
    void quack();
    void fly();
}
```

Today we have no ducks left. We only have a turkey. It's a bird too, but it has a different shape: it doesn't quack, it **gobbles**. And it can fly only a short distance.

```java
public interface Turkey {
    void gobble();
    void fly();
}
```

So we write an adapter. On the outside it **is a** `Duck`. On the inside it **has a** `Turkey`:

```java
public class TurkeyAdapter implements Duck {      // the shape that the program wants
    private Turkey turkey;                        // the thing that we really have

    public TurkeyAdapter(Turkey turkey) {
        this.turkey = turkey;
    }

    public void quack() {
        turkey.gobble();                          // translate the call
    }

    public void fly() {
        for (int i = 0; i < 5; i++) {             // a turkey flies a short distance,
            turkey.fly();                         // so five times makes one duck flight
        }
    }
}
```

Now the turkey can go anywhere a duck can go:

```java
Duck duck = new TurkeyAdapter(new WildTurkey());
duck.quack();       // Gobble gobble
```

### Follow one call

Here is everything that happens when the program calls `duck.quack()`:

1. The program has a `Duck`. It calls `quack()`.
2. The `Duck` is really a `TurkeyAdapter`. Its `quack()` calls `turkey.gobble()`.
3. The turkey prints `Gobble gobble`.

The program never finds out that there's a turkey. And the turkey never finds out that somebody wanted a duck. The book shows it with the plugs:

![The client calls request() on the adapter; the adapter calls translatedRequest() on the adaptee](./assets/adapter-explained.png)

### Back to the school

It's the same story with different names:

| Travelling | The pattern | The turkey | The school |
|---|---|---|---|
| Your laptop | Client | the duck program | `ClassReminder`, `HomeworkNotice` |
| The shape of your plug | Target | `Duck` | `Notifier` |
| The adapter | Adapter | `TurkeyAdapter` | `SmsNotifierAdapter` |
| The British wall outlet | Adaptee | `Turkey` | `ThirdPartySmsClient` |

And the three phone calls?

- **Monday, exam results:** write one small class. It asks the adapter to send the message. Nothing is copied.
- **Wednesday, 140 characters:** open the adapter, and nothing else.
- **Friday, a new vendor:** write a new adapter. The classes that send messages don't change.

> **Pause.** You can choose the shape of your own plug! If the school could have any method it likes for sending a message, what would that method look like? Write it down before you read on.

---

### The solution — an interface that we own

The answer to the Pause: as simple as possible. Only the two things that the school cares about, a phone number and a message:

```java
public interface Notifier {
    void notifyUser(String phoneNumber, String message);
}
```

This interface belongs to **us**. It says nothing about SMS, country codes or 160 characters. Now look how small `ClassReminder` gets:

```java
public class ClassReminder {
    private Notifier notifier;

    public ClassReminder(Notifier notifier) {
        this.notifier = notifier;
    }

    public void remind(String phone, String course) {
        String message = course + " class starts at 6pm. Bring your laptop.";
        notifier.notifyUser(phone, message);
    }
}
```

All the vendor's rules go into one class, the adapter. On the outside it **is a** `Notifier`. On the inside it **has a** `ThirdPartySmsClient`. That's the class you'll write in the exercise.

![Your existing system: no code changes. The adapter: new code. The vendor class: no code changes](./assets/adapter-in-place.png)

### The pattern defined

Here is the general picture, for any program. Find the two rules: the dotted arrow up is **is a**, and the arrow to the right is **has a**.

![The client uses the Target interface; the Adapter implements it and holds the Adaptee](./assets/adapter-class-diagram.png)

> **The Adapter Pattern** converts the interface of a class into another interface the clients expect. Adapter lets classes work together that couldn't otherwise because of incompatible interfaces.

> **Note:** Our adapter **holds** the other object. That's called an *object adapter*. The book also shows a *class adapter*, which inherits from both sides. Java classes can't have two parents, so in Java you'll almost always use an object adapter.

### Isn't that a decorator?

In session 7, `Mocha` was also a wrapper: it was a `Beverage`, and it had a `Beverage`. The difference is the **shape**:

- A decorator has **the same** shape on both sides. It adds something.
- An adapter has **two different** shapes. It translates.

---

## Exercise — Refactor the school's SMS messages

Unzip `session-09-adapter-facade-template.zip`. In IntelliJ, choose **File → Open…** and open the **`adapter`** folder. Follow the `README.md` inside it; this is a summary.

The program starts at our **first attempt**: the vendor's rules are copied into `ClassReminder` and `HomeworkNotice`. It works. Your job is to refactor it to the Adapter Pattern **without changing what it prints**. A test, `OutputTest`, checks that for you.

### Step 1 — see the problem (~4 min)

Press ▶ next to `main` in `SchoolApp.java` (the second line is shortened here; the program cuts it at 160 characters):

```
[vendor SMS] +855 12345678 : Design Patterns class starts at 6pm. Bring your laptop.
[vendor SMS] +855 98765432 : Homework: Read chapter 7 and chapter 8 of the book, ...
SMS failed with status 400
```

Then send the long `message` instead of the cut `text` in `HomeworkNotice`, and run it again. The program crashes: one class forgot one of the vendor's rules. Change it back.

### Step 2 — refactor (~15 min)

README Steps 1 to 4. Create `Notifier`, the interface **you** own. Then create `SmsNotifierAdapter`, which does all the vendor's work. Then change `ClassReminder` and `HomeworkNotice`, one at a time. Run the test after every step. The output must stay the same.

### Step 3 — prove it was worth it (~6 min)

README Step 5: Friday's phone call. The school finds a cheaper SMS company with different rules. Write `QuickTextAdapter`, with one rule: **you may not open `ClassReminder.java` or `HomeworkNotice.java`**.

Count the lines you changed in those two classes to support the new vendor. It should be **zero**.

---

## Part 2 — The Facade Pattern

### The story: movie night

You love movies, so you build a cinema at home. A projector, a big screen, an amplifier for the sound, a streaming player, lights that go dark, and even a machine that makes popcorn. Each device has its own class:

![The classes of the home theater: Amplifier, Tuner, StreamingPlayer, Projector, Screen, PopcornPopper, TheaterLights](./assets/home-theater-classes.png)

(The `Tuner` is for the radio. We don't need it today.)

Friends are coming tonight. You sit down on the sofa, and you want to do **one** thing: watch a movie.

![A man on a sofa in front of a TV, with his hand on his head](./assets/movie-the-hard-way.png)

### One movie, from sofa to screen

Here is what must *happen* first. The book wrote it down:

![The steps to watch a movie, with the book's notes: six different classes involved](./assets/home-theater-steps.png)

You wanted **one** thing. You got a dozen steps, on six devices, in the right order. And when the movie is over, you must turn everything off again.

### First attempt: put all the steps behind a button

Nobody wants to do that by hand. So we put a panel on the wall, with one button. The button does all the steps:

```java
public class WallPanel {
    // six fields: amp, projector, screen, popper, player, lights
    // and a constructor that takes all six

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

    public void stopButtonWasPushed() {
        // seven more steps, to turn everything off
    }
}
```

Later we also want to say "watch Finding Nemo" from the sofa. So we write a `VoiceAssistant`, and copy the same steps into it.

**This works.** The panel starts the movie, and so does your voice. Everybody is happy, and we eat popcorn.

### Then the phone rings

**Monday. "The movie is too loud. Start at volume 3."** It's one number, but it's in two classes. We change it in `WallPanel`. If we forget `VoiceAssistant`, the movie is quiet when you push the button, and loud when you use your voice.

**Wednesday. "We bought a new projector. It needs a `warmUp()` first."** One new step, in the right place, in both classes.

**Friday. "Can we have a phone app too?"** We **copy** all the steps a third time: six fields, a constructor, and nineteen calls. And from now on, every change means three edits.

| Day | Request | What goes wrong | Symptom (session 1) |
|---|---|---|---|
| Monday | Change one number | Edit two classes; forget one, and they do different things | Fragility |
| Wednesday | A new step | Edit two classes, in the right place | Rigidity |
| Friday | One more way to start a movie | Can't reuse the steps, so we copy them | Immobility |

### What went wrong

The code did work. The problem is **how much everybody knows**. A panel on the wall should know about *buttons*. A voice assistant should know about *sentences*. But both of them know six devices, and all of the steps, and the right order.

*What varies?* The devices, and the steps to use them. What stays the same? Somebody wants to **watch a movie**, or **stop the movie**.

So the question is: **how can we use six devices, and know only one?**

---

### An idea from a hotel

Think of a big hotel. Behind the doors there's a kitchen, a cleaning team, a laundry, a driver and a security team. You want breakfast in your room at eight, and a taxi at nine.

You don't call the kitchen. You don't look for the driver. You call **the front desk**: "Breakfast at eight and a taxi at nine, please." The front desk knows who to call, and in which order.

Three things to notice:

- The front desk doesn't **cook**. It only knows who does.
- When the hotel gets a new driver, you don't notice. You still call the same number.
- The kitchen is still there. If you want to talk to the cook, you can.

### Back to movie night

It's the same story with different names:

| The hotel | The pattern | Movie night |
|---|---|---|
| The front desk | Facade | `HomeTheaterFacade` |
| Kitchen, driver, laundry | Subsystem | `Projector`, `Screen`, `Amplifier`, ... |
| The guest | Client | `WallPanel`, `VoiceAssistant` |
| "Breakfast at eight, please" | One simple method | `watchMovie("Finding Nemo")` |

A *facade* is the front of a building. You see one nice, simple wall, and not all the rooms and pipes behind it. A *subsystem* is a group of classes that work together.

> **Pause.** Compare this with the order slip from session 8. The waitress doesn't know what's on the slip. Does the front desk know what you want? What is the front desk's real job?

---

### The solution — one simple class in front

![HomeTheaterFacade in front of the devices](./assets/home-theater-facade.png)

**1. The facade knows the devices and the steps, so nobody else has to.**

```java
public class HomeTheaterFacade {
    private Amplifier       amp;
    private Projector       projector;
    private Screen          screen;
    private PopcornPopper   popper;
    private StreamingPlayer player;
    private TheaterLights   lights;

    // the constructor receives all six devices

    public void watchMovie(String movie) {
        System.out.println("Get ready to watch a movie...");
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

    public void endMovie() {
        // turns everything off, in the right order
    }
}
```

**2. Every client calls one method.**

```java
public class WallPanel {
    private HomeTheaterFacade homeTheater;

    public WallPanel(HomeTheaterFacade homeTheater) {
        this.homeTheater = homeTheater;
    }

    public void movieButtonWasPushed(String movie) {
        homeTheater.watchMovie(movie);
    }

    public void stopButtonWasPushed() {
        homeTheater.endMovie();
    }
}
```

And the three phone calls?

- **Monday, the volume, and Wednesday, the projector:** open `HomeTheaterFacade`, once.
- **Friday, the phone app:** a small class with one-line methods. Nothing is copied.

The steps didn't disappear. We put them **in one place**. You saw the same idea in session 7, when we put all the `new` lines in one factory.

### The pattern defined

![A client talks to a Facade, which stands in front of many connected subsystem classes](./assets/facade-class-diagram.png)

> **The Facade Pattern** provides a unified interface to a set of interfaces in a subsystem. Facade defines a higher-level interface that makes the subsystem easier to use.

A facade doesn't **lock** anything. If you only want popcorn, you can still call `popper.pop()` yourself.

---

### Talk only to your friends

A facade helps us with a new design principle:

![Design Principle. Principle of Least Knowledge: talk only to your immediate friends](./assets/least-knowledge.png)

Here is an example. You want to know the temperature. The weather station has a thermometer:

```java
// You go through your friend's pockets.
float temp = station.getThermometer().getTemperature();

// You ask your friend.
float temp = station.getTemperature();
```

In the first line you know **two** classes: the station, and the thermometer inside it. If the station gets a different thermometer, *your* code can break. In the second line you know only one.

Who are your friends? In any method, you can call methods of:

- the object itself
- the objects that came in as parameters
- the objects that you created in this method
- the objects in your own fields

But not of an object that you got **out of another object**. This principle has a second name, the *Law of Demeter*. It isn't really a law. It's good advice, and sometimes there's a reason not to follow it.

Now look at `WallPanel` again. Before, it had six friends. Now it has one.

### Three wrappers

You know three patterns now that put a class in front of another one. Look at what they are **for**:

![Decorator: doesn't alter the interface, but adds responsibility. Adapter: converts one interface to another. Facade: makes an interface simpler](./assets/who-does-what.png)

| Pattern | Its intent | Example |
|---|---|---|
| Decorator | **Add** something; the shape stays the same | `Mocha` around a coffee |
| Adapter | **Change** the shape | `TurkeyAdapter` |
| Facade | Make it **simple** | `HomeTheaterFacade` |

---

## Exercise — Refactor the home theater (homework, ~25 min)

In IntelliJ, choose **File → Open…** and open the **`facade`** folder. Follow the `README.md` inside it; this is a summary.

The program starts at our **first attempt**: `WallPanel` and `VoiceAssistant` repeat the same steps for six devices. `OutputTest` checks that the output stays the same.

### Step 1 — see the problem (~4 min)

Press ▶ next to `main` in `HomeTheaterTestDrive.java`. You see two movies: one from the wall panel, and one from the voice assistant. Then delete `screen.down();` in `VoiceAssistant` and run it again. The panel still works, but when you use your voice there's no screen. Put it back.

### Step 2 — refactor (~14 min)

README Steps 1 to 4. Create `HomeTheaterFacade` and give it `watchMovie(...)` and `endMovie()`. Then make `WallPanel` and `VoiceAssistant` simple, one at a time. Run the test after every step.

### Step 3 — prove it was worth it (~7 min)

README Step 5: Friday's phone call. Write a `PhoneApp`, with one rule: **it may not contain the name of any device**.

---

## Part 3 — The Template Method Pattern

### The story: back to Starbuzz

Starbuzz Coffee from session 7 calls again. This time it's not about prices. It's about how to **make** the drinks. They have a training manual for new workers:

![The Starbuzz training manual, with a coffee recipe and a tea recipe of four steps each](./assets/barista-manual.png)

Our job: write a class for coffee and a class for tea that follow the manual.

### Two drinks, step by step

| Step | Coffee | Tea |
|---|---|---|
| 1 | Boil some water | Boil some water |
| 2 | Brew the coffee in the water | Steep the tea bag in the water |
| 3 | Pour it into a cup | Pour it into a cup |
| 4 | Add sugar and milk | Add lemon |

(To *steep* means to leave the tea bag in hot water.)

### First attempt: one class for each recipe

```java
public class Coffee {
    void prepareRecipe() {
        boilWater();
        brewCoffeeGrinds();
        pourInCup();
        addSugarAndMilk();
    }

    void boilWater()        { System.out.println("Boiling water"); }
    void brewCoffeeGrinds() { System.out.println("Dripping coffee through filter"); }
    void pourInCup()        { System.out.println("Pouring into cup"); }
    void addSugarAndMilk()  { System.out.println("Adding sugar and milk"); }
}
```

For the tea we copy the class and change two steps:

```java
public class Tea {
    void prepareRecipe() {
        boilWater();
        steepTeaBag();
        pourInCup();
        addLemon();
    }

    void boilWater()   { System.out.println("Boiling water"); }
    void steepTeaBag() { System.out.println("Steeping the tea"); }
    void pourInCup()   { System.out.println("Pouring into cup"); }
    void addLemon()    { System.out.println("Adding lemon"); }
}
```

**This works.** The coffee is good, and the tea is good. The customer is happy, and we go home.

### Then the phone rings

**Monday. "Always warm the cup before you pour."** One small step, but we must add it to `Coffee` **and** to `Tea`. If we forget one, half of the customers get a cold cup.

**Wednesday. "We want to sell hot chocolate."** We copy the whole class again and change two steps. Now every change means three edits.

**Friday. "A new worker made a mess!"** Somebody changed the coffee recipe:

```java
void prepareRecipe() {
    boilWater();
    pourInCup();            // pours first...
    brewCoffeeGrinds();     // ...and brews later
    addSugarAndMilk();
}
```

Java doesn't complain. The customer gets a cup of hot water.

| Day | Request | What goes wrong | Symptom (session 1) |
|---|---|---|---|
| Monday | One new step for all drinks | Edit every class; forget one, and it's wrong | Rigidity |
| Wednesday | A new drink | Can't reuse the recipe, so we copy it | Immobility |
| Friday | Nobody may change the order | Nothing protects the order of the steps | Fragility |

### What went wrong

The code did work. But put the two recipes next to each other:

![The two recipes: the first and third steps are the same, the second and fourth are different](./assets/coffee-and-tea.png)

Steps 1 and 3 are exactly the same. Steps 2 and 4 have different names, but they're the same *idea*: "make the drink" and "add something to it". And the **order** is the same too.

*What varies?* How you brew, and what you add. What must stay the same? Everything else, and the order.

So the question is: **how can each drink choose its own two steps, but not the recipe?**

---

### An idea you've already seen

Do you remember the pizza stores in session 7? The head office had a **form**. Everything was already printed on it, except one line, and each city filled in that line. Here we need the same form, with **two** empty lines:

> 1. Boil the water.
> 2. Make the drink: `__________________`  ← *each drink fills this in*
> 3. Pour it into a cup.
> 4. Add something: `__________________`  ← *each drink fills this in*

The coffee fills in two lines, and the tea fills in two lines. Nobody can change the order, because it's already printed.

The book shows how the two recipes become one:

![Tea and coffee are generalized into one Caffeine Beverage recipe, which relies on the subclasses for steps 2 and 4](./assets/generalize-recipes.png)

It's the same story with different names:

| The form | The pattern | Starbuzz |
|---|---|---|
| The printed form | Abstract class | `CaffeineBeverage` |
| The list of steps | Template method | `prepareRecipe()` |
| A printed line | A normal method | `boilWater()`, `pourInCup()` |
| An empty line | An abstract method | `brew()`, `addCondiments()` |
| A form that somebody filled in | Concrete class | `Tea`, `Coffee` |

A *template* is a form that you fill in. That's where the name comes from.

> **Pause.** Nobody may change the order of the steps, not even by mistake. Which word in Java stops a child class from overriding a method?

---

### The solution — the parent has the recipe

**1. The parent has the steps, and two empty lines.** The answer to the Pause is `final`:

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

**2. Each drink fills in its two lines.**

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

Here are the parts of the parent class. The grey steps are done by the parent, and the white steps are the empty lines:

![CaffeineBeverage: prepareRecipe() is the template method; boilWater() and pourInCup() are handled by this class, brew() and addCondiments() by the subclass](./assets/template-method-structure.png)

### Follow one cup of tea

Here is everything that happens after `myTea.prepareRecipe()`. Watch how the parent and the child take turns:

![Making tea in six steps: prepareRecipe() controls the steps; boilWater() and pourInCup() happen in CaffeineBeverage, brew() and addCondiments() in Tea](./assets/making-tea.png)

And the three phone calls?

- **Monday, warm the cup:** one new line in `CaffeineBeverage`. All drinks get it.
- **Wednesday, hot chocolate:** a new class with only two methods.
- **Friday, the wrong order:** `prepareRecipe()` is `final`. Java stops the mistake for us.

### The pattern defined

![AbstractClass has the templateMethod() and abstract primitive operations; ConcreteClass implements them](./assets/template-method-class-diagram.png)

Now the formal definition should be easy to read. An *algorithm* is a list of steps, and its *skeleton* is the order of the steps:

> **The Template Method Pattern** defines the skeleton of an algorithm in a method, deferring some steps to subclasses. Template Method lets subclasses redefine certain steps of an algorithm without changing the algorithm's structure.

And Factory Method from session 7? It's the same form. There, the empty line **creates** something.

---

### One more phone call: a hook

**"I'd like a black coffee, please. No sugar, no milk."** Our recipe always adds something in step 4. Can a drink skip that step?

We could add a checkbox to the form. It's already ticked. Most drinks leave it alone, and only a drink that doesn't want step 4 changes it:

```java
final void prepareRecipe() {
    boilWater();
    brew();
    pourInCup();
    if (customerWantsCondiments()) {      // look at the checkbox
        addCondiments();
    }
}

boolean customerWantsCondiments() {       // the hook
    return true;                          // already ticked
}
```

```java
public class BlackCoffee extends Coffee {
    boolean customerWantsCondiments() {
        return false;                     // no, thank you
    }
}
```

A method like this is called a **hook**. The parent gives a normal answer, and a child **may** change it.

| | Abstract step | Hook |
|---|---|---|
| On the form | An empty line | A checkbox that's already ticked |
| The child class | **must** write it | **may** override it |
| Example | `brew()` | `customerWantsCondiments()` |

### Don't call us, we'll call you

Who is the boss in our design? Not `Tea`. Tea never says "now I'll boil the water". It waits until the parent calls its `brew()`. The book has a name for this:

![The Hollywood Principle: Don't call us, we'll call you](./assets/hollywood-principle.png)

An actor goes to an audition in Hollywood. At the end they say: "Don't call us, we'll call you." The actor goes home and waits. The film company decides **who** plays and **when**.

![A high-level component controls when and how; the low-level components never call it directly](./assets/high-low-components.png)

In our class diagram, `CaffeineBeverage` is the film company, and `Tea` and `Coffee` are the actors:

![CaffeineBeverage controls the recipe and calls Coffee and Tea only when it needs them](./assets/caffeine-beverage-classes.png)

This keeps a program easy to read. The important class makes the decisions, and the small classes only help. If everybody calls everybody, nobody understands the program any more.

> **Pause.** You've seen this principle before. In session 6, who called `update()`: the screen, or `WeatherData`?

---

## Exercise — Refactor tea and coffee (homework, ~25 min)

In IntelliJ, choose **File → Open…** and open the **`template-method`** folder. Follow the `README.md` inside it; this is a summary.

The program starts at our **first attempt**: two separate classes that each know the whole recipe. `OutputTest` checks that the output stays the same.

### Step 1 — see the problem (~4 min)

Press ▶ next to `main` in `BeverageTestDrive.java`:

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

Then change `Pouring into cup` in `Tea` to `Pouring into a paper cup`. The coffee still uses the old cup, and nobody tells you. Change it back.

### Step 2 — refactor (~14 min)

README Steps 1 to 4. Create `CaffeineBeverage` and move the steps into it that are the same. Give the other steps the same names in both drinks. Then move the recipe up, and make it `final`. Run the test after every step.

### Step 3 — prove it was worth it (~7 min)

README Step 5: Wednesday's phone call. Add `HotChocolate`, with one rule: **you may not open `CaffeineBeverage.java`**.

Count the lines you changed in `CaffeineBeverage` to add the new drink. It should be **zero**.

### Step 4 — challenge: black coffee

README part 6. Add the hook, and write `BlackCoffee`.

The solutions for all three projects will be handed out after class.

---

## Recap

- **The Adapter Pattern** is a power plug for classes. On one side it has the shape that your code wants, and on the other side it holds the class that you can't change. It translates the calls.
- Own the interface. When the vendor changes, you change one adapter, and not every class.
- **The Facade Pattern** is the front desk of a hotel: one simple class in front of many. The steps are in one place, and the devices are still there if you need them.
- **Decorator adds, Adapter changes the shape, Facade makes it simple.**
- **The Principle of Least Knowledge:** talk only to your friends.
- **The Template Method Pattern** is a form with empty lines. The parent has the steps and their order, and the children fill in the lines.
- An **abstract step** must be filled in. A **hook** may be changed.
- **The Hollywood Principle:** don't call us, we'll call you. The parent calls the children.

## Glossary

| Term | Meaning |
|---|---|
| Vendor | A company whose code we use, and can't change. |
| Adapter Pattern | A class in the middle that makes two different shapes fit together. |
| Target | The interface that our code wants (`Duck`, `Notifier`). |
| Adaptee | The class that doesn't fit (`Turkey`, `ThirdPartySmsClient`). |
| Object adapter | An adapter that holds the adaptee in a field. |
| Facade Pattern | One simple class in front of a group of classes. |
| Subsystem | A group of classes that work together. |
| Principle of Least Knowledge | Talk only to your friends. Also called the Law of Demeter. |
| Template Method Pattern | The parent has the steps and their order; the children fill in some of the steps. |
| Template method | The method with the list of steps (`prepareRecipe()`). |
| Primitive operation | The book's name for an abstract step that the child class must write. |
| Hook | A method with a normal answer in the parent, which a child class may override. |
| Hollywood Principle | "Don't call us, we'll call you." The parent calls the children, and not the other way around. |

## Take it home

Adapter: find a class or a library from another company in code you know. Write two sentences: what would *your* interface look like, and which change by the vendor would the adapter hide from you?

Facade: think of a library that you found confusing. Write two sentences: what would the facade's one simple method be, and which three or four calls would it hide?
