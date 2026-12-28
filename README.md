# Design Patterns & SOLID

A 15-session course on writing object-oriented code that's easier to change. Each session runs
about two hours. The patterns come from *Head First Design Patterns* (2nd ed.), and the SOLID
and architecture parts come from Uncle Bob's *Clean Architecture*.

## What's in here

Every session has a folder under `sessions/` with two things in it:

- `lecture.md`: the reading for that session. Start here.
- `assets/`: the diagrams the lecture uses, taken straight from the books.

The slides we use in class are in `slides.md` and `slides/`.

You get the Java exercise for each session as a ZIP in class.

## Sessions

| # | Folder | Topic | Pattern / Principle | Run this |
|---|---|---|---|---|
| 1 | [`session-01-why-design`](sessions/session-01-why-design/lecture.md) | Why design matters; SimUDuck | Encapsulate what varies; composition over inheritance | `DuckSimulator` |
| 2 | [`session-02-paradigms-and-vocabulary`](sessions/session-02-paradigms-and-vocabulary/lecture.md) | Three paradigms; UML; dependency vs. flow of control | Structured / OO / Functional | `Main` |
| 3 | [`session-03-srp-and-ocp`](sessions/session-03-srp-and-ocp/lecture.md) | What SOLID means; Employee and its three groups of people; the financial report | **S**ingle Responsibility · **O**pen-Closed | `Main` |
| 4 | [`session-04-lsp-and-isp`](sessions/session-04-lsp-and-isp/lecture.md) | Square/Rectangle; the fat interface | **L**iskov Substitution · **I**nterface Segregation | `Main` |
| 5 | [`session-05-dip-and-solid`](sessions/session-05-dip-and-solid/lecture.md) | Stable vs. volatile; Abstract Factory; all five SOLID principles together | **D**ependency Inversion · SOLID together | `Main` |
| 6 | [`session-06-strategy-and-observer`](sessions/session-06-strategy-and-observer/lecture.md) | Ducks again; Weather Station; push vs. pull | **Strategy** · **Observer** | `MiniDuckSimulator`, `WeatherStation` |
| 7 | [`session-07-decorator-and-factory`](sessions/session-07-decorator-and-factory/lecture.md) | Starbuzz Coffee; Pizza stores | **Decorator** · **Simple Factory** · **Factory Method** · **Abstract Factory** | `StarbuzzCoffee`, `PizzaTestDrive` |
| 8 | [`session-08-singleton-and-command`](sessions/session-08-singleton-and-command/lecture.md) | Chocolate Boiler; Remote Control | **Singleton** · **Command** | `RemoteLoader`, `ChocolateFactory` |
| 9 | [`session-09-adapter-facade-template`](sessions/session-09-adapter-facade-template/lecture.md) | Turkey adapter; wrapping a vendor API; Home Theater; Coffee/Tea | **Adapter** · **Facade** · **Template Method** | `SchoolApp`, `HomeTheaterTestDrive`, `BeverageTestDrive` |
| 10 | [`session-10-iterator-composite-state`](sessions/session-10-iterator-composite-state/lecture.md) | Diner/Pancake menus; menu trees; Gumball Machine; midterm review | **Iterator** · **Composite** · **State** | `MenuTestDrive`, `GumballMachineTestDrive`; `composite/`; `midterm-review/` |
| 11 | [`session-11-proxy-and-compound-mvc`](sessions/session-11-proxy-and-compound-mvc/lecture.md) | Proxies; MVC; the patterns we skip | **Proxy** · **Compound Patterns** · **MVC** | `ProxyTestDrive`, `MvcTestDrive` |
| 12 | [`session-12-component-cohesion-coupling`](sessions/session-12-component-cohesion-coupling/lecture.md) | Component diagrams; the instability metric | **REP** · **CCP** · **CRP** · **ADP** · **SDP** · **SAP** | paper exercise |
| 13 | [`session-13-boundaries-policy-rules`](sessions/session-13-boundaries-policy-rules/lecture.md) | Boundaries, levels, entities and use cases | Boundaries · Policy · Business Rules | reads session 14's exercise |
| 14 | [`session-14-clean-architecture`](sessions/session-14-clean-architecture/lecture.md) | Concentric circles; Dependency Rule; Humble Objects | **Clean Architecture** | `main.Main` (four packages) |
| 15 | [`session-15-capstone-and-better-living`](sessions/session-15-capstone-and-better-living/lecture.md) | Capstone presentations; patternitis; next steps | Synthesis | capstone presentations |

## How to do a session

1. **Read the lecture** from top to bottom. When you hit a **Pause**, stop and actually answer it
   before you keep going. Skipping them is the fastest way to not learn anything.
2. **Open the exercise** from your ZIP in IntelliJ IDEA (**File → Open…**). The files in
   `src/main/java` have `// TODO:` comments telling you what to write.
3. **Fill in the TODOs**, then click the green ▶ next to `main` in the class from the "Run this"
   column. Check your output against the lecture.
   Sessions 6 to 9 have no TODOs. The program already works, and you refactor it by following the
   `README.md` in the exercise folder. A test checks that the output stays the same.
4. **Stuck?** The solution comes out after class.

### Running the code

Each exercise is a Maven project, so IntelliJ sets everything up when you open the folder. No
config, no terminal. If it asks for a JDK, pick **Download JDK** and choose version 27.

Open one exercise folder at a time. Sessions 6 to 10 have two or three of them, one per sub-folder.

The exercises for sessions 2 and 5 won't compile until you finish them. That's on purpose, and
the lecture explains why. Everything else compiles and runs straight out of the ZIP.

## Before you start

- Java 27
- IntelliJ IDEA, or VS Code with the
  [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack)
- You're comfortable with classes, interfaces and inheritance in some OO language

## Running the slides

```bash
pnpm install
pnpm run dev
```

The deck opens at <http://localhost:3030>.

Slide images are served from `public/`, which is a copy of every `sessions/*/assets/` folder. If
you add or change a diagram, copy it into `public/` as well.
