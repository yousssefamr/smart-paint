package com.example;

public enum ShapeType {
    CIRCLE("Circle") {
        @Override
        public Shape create(double x, double y) {
            return new CircleShape(x, y);
        }
    },
    RECTANGLE("Rectangle") {
        @Override
        public Shape create(double x, double y) {
            return new RectangleShape(x, y);
        }
    },
    LINE("Line") {
        @Override
        public Shape create(double x, double y) {
            return new LineShape(x, y);
        }
    },
    TRIANGLE("Triangle") {
        @Override
        public Shape create(double x, double y) {
            return new TriangleShape(x, y);
        }
    },
    ELLIPSE("Ellipse") {
        @Override
        public Shape create(double x, double y) {
            return new EllipseShape(x, y);
        }
    };

    private final String label;

    ShapeType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public abstract Shape create(double x, double y);
}
