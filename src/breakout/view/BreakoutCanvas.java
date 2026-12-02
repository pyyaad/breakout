package breakout.view;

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
        canvas.setBackground(Constants.BACKGROUND_COLOR);

        hudBar = new GRect(0, 0, Constants.CANVAS_WIDTH, Constants.HUD_HEIGHT);
        hudBar.setFilled(true);
        hudBar.setColor(Constants.HUD_COLOR);
        canvas.add(hudBar);

        livesLabel = new GLabel("Lives: " + Constants.START_LIVES);
        livesLabel.setFont(Constants.HUD_FONT);
        livesLabel.setColor(Constants.HUD_TEXT_COLOR);
        // baseline: centers the text vertically in the bar
        double labelY = (Constants.HUD_HEIGHT + livesLabel.getAscent()) / 2;
        canvas.add(livesLabel, Constants.HUD_TEXT_MARGIN, labelY);

        scoreLabel = new GLabel("Score: 0");
        scoreLabel.setFont(Constants.HUD_FONT);
        scoreLabel.setColor(Constants.HUD_TEXT_COLOR);
        canvas.add(scoreLabel, 0, labelY);

        highScoreLabel = new GLabel("High Score: 0");
        highScoreLabel.setFont(Constants.HUD_FONT);
        highScoreLabel.setColor(Constants.HUD_TEXT_COLOR);
        canvas.add(highScoreLabel, 0, labelY);

        paddleRect = new GRect(Constants.PADDLE_WIDTH, Constants.PADDLE_HEIGHT);
        paddleRect.setFilled(true);
        paddleRect.setColor(Constants.PADDLE_COLOR);
        canvas.add(paddleRect);

        ballOval = new GOval(2 * Constants.BALL_RADIUS, 2 * Constants.BALL_RADIUS);
        ballOval.setFilled(true);
        ballOval.setColor(Constants.BALL_COLOR);
        canvas.add(ballOval);

        // draw order: added after paddle and ball, so drawn above them
        messageLabel = new GLabel("");
        messageLabel.setFont(Constants.MESSAGE_FONT);
        messageLabel.setColor(Constants.MESSAGE_COLOR);
        messageLabel.setVisible(false);
        canvas.add(messageLabel);
    }

    public void addBricks(Brick[][] bricks) {
        brickRects = new GRect[Constants.BRICK_ROWS][Constants.BRICK_COLS];
        for (int row = 0; row < Constants.BRICK_ROWS; row++) {
            for (int col = 0; col < Constants.BRICK_COLS; col++) {
                Brick brick = bricks[row][col];
                GRect brickRect = new GRect(brick.getX(), brick.getY(), brick.getWidth(), brick.getHeight());
                brickRect.setFilled(true);
                brickRect.setColor(Constants.BRICK_COLORS[row]);
                canvas.add(brickRect);
                brickRects[row][col] = brickRect;
            }
        }
    }

    public void render(Paddle paddle, Ball ball, int lives, int score, int highScore, Brick[][] bricks, GameState state) {
        paddleRect.setLocation(paddle.getX(), paddle.getY());
        ballOval.setLocation(ball.getX(), ball.getY());
        // hide: a lost ball stops partly below the bottom edge
        ballOval.setVisible(state != GameState.GAME_OVER);
        livesLabel.setLabel("Lives: " + lives);
        scoreLabel.setLabel("Score: " + score);
        // re-center every frame: text gets wider as score grows
        scoreLabel.setLocation((Constants.CANVAS_WIDTH - scoreLabel.getWidth()) / 2, scoreLabel.getY());
        highScoreLabel.setLabel("High Score: " + highScore);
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
