package com.example;

import javafx.application.Application;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.io.File;
import java.util.ArrayList;

public class SmartPaintApp extends Application {
    private final Drawing drawing = new Drawing();
    private final TextLabel title = new TextLabel("Hello World", 10, 20);
    private final File file = new File("drawing.txt");

    private ShapeType currentType = ShapeType.CIRCLE;
    private Tool currentTool = Tool.DRAW;

    private Shape newShape;
    private Movable moving;
    private double startX;
    private double startY;

    private final Canvas canvas = new Canvas(1200, 600);
    private final Label status = new Label("Tool: Draw, Shape: Circle");
    private final ColorPicker fillPicker = new ColorPicker(Color.YELLOW);
    private final ColorPicker strokePicker = new ColorPicker(Color.BLACK);
    private final TextField factorField = new TextField("1.5");

    @Override
    public void start(Stage primaryStage) {
        HBox toolbar = new HBox(4);

        // one button for every shape type
        for (ShapeType type : ShapeType.values()) {
            Button button = new Button(type.getLabel());
            button.setOnAction(_ -> {
                try {
                    currentType = type;
                    currentTool = Tool.DRAW;
                    status.setText("Tool: Draw, Shape: " + type.getLabel());
                } catch (RuntimeException ex) {
                    showError(ex);
                } finally {
                    finishEvent();
                }
            });
            toolbar.getChildren().add(button);
        }

        // one button for every tool
        for (Tool tool : Tool.values()) {
            Button button = new Button(tool.getLabel());
            button.setOnAction(_ -> {
                try {
                    currentTool = tool;
                    status.setText("Tool: " + tool.getLabel());
                } catch (RuntimeException ex) {
                    showError(ex);
                } finally {
                    finishEvent();
                }
            });
            toolbar.getChildren().add(button);
        }

        fillPicker.setPrefWidth(60);
        strokePicker.setPrefWidth(60);
        factorField.setPrefColumnCount(3);
        factorField.setOnAction(_ -> {
            try {
                Resizable target = getSelectedShape();
                double factor = Double.parseDouble(factorField.getText().trim());
                target.resize(factor);
                status.setText("Resized by " + factor);
            } catch (NumberFormatException ex) {
                status.setText("Error: the factor must be a number.");
            } catch (ShapeNotSelectedException | InvalidShapeException ex) {
                showError(ex);
            } finally {
                finishEvent();
            }
        });

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(_ -> {
            try {
                Shape shape = getSelectedShape();
                drawing.remove(shape);
                status.setText("Deleted " + shape);
            } catch (ShapeNotSelectedException ex) {
                showError(ex);
            } finally {
                finishEvent();
            }
        });

        Button saveButton = new Button("Save");
        saveButton.setOnAction(_ -> {
            try {
                drawing.save(file);
                status.setText("Saved to " + file.getName());
            } catch (DrawingFileException ex) {
                showError(ex);
            } finally {
                finishEvent();
            }
        });

        Button openButton = new Button("Open");
        openButton.setOnAction(_ -> {
            try {
                ArrayList<String> errors = drawing.open(file);
                if (errors.isEmpty()) {
                    status.setText("Opened " + file.getName());
                } else {
                    status.setText("Opened, but there an error: " + String.join(", ", errors));
                }
            } catch (DrawingFileException ex) {
                showError(ex);
            } finally {
                finishEvent();
            }
        });

        toolbar.getChildren().addAll(
                new Label("Fill"), fillPicker,
                new Label("Outline"), strokePicker,
                new Label("Factor"), factorField,
                deleteButton, saveButton, openButton
        );

        canvas.setOnMousePressed(e -> {
            try {
                startX = e.getX();
                startY = e.getY();

                if (currentTool == Tool.DRAW) {
                    drawing.select(null);
                    newShape = currentType.create(startX, startY);
                    newShape.setFill(fillPicker.getValue());
                    newShape.setStroke(strokePicker.getValue());
                } else if ((currentTool == Tool.MOVE || currentTool == Tool.RECOLOR)
                        && title.contains(startX, startY)) {
                    // Handle moving or changing color for text
                    if (currentTool == Tool.MOVE) {
                        moving = title;
                        canvas.setCursor(Cursor.CLOSED_HAND);
                    } else {
                        Colorable target = title;
                        target.setFill(fillPicker.getValue());
                        target.setStroke(strokePicker.getValue());
                        status.setText("Title recolored");
                    }
                } else {
                    // Handle selecting or moving or resizing or changing color for shape
                    drawing.select(drawing.findShapeAt(startX, startY));

                    if (currentTool == Tool.SELECT) {
                        Shape shape = drawing.getSelected();
                        if (shape == null) {
                            status.setText("Nothing selected");
                        } else {
                            status.setText("Selected " + shape + ", area " + (int) shape.area());
                        }
                    } else if (currentTool == Tool.MOVE) {
                        moving = getSelectedShape();
                    } else if (currentTool == Tool.RESIZE) {
                        Resizable target = getSelectedShape();
                        target.resize(Double.parseDouble(factorField.getText().trim()));
                        status.setText("Resized");
                    } else if (currentTool == Tool.RECOLOR) {
                        Colorable target = getSelectedShape();
                        target.setFill(fillPicker.getValue());
                        target.setStroke(strokePicker.getValue());
                        status.setText("Recolored");
                    }
                }
            } catch (NumberFormatException ex) {
                status.setText("Error: the factor must be a number.");
            } catch (ShapeNotSelectedException | InvalidShapeException ex) {
                showError(ex);
            } finally {
                finishEvent();
            }
        });

        canvas.setOnMouseDragged(e -> {
            try {
                if (newShape != null) {
                    newShape.stretch(startX, startY, e.getX(), e.getY());
                } else if (moving != null) {
                    moving.moveBy(e.getX() - startX, e.getY() - startY);
                    startX = e.getX();
                    startY = e.getY();
                }
            } catch (RuntimeException ex) {
                showError(ex);
            } finally {
                finishEvent();
            }
        });

        canvas.setOnMouseReleased(e -> {
            try {
                if (newShape != null) {
                    newShape.stretch(startX, startY, e.getX(), e.getY());
                    newShape.checkSize();
                    drawing.add(newShape);
                    int count = drawing.getLayer(newShape.getType()).size();
                    status.setText("Added " + newShape + " (" + count + " of this type)");
                }
            } catch (InvalidShapeException ex) {
                showError(ex);
            } finally {
                newShape = null;
                moving = null;
                finishEvent();
            }
        });

        BorderPane pane = new BorderPane();
        pane.setTop(toolbar);
        pane.setCenter(canvas);
        pane.setBottom(status);

        redraw();
        primaryStage.setScene(new Scene(pane));
        primaryStage.setTitle("SmartPaint");
        primaryStage.show();
    }

    private Shape getSelectedShape() {
        Shape shape = drawing.getSelected();
        if (shape == null) {
            throw new ShapeNotSelectedException("Please select a shape first.");
        }
        return shape;
    }

    private void showError(Exception ex) {
        status.setText("Error: " + ex.getMessage());
    }

    private void finishEvent() {
        if (moving == null) {
            canvas.setCursor(Cursor.DEFAULT);
        }
        redraw();
    }

    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (Shape shape : drawing.getShapes()) {
            shape.draw(gc);
        }
        if (newShape != null) {
            newShape.draw(gc);
        }
        title.draw(gc);
    }

    public static void main(String[] args) {
        Application.launch(args);
    }
}
