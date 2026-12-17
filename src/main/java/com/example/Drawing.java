package com.example;

import javafx.scene.paint.Color;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class Drawing {
    private ArrayList<Shape> shapes = new ArrayList<>();   // order = drawing order

    public void add(Shape shape) {
        shapes.add(shape);
    }

    public void remove(Shape shape) {
        shapes.remove(shape);
    }

    public void clear() {
        shapes.clear();
    }

    public ArrayList<Shape> getShapes() {
        return shapes;
    }

    // returns null if nothing is selected
    public Shape getSelected() {
        for (Shape s : shapes) {
            if (s.isSelected()) {
                return s;
            }
        }
        return null;
    }

    // selects one shape only (null = select nothing)
    public void select(Shape shape) {
        for (Shape s : shapes) {
            s.setSelected(false);
        }
        if (shape != null) {
            shape.setSelected(true);
        }
    }

    // search from the end, so the top-most shape wins
    public Shape findShapeAt(double x, double y) {
        for (int i = shapes.size() - 1; i >= 0; i--) {
            if (shapes.get(i).contains(x, y)) {
                return shapes.get(i);
            }
        }
        return null;
    }

    // all shapes of one type, stored in the generic class
    public Layer<Shape> getLayer(ShapeType type) {
        Layer<Shape> layer = new Layer<>();
        for (Shape s : shapes) {
            if (s.getType() == type) {
                layer.add(s);
            }
        }
        return layer;
    }

    public void save(File file) throws DrawingFileException {
        // If the file doesn't exist, it creates it.
        // If the file exists, it clears its old content.
        try (PrintWriter out = new PrintWriter(file)) {
            for (Shape s : shapes) {
                // Save each shape on a separate line in the file.
                out.println(s.toFileLine());
            }
            //	Checks if writing failed.
            if (out.checkError()) {
                throw new DrawingFileException("Could not write " + file.getName(),
                        new IOException("Write failed"));
            }
        } catch (IOException e) {
            // Catches exceptions during file operations(opening or closing).
            throw new DrawingFileException("Could not save " + file.getName(), e);
        }
    }

    // returns a list of messages for the bad lines that were skipped
    public ArrayList<String> open(File file) throws DrawingFileException {
        ArrayList<Shape> loaded = new ArrayList<>();
        ArrayList<String> errors = new ArrayList<>();
        // Open the file for reading.
        try (Scanner input = new Scanner(file)) {
            int lineNumber = 0;
            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                lineNumber++;
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    loaded.add(parseLine(line, lineNumber));
                } catch (DrawingFileException e) {
                    System.out.println("getMessage(): " + e.getMessage());
                    System.out.println("getCause(): " + e.getCause());
                    errors.add(e.getMessage());
                }
            }
            // Checks for errors while reading.
            if (input.ioException() != null) {
                throw new DrawingFileException("Could not read " + file.getName(),
                        input.ioException());
            }
        } catch (IOException e) {
            // Catches errors while opening the file.
            throw new DrawingFileException("Could not open " + file.getName(), e);
        }

        shapes = loaded;
        return errors;
    }

    private Shape parseLine(String line, int lineNumber) throws DrawingFileException {
        try {
            String[] parts = line.split(";");
            if (parts.length < 7) {
                throw new IllegalArgumentException("Not enough values");
            }
            ShapeType type = ShapeType.valueOf(parts[0]);
            Shape shape = type.create(readNumber(parts[1]), readNumber(parts[2]));

            // the values between y and the last three are the sizes
            double[] sizes = new double[parts.length - 6];
            for (int i = 0; i < sizes.length; i++) {
                sizes[i] = readNumber(parts[3 + i]);
            }
            if (sizes.length != shape.getSizes().length) {
                throw new IllegalArgumentException("Wrong number of size values");
            }
            shape.setSizes(sizes);
            shape.checkSize();

            shape.setFill(Color.web(parts[parts.length - 3]));
            shape.setStroke(Color.web(parts[parts.length - 2]));
            double strokeWidth = readNumber(parts[parts.length - 1]);
            if (strokeWidth <= 0) {
                throw new InvalidShapeException("Stroke width must be bigger than zero.");
            }
            shape.setStrokeWidth(strokeWidth);
            return shape;
        } catch (IllegalArgumentException | InvalidShapeException e) {
            throw new DrawingFileException("Bad line " + lineNumber + " in the file", e);
        }
    }

    private double readNumber(String text) {
        double number = Double.parseDouble(text);
        if (!Double.isFinite(number)) {
            throw new NumberFormatException("Not a normal number: " + text);
        }
        return number;
    }
}
