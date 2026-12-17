package com.example;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// NOT a shape, but it can be moved and recolored
public class TextLabel implements Movable, Colorable {
    private String text;
    private double x;
    private double y;
    private Color fillColor = Color.BLACK;
    private Color strokeColor = Color.BLACK;

    public TextLabel(String text, double x, double y) {
        this.text = text;
        this.x = x;
        this.y = y;
    }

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

    public boolean contains(double px, double py) {
        return px >= x && px <= x + 150 && py >= y - 15 && py <= y + 5;
    }

    public void draw(GraphicsContext gc) {
        // this setup color
        gc.setFill(fillColor);
        gc.setStroke(strokeColor);
        // set text stroke thickness
        gc.setLineWidth(0.5);
        // this draw the text using configured color above
        gc.fillText(text, x, y);
        gc.strokeText(text, x, y);
    }
}
