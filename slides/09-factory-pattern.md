---
layout: section
---

# Session 9 — The Factory Pattern

---
layout: default
---

# Learning Objectives

After this session you should be able to:

<v-click>

- Explain why `new` is a source of coupling

</v-click>
<v-click>

- Build a **Simple Factory** to consolidate object creation

</v-click>
<v-click>

- Apply the **Factory Method Pattern** (subclasses decide what to create)

</v-click>
<v-click>

- Apply the **Abstract Factory Pattern** (families of related objects)

</v-click>
<v-click>

- Connect both patterns to the **Dependency Inversion Principle**

</v-click>

---
layout: default
---

# The Problem: `new` = concrete dependency

```java
Pizza orderPizza(String type) {
    Pizza pizza;
    if (type.equals("cheese"))     pizza = new CheesePizza();
    else if (type.equals("pepperoni")) pizza = new PepperoniPizza();
    // ...menu grows → reopen this method every time

    pizza.prepare();
    pizza.bake();
    pizza.cut();
    pizza.box();
    return pizza;
}
```

<v-click>

**What varies:** which pizza is created (changes with the menu)

**What stays the same:** the ordering process (prepare/bake/cut/box)

→ Violates OCP. Scattered `if/else` blocks = maintenance nightmare.

</v-click>

---
layout: default
---

# Step 1 — Simple Factory

Move creation code to a dedicated object:

```java
public class SimplePizzaFactory {
    public Pizza createPizza(String type) {
        if (type.equals("cheese"))     return new CheesePizza();
        else if (type.equals("veggie")) return new VeggiePizza();
        else if (type.equals("clam"))   return new ClamPizza();
        return null;
    }
}
```

<v-click>

One place to change when the menu grows. All clients (`PizzaStore`, `PizzaShopMenu`, `HomeDelivery`) share it.

</v-click>

---
layout: image
image: ./sessions/session-07-decorator-and-factory/assets/simple-factory-class-diagram.png
backgroundSize: contain
---

---
layout: default
---

# Step 2 — Factory Method

Franchises need regional style, but the *ordering process* must stay uniform.

```java
public abstract class PizzaStore {
    public Pizza orderPizza(String type) {  // process locked in superclass
        Pizza pizza = createPizza(type);
        pizza.prepare(); pizza.bake(); pizza.cut(); pizza.box();
        return pizza;
    }
    abstract Pizza createPizza(String type); // subclass decides what to make
}
```

<v-click>

```java
public class NYPizzaStore extends PizzaStore {
    Pizza createPizza(String item) {
        if (item.equals("cheese")) return new NYStyleCheesePizza();
        // ...
    }
}
```

</v-click>

---
layout: image
image: ./sessions/session-07-decorator-and-factory/assets/factory-method-creator-classes.png
backgroundSize: contain
---

---
layout: image
image: ./sessions/session-07-decorator-and-factory/assets/factory-method-pattern-defined.png
backgroundSize: contain
---

---
layout: default
---

# Factory Method — Pattern Definition

> **The Factory Method Pattern** defines an interface for creating an object, but lets subclasses decide which class to instantiate.

| Role | Pizza example |
|---|---|
| Creator (abstract) | `PizzaStore` |
| ConcreteCreator | `NYPizzaStore`, `ChicagoPizzaStore` |
| Product (abstract) | `Pizza` |
| ConcreteProduct | `NYStyleCheesePizza`, etc. |

---
layout: default
---

# Factory Method + DIP

Before (dependent store — high-level depends on low-level concretes):

<img src="./sessions/session-07-decorator-and-factory/assets/dependent-pizza-store-diagram.png" style="height: 180px; object-fit: contain;" />

After Factory Method (both depend on `Pizza` abstraction):

<img src="./sessions/session-07-decorator-and-factory/assets/dip-after-factory-method.png" style="height: 180px; object-fit: contain;" />

---
layout: default
---

# Step 3 — Abstract Factory

Enforce **ingredient quality** across franchises by creating a *family* of ingredients:

```java
public interface PizzaIngredientFactory {
    Dough    createDough();
    Sauce    createSauce();
    Cheese   createCheese();
    Clams    createClam();
    // ...
}
```

<v-click>

```java
public class NYPizzaIngredientFactory implements PizzaIngredientFactory {
    public Dough  createDough()  { return new ThinCrustDough(); }
    public Sauce  createSauce()  { return new MarinaraSauce(); }
    public Cheese createCheese() { return new ReggianoCheese(); }
    public Clams  createClam()   { return new FreshClams(); }
}
```

</v-click>

---
layout: image
image: ./sessions/session-07-decorator-and-factory/assets/abstract-factory-pattern-defined.png
backgroundSize: contain
---

---
layout: default
---

# Abstract Factory — Pattern Definition

> **The Abstract Factory Pattern** provides an interface for creating families of related or dependent objects without specifying their concrete classes.

| | Factory Method | Abstract Factory |
|---|---|---|
| Creates | **one product** | **a family of products** |
| Mechanism | subclassing | composition |
| Use when | subclasses decide one type | multiple related objects must stay consistent |

---
layout: default
---

# Exercise

Open `session-07-decorator-and-factory/src/`. The `Pizza`, `NYStyleCheesePizza`, `ChicagoStyleCheesePizza`, and `PizzaStore` are provided.

**TODO** in `NYPizzaStore.java` and `ChicagoPizzaStore.java`:
- Implement `createPizza()` to return the correct regional pizza for type `"cheese"`

**Run** `PizzaTestDrive` and check output matches what the lecture expects.

**Challenge:** Add `NYStyleVeggiePizza` and make `NYPizzaStore` return it for type `"veggie"`. Count how many existing classes you change — it should be **zero**.
