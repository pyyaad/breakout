package breakout.controller;

import java.awt.Dimension;
import java.awt.event.KeyEvent;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import acm.program.GraphicsProgram;
import breakout.Constants;
import breakout.model.Ball;
import breakout.model.Brick;
import breakout.model.GameState;
import breakout.model.Paddle;
import breakout.storage.FileScoreStorage;
import breakout.storage.HighScoreStorage;
import breakout.storage.InMemoryScoreStorage;
import breakout.view.BreakoutCanvas;

public class GameEngine extends GraphicsProgram {

    private BreakoutCanvas breakoutCanvas;
    private Paddle paddle;
    private Ball ball;
    private Brick[][] bricks;
    private int bricksLeft;
    private GameState state;
    private int lives;
    private int score;
    private HighScoreStorage storage;
    private String storageName;
    private int highScore;
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean pauseKeyDown;
    private boolean storageKeyDown;

    @Override
    public void init() {
        setTitle(Constants.WINDOW_TITLE);
        getGCanvas().setPreferredSize(new Dimension(Constants.CANVAS_WIDTH, Constants.CANVAS_HEIGHT));
        breakoutCanvas = new BreakoutCanvas(getGCanvas());

        // interface type: storage can be swapped without changing the game
        storage = new InMemoryScoreStorage();
        storageName = "memory";
        highScore = storage.loadHighScore();

        resetGame();
        breakoutCanvas.addBricks(bricks);
        // first frame now, so nothing shows at (0, 0) before the loop starts
        breakoutCanvas.render(paddle, ball, lives, score, highScore, bricks, state, storageName);

        addKeyListeners();
    }

    private void resetGame() {
        double paddleX = (Constants.CANVAS_WIDTH - Constants.PADDLE_WIDTH) / 2.0;
        paddle = new Paddle(paddleX, Constants.PADDLE_Y, Constants.PADDLE_WIDTH, Constants.PADDLE_HEIGHT);
        ball = new Ball(Constants.BALL_RADIUS);
        ball.placeOnPaddle(paddle);
        lives = Constants.START_LIVES;
        score = 0;
        createBricks();
        state = GameState.READY;
    }

    private void createBricks() {
        bricks = new Brick[Constants.BRICK_ROWS][Constants.BRICK_COLS];
        bricksLeft = Constants.BRICK_ROWS * Constants.BRICK_COLS;
        for (int row = 0; row < Constants.BRICK_ROWS; row++) {
            for (int col = 0; col < Constants.BRICK_COLS; col++) {
                double x = Constants.BRICK_LEFT + col * (Constants.BRICK_WIDTH + Constants.BRICK_GAP);
                double y = Constants.BRICK_TOP + row * (Constants.BRICK_HEIGHT + Constants.BRICK_GAP);
                bricks[row][col] = new Brick(x, y, Constants.BRICK_WIDTH, Constants.BRICK_HEIGHT);
            }
        }
    }

    @Override
    public void run() {
        // pack here: ACM adds menu bar after init()
        JFrame window = (JFrame) SwingUtilities.getWindowAncestor(getGCanvas());
        window.pack();
        // fixed size: the game is drawn for 800 x 600 only
        window.setResizable(false);
        // focus: keys work without clicking the window first
        getGCanvas().requestFocusInWindow();

        double nextFrameTime = System.currentTimeMillis();
        while (true) {
            updateGame();
            renderGame();
            // fixed schedule: 60 updates per second on every PC
            nextFrameTime = nextFrameTime + Constants.FRAME_DELAY;
            double waitTime = nextFrameTime - System.currentTimeMillis();
            if (waitTime > 0) {
                pause(waitTime);
            } else {
                // late: the PC was busy or asleep, so start the schedule again
                nextFrameTime = System.currentTimeMillis();
            }
        }
    }

    // synchronized: R can't swap objects in the middle of a drawing
    private synchronized void renderGame() {
        breakoutCanvas.render(paddle, ball, lives, score, highScore, bricks, state, storageName);
    }

