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

    public void reverseX() {
        dx = -dx;
    }

    public void reverseY() {
        dy = -dy;
    }

    public void move() {
        x = x + dx;
        y = y + dy;
    }

    // snap back to the wall so the ball cannot stick outside
    public void bounceOffWalls() {
        if (x < 0) {
            x = 0;
            reverseX();
        }
        if (x + 2 * radius > Constants.CANVAS_WIDTH) {
            x = Constants.CANVAS_WIDTH - 2 * radius;
            reverseX();
        }
        if (y < Constants.HUD_HEIGHT) {
            y = Constants.HUD_HEIGHT;
            reverseY();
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

    // overlap: how many pixels the ball and the other box share on x
    private double overlapX(double otherX, double otherWidth) {
        return Math.min(x + 2 * radius, otherX + otherWidth) - Math.max(x, otherX);
    }

    private double overlapY(double otherY, double otherHeight) {
        return Math.min(y + 2 * radius, otherY + otherHeight) - Math.max(y, otherY);
    }

    // AABB collision: the two boxes overlap on both axes
    private boolean overlaps(double otherX, double otherY, double otherWidth, double otherHeight) {
        return overlapX(otherX, otherWidth) > 0 && overlapY(otherY, otherHeight) > 0;
    }

    // overlap area: how much of the ball is inside the brick
    public double overlapArea(Brick brick) {
        return overlapX(brick.getX(), brick.getWidth()) * overlapY(brick.getY(), brick.getHeight());
    }

    // smaller overlap: guess which side was hit
    public void bounceOffBrick(Brick brick) {
        if (overlapX(brick.getX(), brick.getWidth()) < overlapY(brick.getY(), brick.getHeight())) {
            reverseX();
        } else {
            reverseY();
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
