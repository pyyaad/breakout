# Breakout

My Breakout game for phase 1 of the Advanced Programming course. It's written in Java with the ACM library (included as `lib/acm.jar`).

## How to run

You need JDK 11 or newer. From the project folder on Windows:

```
javac --release 11 -cp lib/acm.jar -sourcepath src -d out src/breakout/Main.java
java -cp "out;lib/acm.jar" breakout.Main
```

On macOS/Linux use `:` instead of `;` in the classpath.

## Controls

- Left / Right arrows: move the paddle
- Space: launch the ball
- P: pause
- R: restart
- S: switch where the high score is saved (memory or file)

## Rules

You have 3 lives and each brick is worth 100 points. Break all 40 bricks to win.

The high score is kept in memory by default. Press S to save it in `highscore.txt` instead, so it's still there after you close the game. After reopening the game, press S again to load it.

## Code

- `model`: Paddle, Ball, Brick and GameState (no graphics code here)
- `view`: BreakoutCanvas draws everything
- `controller`: GameEngine runs the game loop and handles the keys
- `storage`: the high score storage (an interface, plus a memory and a file version)
