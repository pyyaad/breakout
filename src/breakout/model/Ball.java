package breakout.model;

import breakout.Constants;

public class Ball {

    // x and y: top-left corner of the bounding box
    private double x;
    private double y;
    private double radius;
    private double dx;
    private double dy;

    public Ball(double radius) {
        this.radius = radius;
    }

    public void placeOnPaddle(Paddle paddle) {
        x = paddle.getX() + paddle.getWidth() / 2 - radius;
        y = paddle.getY() - 2 * radius;
    }

    public void launch() {
        dx = Constants.BALL_START_DX;
        dy = Constants.BALL_START_DY;
    }

    public void move() {
        x = x + dx;
        y = y + dy;
    }

    // snap back to the wall so the ball cannot stick outside
    public void bounceOffWalls() {
        if (x < 0) {
            x = 0;
            dx = -dx;
        }
        if (x + 2 * radius > Constants.CANVAS_WIDTH) {
            x = Constants.CANVAS_WIDTH - 2 * radius;
            dx = -dx;
        }
        if (y < Constants.HUD_HEIGHT) {
            y = Constants.HUD_HEIGHT;
            dy = -dy;
        }
    }

    public boolean isBelowCanvas() {
        return y + 2 * radius > Constants.CANVAS_HEIGHT;
    }

    public boolean isTouching(Paddle paddle) {
        return overlaps(paddle.getX(), paddle.getY(), paddle.getWidth(), paddle.getHeight());
    }

    public boolean isTouching(Brick brick) {
        return overlaps(brick.getX(), brick.getY(), brick.getWidth(), brick.getHeight());
    }

    // AABB collision: the two boxes overlap
    private boolean overlaps(double otherX, double otherY, double otherWidth, double otherHeight) {
        double ballLeft = x;
        double ballRight = x + 2 * radius;
        double ballTop = y;
        double ballBottom = y + 2 * radius;

        double otherLeft = otherX;
        double otherRight = otherX + otherWidth;
        double otherTop = otherY;
        double otherBottom = otherY + otherHeight;

        return ballLeft < otherRight
                && ballRight > otherLeft
                && ballTop < otherBottom
                && ballBottom > otherTop;
    }

    // smaller overlap = side that was hit
    public void bounceOffBrick(Brick brick) {
        double ballLeft = x;
        double ballRight = x + 2 * radius;
        double ballTop = y;
        double ballBottom = y + 2 * radius;

        double brickLeft = brick.getX();
        double brickRight = brick.getX() + brick.getWidth();
        double brickTop = brick.getY();
        double brickBottom = brick.getY() + brick.getHeight();

        double overlapX = Math.min(ballRight, brickRight) - Math.max(ballLeft, brickLeft);
        double overlapY = Math.min(ballBottom, brickBottom) - Math.max(ballTop, brickTop);

        if (overlapX < overlapY) {
            dx = -dx;
        } else {
            dy = -dy;
        }
    }

    // angle bounce: hit position decides direction
    public void bounceOffPaddle(Paddle paddle) {
        double ballCenter = x + radius;
        double paddleCenter = paddle.getX() + paddle.getWidth() / 2;
        double offset = (ballCenter - paddleCenter) / (paddle.getWidth() / 2);
        if (offset > 1) {
            offset = 1;
        }
        if (offset < -1) {
            offset = -1;
        }

        double angle = offset * Math.toRadians(Constants.MAX_BOUNCE_ANGLE);
        double speed = Math.hypot(dx, dy);
        dx = speed * Math.sin(angle);
        dy = -Math.abs(speed * Math.cos(angle));
        y = paddle.getY() - 2 * radius;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getDy() {
        return dy;
    }

    public double getRadius() {
        return radius;
    }
}
