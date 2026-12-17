package com.example;

import javafx.scene.canvas.GraphicsContext;

// x, y = top-left corner of the box around the ellipse
public class EllipseShape extends Shape {
    private double width;
    private double height;

    public EllipseShape(double x, double y) {
        super(x, y);
    }

    @Override
    public void draw(GraphicsContext gc) {
        applyStyle(gc);
        gc.fillOval(x, y, width, height);
        gc.strokeOval(x, y, width, height);
    }

    @Override
    public boolean contains(double px, double py) {
        double dx = (px - (x + width / 2)) / (width / 2);
        double dy = (py - (y + height / 2)) / (height / 2);
        return dx * dx + dy * dy <= 1;
    }

    @Override
    public void resize(double factor) throws InvalidShapeException {
        checkFactor(factor);
        width = width * factor;
        height = height * factor;
    }

    @Override
    public double area() {
        return Math.PI * (width / 2) * (height / 2);
    }

    @Override
    public ShapeType getType() {
        return ShapeType.ELLIPSE;
    }

    // stretch: calculates the width and height from the mouse starting and ending points.
    @Override
    public void stretch(double startX, double startY, double endX, double endY) {
        x = Math.min(startX, endX);
        y = Math.min(startY, endY);
        width = Math.abs(endX - startX);
        height = Math.abs(endY - startY);
    }

    @Override
    public double[] getSizes() {
        return new double[] {width, height};
    }

    @Override
    public void setSizes(double[] sizes) {
        width = sizes[0];
        height = sizes[1];
    }
}
