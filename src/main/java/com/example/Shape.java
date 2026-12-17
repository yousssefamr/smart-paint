package com.example;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public abstract class Shape implements Movable, Resizable, Colorable, Selectable {
    private static int nextId = 1;

    protected int id;
    protected double x;
    protected double y;
    protected Color fillColor = Color.WHITE;
    protected Color strokeColor = Color.BLACK;
    protected double strokeWidth = 2;
    protected boolean selected;

    public Shape(double x, double y) {
        this.id = nextId;
        nextId++;
        this.x = x;
        this.y = y;
    }

    // ----- abstract methods: every shape writes its own version -----
    public abstract void draw(GraphicsContext gc);

    @Override
    public abstract boolean contains(double px, double py);

    @Override
    public abstract void resize(double factor) throws InvalidShapeException;

    public abstract double area();

    public abstract ShapeType getType();

    // used while the mouse is dragged to create the shape
    public abstract void stretch(double startX, double startY, double endX, double endY);

    // returns the shape's dimensions as one array
    // Circle: radius
    // Rectangle/Ellipse/Triangle: width and height
    // Line: dx and dy, where dx and dy are the differences between the line’s end point and start point
    public abstract double[] getSizes();

    public abstract void setSizes(double[] sizes);

    // ----- common methods -----
    @Override
    public void moveBy(double dx, double dy) {
        x += dx;
        y += dy;
    }

    @Override
    public void setFill(Color color) {
        fillColor = color;
    }

    @Override
    public void setStroke(Color color) {
        strokeColor = color;
    }

    public void setStrokeWidth(double width) {
        strokeWidth = width;
    }

    @Override
    public boolean isSelected() {
        return selected;
    }

    @Override
    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    // every size must be bigger than zero
    public void checkSize() throws InvalidShapeException {
        for (double size : getSizes()) {
            if (!(size > 0)) {
                throw new InvalidShapeException("Size must be bigger than zero (drag to draw).");
            }
        }
    }

    protected void checkFactor(double factor) throws InvalidShapeException {
        if (!(factor >= 0.1 && factor <= 10)) {
            throw new InvalidShapeException("Resize factor must be from 0.1 to 10.");
        }
    }

    // call this at the start of draw()
    protected void applyStyle(GraphicsContext gc) {
        gc.setFill(fillColor);
        gc.setStroke(strokeColor);
        if (selected) {
            gc.setLineWidth(strokeWidth + 4);   // selected shapes look thicker
        } else {
            gc.setLineWidth(strokeWidth);
        }
    }

    // one line in the file: TYPE;x;y;sizes...;fill;stroke;strokeWidth
    public String toFileLine() {
        String line = getType().name() + ";" + x + ";" + y;
        for (double size : getSizes()) {
            line = line + ";" + size;
        }
        return line + ";" + toHex(fillColor) + ";" + toHex(strokeColor) + ";" + strokeWidth;
    }

    private static String toHex(Color c) {
        return String.format("#%02X%02X%02X",
                (int) Math.round(c.getRed() * 255),
                (int) Math.round(c.getGreen() * 255),
                (int) Math.round(c.getBlue() * 255));
    }

    @Override
    public String toString() {
        return getType().getLabel() + " #" + id + " at (" + (int) x + ", " + (int) y + ")";
    }
}
