package com.example;

import javafx.scene.canvas.GraphicsContext;

// x, y = top-left corner
public class RectangleShape extends Shape {
    private double width;
    private double height;

    public RectangleShape(double x, double y) {
        super(x, y);
    }

    @Override
    public void draw(GraphicsContext gc) {
        applyStyle(gc);
        gc.fillRect(x, y, width, height);
        gc.strokeRect(x, y, width, height);
    }

    @Override
    public boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    @Override
    public void resize(double factor) throws InvalidShapeException {
        checkFactor(factor);
        width = width * factor;
        height = height * factor;
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public ShapeType getType() {
        return ShapeType.RECTANGLE;
    }

    // stretch: calculates the width and height.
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
