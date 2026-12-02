# Breakout

A Breakout game in Java with the ACM library, made for phase 1 of the Advanced Programming course project.

**Status:** phase 1 complete.

## Built with

- Java (JDK 11 or newer, compiled with `--release 11`)
- ACM graphics library (`lib/acm.jar`)

## How to run

From the repository root on Windows:

```
javac --release 11 -cp lib/acm.jar -sourcepath src -d out src/breakout/Main.java
java -cp "out;lib/acm.jar" breakout.Main
```

On macOS/Linux, use `:` instead of `;` in the classpath.

## Controls

- Left / Right arrows: move the paddle
- Space: launch the ball
- P: pause and resume
- R: restart at any time
- S: switch the high score storage between memory and file

## Rules

- You have 3 lives.
- Each brick is worth 100 points.
- Clearing all 40 bricks wins the game.
- The high score is kept in memory; press S to keep it in highscore.txt instead, so it survives closing the game.

## Project structure

- `model`: game objects and rules (Paddle, Ball, Brick, GameState), no graphics
- `view`: BreakoutCanvas, draws the game
- `controller`: GameEngine, game loop and keys
- `storage`: HighScoreStorage interface, InMemoryScoreStorage and FileScoreStorage
