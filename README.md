# Design Patterns Course

## What's in this repo

| Path | What it is |
|---|---|
| `slides.md` | Slide deck for each session |
| `modules/<session>/lecture.md` | Guided reading — work through this first |
| `modules/<session>/src/` | Java skeleton files — your practice exercises |

## How to work through a module

1. **Read `lecture.md`** from top to bottom. Stop at every **Pause** prompt and actually answer it before reading on.
2. **Open the skeleton files** in `src/`. Each file has `// TODO:` comments telling you what to write.
3. **Fill in the TODOs** — start with the interface and behavior classes, then the base class, then the concrete ducks, then the simulator.
4. **Run `DuckSimulator.java`** from your IDE to check your work. A correct implementation prints output for each duck and shows the flying behavior change mid-run.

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
