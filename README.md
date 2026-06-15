# Design Patterns Course

## What's in this repo

| Path | What it is |
|---|---|
| `slides.md` | Slide deck for each session |
| `sessions/<session>/lecture.md` | Guided reading — work through this first |
| `sessions/<session>/src/` | Java skeleton files — your practice exercises |

## Sessions

| Session | Topic | Pattern / Principle |
|---|---|---|
| `session-01-why-design` | Why design matters; SimUDuck refactor | Encapsulate what varies; composition over inheritance |
| `session-02-paradigms-and-vocabulary` | Three paradigms; UML notation; dependency inversion vocabulary; GoF catalog | Structured / OO / Functional disciplines |
| `session-03-srp-and-ocp` | Employee god-class; actor-based separation; financial-report thought experiment | **SRP** · **OCP** |
| `session-04-lsp-and-isp` | Square/Rectangle; License subtypes; fat interface segregation | **LSP** · **ISP** |
| `session-05-dip-and-solid` | Volatile vs. stable; Abstract Factory; all-five SOLID kata | **DIP** · SOLID synthesis |
| `session-06-strategy-pattern` | Name the shape; add QuackBehavior | **Strategy Pattern** |
| `session-07-observer-pattern` | Weather Station; loose coupling | **Observer Pattern** |
| `session-08-decorator-pattern` | Starbuzz Coffee; class explosion fix | **Decorator Pattern**; Open-Closed Principle |
| `session-09-factory-pattern` | Pizza store; franchising with Factory Method; ingredient families with Abstract Factory | **Simple Factory** · **Factory Method** · **Abstract Factory** |
| `session-10-singleton-and-command` | Chocolate Boiler; Remote Control | **Singleton Pattern** · **Command Pattern** |
| `session-11-adapter-facade-template` | Duck/Turkey adapter; HomeTheater facade; Coffee/Tea beverages | **Adapter** · **Facade** · **Template Method** |
| `session-12-iterator-composite-state` | Diner/Pancake menus; tree-structured menus; Gumball Machine | **Iterator** · **Composite** · **State** |
| `session-13-proxy-and-compound-mvc` | Gumball monitor (remote proxy); MVC music player | **Proxy** · **Compound Patterns** · **MVC** |
| `session-14-component-cohesion-coupling` | Component dependency diagrams; instability metric | **REP** · **CCP** · **CRP** · **ADP** · **SDP** · **SAP** |
| `session-15-boundaries-policy-rules` | Entities, use cases, adapters; Screaming Architecture | Boundaries · Policy · Business Rules |
| `session-16-clean-architecture` | Concentric circles; Dependency Rule; Humble Objects | **Clean Architecture** |
| `session-17-capstone-and-better-living` | Capstone presentations; patternitis; next steps | Synthesis · Anti-patterns · CUPID/DDD |

## How to work through a session

1. **Read `lecture.md`** from top to bottom. Stop at every **Pause** prompt and actually answer it before reading on.
2. **Open the skeleton files** in `src/`. Each file has `// TODO:` comments telling you what to write.
3. **Fill in the TODOs** — start with the interfaces and behavior classes, then the base class, then the concrete implementations, then the simulator or main class.
4. **Run the main class** from your IDE to check your work. A correct implementation prints the expected output shown in the lecture.

## Prerequisites

- Java 11+
- VS Code (with the [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack)) or IntelliJ IDEA
- Comfort with classes, interfaces, and inheritance in any OO language

## Slide deck (optional)

The slides accompany the in-person sessions. To run them locally:

```bash
pnpm install
pnpm run dev
```

Then visit <http://localhost:3030>.