    // synchronized: keys can't change state mid-frame
    private synchronized void updateGame() {
        if (state == GameState.GAME_OVER || state == GameState.PAUSED || state == GameState.VICTORY) {
            return;
        }

        if (leftPressed && !rightPressed) {
            paddle.moveLeft();
        }
        if (rightPressed && !leftPressed) {
            paddle.moveRight();
        }

        if (state == GameState.READY) {
            ball.placeOnPaddle(paddle);
        }
        if (state == GameState.RUNNING) {
            ball.move();
            ball.bounceOffWalls();
            // only a falling ball bounces, so it can't stick inside the paddle
            if (ball.getDy() > 0 && ball.isTouching(paddle)) {
                ball.bounceOffPaddle(paddle);
            }
            checkBrickCollisions();
            if (bricksLeft == 0) {
                state = GameState.VICTORY;
                saveHighScoreIfBetter();
            } else if (ball.isBelowCanvas()) {
                loseLife();
            }
        }
    }

    private void loseLife() {
        lives = lives - 1;
        if (lives == 0) {
            state = GameState.GAME_OVER;
            saveHighScoreIfBetter();
        } else {
            state = GameState.READY;
            ball.placeOnPaddle(paddle);
        }
    }

    private void saveHighScoreIfBetter() {
        if (score > highScore) {
            highScore = score;
            storage.saveHighScore(highScore);
        }
    }

    private void switchStorage() {
        if (storageName.equals("memory")) {
            storage = new FileScoreStorage();
            storageName = "file";
        } else {
            storage = new InMemoryScoreStorage();
            storageName = "memory";
        }
        // keep the best score: switching must never lose the high score
        int savedScore = storage.loadHighScore();
        if (savedScore > highScore) {
            highScore = savedScore;
        }
        storage.saveHighScore(highScore);
    }

    private void checkBrickCollisions() {
        // biggest overlap: the brick the ball really hit
        Brick hitBrick = null;
        double biggestArea = 0;
        for (int row = 0; row < Constants.BRICK_ROWS; row++) {
            for (int col = 0; col < Constants.BRICK_COLS; col++) {
                Brick brick = bricks[row][col];
                if (!brick.isDestroyed() && ball.isTouching(brick)) {
                    double area = ball.overlapArea(brick);
                    if (area > biggestArea) {
                        biggestArea = area;
                        hitBrick = brick;
                    }
                }
            }
        }
        // one brick per frame, so two bricks can't flip the ball twice
        if (hitBrick != null) {
            hitBrick.hit();
            bricksLeft = bricksLeft - 1;
            score = score + Constants.BRICK_POINTS;
            ball.bounceOffBrick(hitBrick);
        }
    }

    @Override
    public synchronized void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT) {
            leftPressed = true;
        }
        if (key == KeyEvent.VK_RIGHT) {
            rightPressed = true;
        }
        if (key == KeyEvent.VK_SPACE && state == GameState.READY) {
            ball.launch();
            state = GameState.RUNNING;
        }
        // auto-repeat: a held key fires keyPressed again and again
        if (key == KeyEvent.VK_P && !pauseKeyDown) {
            if (state == GameState.RUNNING) {
                state = GameState.PAUSED;
            } else if (state == GameState.PAUSED) {
                state = GameState.RUNNING;
            }
            pauseKeyDown = true;
        }
        if (key == KeyEvent.VK_R) {
            resetGame();
        }
        if (key == KeyEvent.VK_S && !storageKeyDown) {
            switchStorage();
            storageKeyDown = true;
        }
    }

    @Override
    public synchronized void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT) {
            leftPressed = false;
        }
        if (key == KeyEvent.VK_RIGHT) {
            rightPressed = false;
        }
        if (key == KeyEvent.VK_P) {
            pauseKeyDown = false;
        }
        if (key == KeyEvent.VK_S) {
            storageKeyDown = false;
        }
    }
}
