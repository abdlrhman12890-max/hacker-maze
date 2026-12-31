# Hacker Maze

A small JavaFX maze game built as a data structures course project. Every structure in it is written by hand: there is no `ArrayList`, `Stack`, `Queue` or `HashMap` anywhere in the code.

You are the hacker (cyan dot). Take the key (gold), cross the guard's corridor, reach the server (green). A guard patrols the bottom corridor forever, and touching him sends you back.

![Hacker Maze running: the maze on the left, the structure monitor on the right](gameplay.png)

*The game running: the maze on the left, and the structure monitor showing the undo stack, the guard's patrol queue and the move log.*

## The four hand-built structures

| Structure | File | What it does in the game |
|---|---|---|
| 2D array | `Maze.java` | the maze grid itself |
| Stack | `MyStack.java` | undo history: every move pushes the old position |
| Queue | `MyQueue.java` | the guard's patrol: each tick dequeues a step and enqueues it back, so the route loops |
| Linked list | `MyLinkedList.java` | the move log and the collected keys |

## Run it

On Windows with nothing installed: double-click `START-HACKERMAZE.bat`. The first run downloads a JDK that already includes JavaFX into a local `jdk/` folder, compiles the sources and opens the game. `RUN-LOGIC-TEST.bat` runs the tests without opening a window. Notes for both are in `README-FIRST.txt`.

With any JDK that includes JavaFX (Azul Zulu FX, Liberica Full):

```
javac src/*.java -d out
java -cp out MainApp
java -cp out LogicTest     # headless, prints ALL TESTS PASS
```

Controls: arrow keys move, `Z` or `U` undo, `R` restart.

## How it works, explained

`EXPLAIN-AR.md` walks through the whole project in Arabic, written for someone who is still learning Java. It covers what the game does, every class and every moving part, the programming concepts the project uses and where each one shows up, and a step-by-step trace of one key press from the keyboard to the redraw.

## Layout

```
src/                 the game sources
EXPLAIN-AR.md        full explanation in Arabic
START-HACKERMAZE.bat one-click launcher for Windows
RUN-LOGIC-TEST.bat   headless logic tests
_setup.bat           shared setup used by both launchers
run.sh               plain javac + java for any platform
```
