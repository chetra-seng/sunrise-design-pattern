# Design Patterns & SOLID Course

Fifteen two-hour sessions based on *Head First Design Patterns* (2nd ed.) and *Clean Architecture*.

## What's in this repo

| Path | What it is |
|---|---|
| `sessions/<session>/lecture.md` | Guided reading — work through this first |
| `sessions/<session>/assets/` | The diagrams used in the lecture (originals from the two books) |
| `slides.md`, `slides/` | One slide deck per session (Slidev) |

The Java exercises, their solutions and the capstone live in a separate repo,
[`../sunrise-design-pattern-exercises`](../sunrise-design-pattern-exercises): one standalone Maven
project per session. Students receive one ZIP per session, holding that session's exercise project
together with its `lecture.md` and `assets/`; solutions are handed out as a separate ZIP after class.

## Sessions

| # | Folder | Topic | Pattern / Principle | Code |
|---|---|---|---|---|
| 1 | `session-01-why-design` | Why design matters; SimUDuck | Encapsulate what varies; composition over inheritance | `DuckSimulator` |
| 2 | `session-02-paradigms-and-vocabulary` | Three paradigms; UML; dependency vs. flow of control | Structured / OO / Functional | `Main` |
| 3 | `session-03-srp-and-ocp` | Employee and its three actors; the financial report | **SRP** · **OCP** | `Main` |
| 4 | `session-04-lsp-and-isp` | Square/Rectangle; the fat interface | **LSP** · **ISP** | `Main` |
| 5 | `session-05-dip-and-solid` | Volatile vs. stable; Abstract Factory; SOLID together | **DIP** · SOLID synthesis | `Main` |
| 6 | `session-06-strategy-and-observer` | Ducks again; Weather Station; push vs. pull | **Strategy** · **Observer** | `MiniDuckSimulator`, `WeatherStation` |
| 7 | `session-07-decorator-and-factory` | Starbuzz Coffee; Pizza stores | **Decorator** · **Simple Factory** · **Factory Method** · **Abstract Factory** | `StarbuzzCoffee`, `PizzaTestDrive` |
| 8 | `session-08-singleton-and-command` | Chocolate Boiler; Remote Control | **Singleton** · **Command** | `RemoteLoader` |
| 9 | `session-09-adapter-facade-template` | Turkey adapter; wrapping a vendor API; Home Theater; Coffee/Tea | **Adapter** · **Facade** · **Template Method** | `DuckTestDrive`, `NotifierTestDrive`, `HomeTheaterTestDrive`, `BeverageTestDrive` |
| 10 | `session-10-iterator-composite-state` | Diner/Pancake menus; menu trees; Gumball Machine; midterm review | **Iterator** · **Composite** · **State** | `MenuTestDrive`, `GumballMachineTestDrive`; `composite/`; `midterm-review/` |
| 11 | `session-11-proxy-and-compound-mvc` | Proxies; MVC; the patterns we skip | **Proxy** · **Compound Patterns** · **MVC** | `ProxyTestDrive`, `MvcTestDrive` |
| 12 | `session-12-component-cohesion-coupling` | Component diagrams; the instability metric | **REP** · **CCP** · **CRP** · **ADP** · **SDP** · **SAP** | paper exercise |
| 13 | `session-13-boundaries-policy-rules` | Boundaries, levels, entities and use cases | Boundaries · Policy · Business Rules | reads session 14's exercise |
| 14 | `session-14-clean-architecture` | Concentric circles; Dependency Rule; Humble Objects | **Clean Architecture** | `main.Main` (four packages) |
| 15 | `session-15-capstone-and-better-living` | Capstone presentations; patternitis; next steps | Synthesis | capstone presentations |

## How to work through a session

1. **Read `lecture.md`** from top to bottom. Stop at every **Pause** prompt and actually answer it before reading on.
2. **Open the exercise folder** from the session's ZIP in IntelliJ IDEA (**File → Open…**). Each file in `src/main/java` has `// TODO:` comments telling you what to write.
3. **Fill in the TODOs**, then press the green ▶ next to `main` (the class named in the table above) and compare the output with the lecture.
4. **Stuck?** Compare with the solution, handed out after class.

### Running the code

Every exercise is a Maven project, so IntelliJ sets it up when you open the folder: no
configuration, no terminal. If IntelliJ asks for a JDK, choose **Download JDK** and pick version 27.
Open **one exercise folder at a time**; session 10 has three, one per sub-folder.

Two exercises do **not** compile until you finish them, on purpose: session 2 and
session 5. Their lectures explain why. Every other exercise compiles and runs as shipped.

## Prerequisites

- Java 27
- VS Code (with the [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack)) or IntelliJ IDEA
- Comfort with classes, interfaces, and inheritance in any OO language

## Slide deck

The slides accompany the in-person sessions. To run them locally:

```bash
pnpm install
pnpm run dev
```

Then visit <http://localhost:3030>. Slide images are served from `public/`, which holds a copy of
every file in `sessions/*/assets/`. If you add or change a diagram, copy it to `public/` too.
