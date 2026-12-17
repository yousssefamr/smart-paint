package com.example;

import javafx.scene.canvas.GraphicsContext;

// x, y = start point. The end point is (x + dx, y + dy)
public class LineShape extends Shape {
    private double dx;
    private double dy;

    public LineShape(double x, double y) {
        super(x, y);
    }

    @Override
    public void draw(GraphicsContext gc) {
        applyStyle(gc);
        gc.strokeLine(x, y, x + dx, y + dy);
    }

    // true if the point is at most 6 pixels away from the line
    @Override
    public boolean contains(double px, double py) {
        double lengthSquared = dx * dx + dy * dy;
        double t = 0;
        if (lengthSquared > 0) {
            t = ((px - x) * dx + (py - y) * dy) / lengthSquared;
        }
        t = Math.max(0, Math.min(1, t));   // stay between the two ends
        double nearX = x + t * dx;
        double nearY = y + t * dy;
        double distanceX = px - nearX;
        double distanceY = py - nearY;
        return Math.sqrt(distanceX * distanceX + distanceY * distanceY) <= 6;
    }

    @Override
    public void resize(double factor) throws InvalidShapeException {
        checkFactor(factor);
        dx = dx * factor;
        dy = dy * factor;
    }

    @Override
    public double area() {
        return 0;
    }

    @Override
    public ShapeType getType() {
        return ShapeType.LINE;
    }
    // stretch: calculates the horizontal and vertical length between two points(start, end)
    @Override
    public void stretch(double startX, double startY, double endX, double endY) {
        dx = endX - startX;
        dy = endY - startY;
    }

    @Override
    public double[] getSizes() {
        return new double[] {dx, dy};
    }

    @Override
    public void setSizes(double[] sizes) {
        dx = sizes[0];
        dy = sizes[1];
    }

    // dx and dy may be negative, so only the length must be checked
    @Override
    public void checkSize() throws InvalidShapeException {
        if (!(dx * dx + dy * dy > 0)) {
            throw new InvalidShapeException("Line length must be bigger than zero (drag to draw).");
        }
    }
}
