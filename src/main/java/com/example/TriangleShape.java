package com.example;

import javafx.scene.canvas.GraphicsContext;

// x, y = top-left corner of the box around the triangle
public class TriangleShape extends Shape {
    private double width;
    private double height;

    public TriangleShape(double x, double y) {
        super(x, y);
    }

    @Override
    public void draw(GraphicsContext gc) {
        applyStyle(gc);
        double[] xPoints = {x + width / 2, x, x + width};
        double[] yPoints = {y, y + height, y + height};
        gc.fillPolygon(xPoints, yPoints, 3);
        gc.strokePolygon(xPoints, yPoints, 3);
    }

    @Override
    public boolean contains(double px, double py) {
        if (py < y || py > y + height) {
            return false;
        }
        // the triangle is narrow at the top and wide at the bottom
        double halfWidth = (width / 2) * (py - y) / height;
        return Math.abs(px - (x + width / 2)) <= halfWidth;
    }

    @Override
    public void resize(double factor) throws InvalidShapeException {
        checkFactor(factor);
        width = width * factor;
        height = height * factor;
    }

    @Override
    public double area() {
        return 0.5 * width * height;
    }

    @Override
    public ShapeType getType() {
        return ShapeType.TRIANGLE;
    }

    // stretch: calculates the width and height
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
