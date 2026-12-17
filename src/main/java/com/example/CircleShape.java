package com.example;

import javafx.scene.canvas.GraphicsContext;

// x, y = center
public class CircleShape extends Shape {
    private double radius;

    public CircleShape(double x, double y) {
        super(x, y);
    }

    @Override
    public void draw(GraphicsContext gc) {
        applyStyle(gc);
        gc.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        gc.strokeOval(x - radius, y - radius, radius * 2, radius * 2);
    }

    @Override
    public boolean contains(double px, double py) {
        double dx = px - x;
        double dy = py - y;
        return dx * dx + dy * dy <= radius * radius;
    }

    @Override
    public void resize(double factor) throws InvalidShapeException {
        checkFactor(factor);
        radius = radius * factor;
    }

    @Override
    public double area() {
        return Math.PI * Math.pow(radius, 2);
    }

    @Override
    public ShapeType getType() {
        return ShapeType.CIRCLE;
    }

    // stretch: calculates the radius using the distance between the mouse starting point and ending point.
    @Override
    public void stretch(double startX, double startY, double endX, double endY) {
        double dx = endX - startX;
        double dy = endY - startY;
        radius = Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public double[] getSizes() {
        return new double[]{radius};
    }

    @Override
    public void setSizes(double[] sizes) {
        radius = sizes[0];
    }
}
