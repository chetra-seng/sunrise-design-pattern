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
image: ./sessions/session-11-proxy-and-compound-mvc/assets/proxy-class-diagram.png
backgroundSize: contain
---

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
layout: image
image: ./sessions/session-11-proxy-and-compound-mvc/assets/mvc-relationships.png
backgroundSize: contain
---

---
layout: image
image: ./sessions/session-11-proxy-and-compound-mvc/assets/mvc-patterns-inside.png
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

# Exercise

**Conceptual:** Draw the MVC sequence (on paper) for "user clicks Play":
- Label each arrow with its pattern (Observer, Strategy, etc.)

**Mini-project #2 assigned:** Build a small app using at least **4 patterns** intentionally.
- Text editor, drawing tool, or stock ticker work well
- Document which class plays which role in each pattern
- Due: end of session 15 (Capstone)
