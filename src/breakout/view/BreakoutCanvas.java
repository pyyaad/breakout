package breakout.view;

import java.awt.Color;

import acm.graphics.GCanvas;
import acm.graphics.GLabel;
import acm.graphics.GOval;
import acm.graphics.GRect;
import breakout.Constants;
import breakout.model.Ball;
import breakout.model.Brick;
import breakout.model.GameState;
import breakout.model.Paddle;

public class BreakoutCanvas {

    // colors: only the view needs them, so the model stays free of graphics
    private static final Color BACKGROUND_COLOR = new Color(20, 20, 35);
    private static final Color PADDLE_COLOR = new Color(230, 230, 240);
    private static final Color BALL_COLOR = new Color(255, 200, 40);
    private static final Color HUD_COLOR = new Color(40, 40, 60);
    private static final Color HUD_TEXT_COLOR = new Color(230, 230, 240);
    private static final Color MESSAGE_COLOR = Color.WHITE;
    // one color per row, top to bottom
    private static final Color[] BRICK_COLORS = {
        new Color(240, 80, 80),
        new Color(245, 150, 60),
        new Color(240, 220, 70),
        new Color(90, 210, 110),
        new Color(80, 170, 240)
    };

    private GCanvas canvas;
    private GRect hudBar;
    private GLabel livesLabel;
    private GLabel scoreLabel;
    private GLabel highScoreLabel;
    private GLabel messageLabel;
    private GRect paddleRect;
    private GOval ballOval;
    private GRect[][] brickRects;

    public BreakoutCanvas(GCanvas canvas) {
        this.canvas = canvas;
        canvas.setBackground(BACKGROUND_COLOR);

        hudBar = new GRect(0, 0, Constants.CANVAS_WIDTH, Constants.HUD_HEIGHT);
        hudBar.setFilled(true);
        hudBar.setColor(HUD_COLOR);
        canvas.add(hudBar);

        livesLabel = makeHudLabel("Lives: " + Constants.START_LIVES);
        // baseline: centers the text vertically in the bar
        double labelY = (Constants.HUD_HEIGHT + livesLabel.getAscent()) / 2;
        canvas.add(livesLabel, Constants.HUD_TEXT_MARGIN, labelY);

        scoreLabel = makeHudLabel("Score: 0");
        canvas.add(scoreLabel, 0, labelY);

        highScoreLabel = makeHudLabel("High Score: 0");
        canvas.add(highScoreLabel, 0, labelY);

        paddleRect = new GRect(Constants.PADDLE_WIDTH, Constants.PADDLE_HEIGHT);
        paddleRect.setFilled(true);
        paddleRect.setColor(PADDLE_COLOR);
        canvas.add(paddleRect);

        ballOval = new GOval(2 * Constants.BALL_RADIUS, 2 * Constants.BALL_RADIUS);
        ballOval.setFilled(true);
        ballOval.setColor(BALL_COLOR);
        canvas.add(ballOval);

        // draw order: added after paddle and ball, so drawn above them
        messageLabel = new GLabel("");
        messageLabel.setFont(Constants.MESSAGE_FONT);
        messageLabel.setColor(MESSAGE_COLOR);
        messageLabel.setVisible(false);
        canvas.add(messageLabel);
    }

    private GLabel makeHudLabel(String text) {
        GLabel label = new GLabel(text);
        label.setFont(Constants.HUD_FONT);
        label.setColor(HUD_TEXT_COLOR);
        return label;
    }

    public void addBricks(Brick[][] bricks) {
        brickRects = new GRect[Constants.BRICK_ROWS][Constants.BRICK_COLS];
        for (int row = 0; row < Constants.BRICK_ROWS; row++) {
            for (int col = 0; col < Constants.BRICK_COLS; col++) {
                Brick brick = bricks[row][col];
                GRect brickRect = new GRect(brick.getX(), brick.getY(), brick.getWidth(), brick.getHeight());
                brickRect.setFilled(true);
                brickRect.setColor(BRICK_COLORS[row]);
                canvas.add(brickRect);
                brickRects[row][col] = brickRect;
            }
        }
    }

    public void render(Paddle paddle, Ball ball, int lives, int score, int highScore, Brick[][] bricks, GameState state,
            String storageName) {
        paddleRect.setLocation(paddle.getX(), paddle.getY());
        ballOval.setLocation(ball.getX(), ball.getY());
        // hide: a lost ball stops partly below the bottom edge
        ballOval.setVisible(state != GameState.GAME_OVER);
        livesLabel.setLabel("Lives: " + lives);
        scoreLabel.setLabel("Score: " + score);
        // re-center every frame: text gets wider as score grows
        double scoreX = (Constants.CANVAS_WIDTH - scoreLabel.getWidth()) / 2;
        scoreLabel.setLocation(scoreX, scoreLabel.getY());
        highScoreLabel.setLabel("High Score: " + highScore + " (" + storageName + ")");
        // right-align: same margin as the lives label
        double highScoreX = Constants.CANVAS_WIDTH - Constants.HUD_TEXT_MARGIN - highScoreLabel.getWidth();
        highScoreLabel.setLocation(highScoreX, highScoreLabel.getY());

        String message = "";
        if (state == GameState.PAUSED) {
            message = "PAUSED";
        } else if (state == GameState.GAME_OVER) {
            message = "GAME OVER";
        } else if (state == GameState.VICTORY) {
            message = "YOU WIN! Score: " + score;
        }

        if (message.isEmpty()) {
            messageLabel.setVisible(false);
        } else {
            messageLabel.setLabel(message);
            messageLabel.setVisible(true);
            double messageX = (Constants.CANVAS_WIDTH - messageLabel.getWidth()) / 2;
            // baseline: centers the text vertically on the canvas
            double messageY = (Constants.CANVAS_HEIGHT + messageLabel.getAscent()) / 2;
            messageLabel.setLocation(messageX, messageY);
        }

        for (int row = 0; row < Constants.BRICK_ROWS; row++) {
            for (int col = 0; col < Constants.BRICK_COLS; col++) {
                brickRects[row][col].setVisible(!bricks[row][col].isDestroyed());
            }
        }
    }
}
