package breakout;

import java.awt.Color;

public class Constants {

    public static final String WINDOW_TITLE = "Breakout";

    public static final int CANVAS_WIDTH = 800;
    public static final int CANVAS_HEIGHT = 600;

    public static final Color BACKGROUND_COLOR = new Color(20, 20, 35);

    // 60 FPS: ms between frames
    public static final double FRAME_DELAY = 1000.0 / 60;

    public static final int PADDLE_WIDTH = 100;
    public static final int PADDLE_HEIGHT = 15;
    public static final int PADDLE_Y = 545;
    public static final Color PADDLE_COLOR = new Color(230, 230, 240);
    public static final int PADDLE_SPEED = 8;

    public static final int BALL_RADIUS = 8;
    public static final Color BALL_COLOR = new Color(255, 200, 40);
    // pixels per frame: hypot(3.6, 4.8) = 6, the spec speed
    public static final double BALL_START_DX = 3.6;
    public static final double BALL_START_DY = -4.8;
    public static final int MAX_BOUNCE_ANGLE = 60;

    public static final int START_LIVES = 3;

    public static final int HUD_HEIGHT = 35;
    public static final Color HUD_COLOR = new Color(40, 40, 60);
    public static final Color HUD_TEXT_COLOR = new Color(230, 230, 240);
    public static final String HUD_FONT = "SansSerif-18";
    public static final int HUD_TEXT_MARGIN = 15;
    public static final String MESSAGE_FONT = "SansSerif-bold-36";
    public static final Color MESSAGE_COLOR = Color.WHITE;

    public static final int BRICK_ROWS = 5;
    public static final int BRICK_COLS = 8;
    public static final int BRICK_WIDTH = 85;
    public static final int BRICK_HEIGHT = 25;
    public static final int BRICK_GAP = 6;
    // position of brick [0][0]
    public static final int BRICK_LEFT = 39;
    public static final int BRICK_TOP = 60;
    // one color per row, top to bottom
    public static final Color[] BRICK_COLORS = {
        new Color(240, 80, 80),
        new Color(245, 150, 60),
        new Color(240, 220, 70),
        new Color(90, 210, 110),
        new Color(80, 170, 240)
    };
    public static final int BRICK_POINTS = 100;

    public static final String HIGH_SCORE_FILE = "highscore.txt";
}
