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
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.io.File;
import java.util.ArrayList;

public class SmartPaintApp extends Application {
    private Drawing drawing = new Drawing();
    private TextLabel title = new TextLabel("BrightKids SmartPaint", 10, 20);
    private File file = new File("drawing.txt");

    private ShapeType currentType = ShapeType.CIRCLE;
    private Tool currentTool = Tool.DRAW;

    private Shape newShape;      // the shape being drawn now
    private Movable moving;      // the object being dragged now
    private double startX;
    private double startY;
    private double lastX;
    private double lastY;

    private Canvas canvas = new Canvas(1200, 600);
    private Label status = new Label("Tool: Draw, Shape: Circle");
    private ColorPicker fillPicker = new ColorPicker(Color.YELLOW);
    private ColorPicker strokePicker = new ColorPicker(Color.BLACK);
    private TextField factorField = new TextField("1.5");

    @Override
    public void start(Stage primaryStage) {
        HBox toolbar = new HBox(4);

        // one button for every shape type
        for (ShapeType type : ShapeType.values()) {
            Button button = new Button(type.getLabel());
            button.setOnAction(e -> chooseShape(type));
            toolbar.getChildren().add(button);
        }

        // one button for every tool
        for (Tool tool : Tool.values()) {
            Button button = new Button(tool.getLabel());
            button.setOnAction(e -> chooseTool(tool));
            toolbar.getChildren().add(button);
        }

        fillPicker.setPrefWidth(60);
        strokePicker.setPrefWidth(60);
        factorField.setPrefColumnCount(3);
        factorField.setOnAction(e -> resizeSelected());   // Enter key

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> deleteSelected());
        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> saveDrawing());
        Button openButton = new Button("Open");
        openButton.setOnAction(e -> openDrawing());

        toolbar.getChildren().addAll(new Label("Fill"), fillPicker,
                new Label("Outline"), strokePicker,
                new Label("Factor"), factorField,
                deleteButton, saveButton, openButton);

        canvas.setOnMousePressed(e -> mousePressed(e));
        canvas.setOnMouseDragged(e -> mouseDragged(e));
        canvas.setOnMouseReleased(e -> mouseReleased(e));

        BorderPane pane = new BorderPane();
        pane.setTop(toolbar);
        pane.setCenter(canvas);
        pane.setBottom(status);

        redraw();
        primaryStage.setScene(new Scene(pane));
        primaryStage.setTitle("SmartPaint");
        primaryStage.show();
    }

    // ---------- toolbar handlers ----------
    private void chooseShape(ShapeType type) {
        try {
            currentType = type;
            currentTool = Tool.DRAW;
            status.setText("Tool: Draw, Shape: " + type.getLabel());
        } catch (RuntimeException ex) {
            showError(ex);
        } finally {
            finishEvent();
        }
    }

    private void chooseTool(Tool tool) {
        try {
            currentTool = tool;
            status.setText("Tool: " + tool.getLabel());
        } catch (RuntimeException ex) {
            showError(ex);
        } finally {
            finishEvent();
        }
    }

    private void resizeSelected() {
        try {
            Resizable target = requireSelected();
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
    }

    private void deleteSelected() {
        try {
            Shape shape = requireSelected();
            drawing.remove(shape);
            status.setText("Deleted " + shape);
        } catch (ShapeNotSelectedException ex) {
            showError(ex);
        } finally {
            finishEvent();
        }
    }

    private void saveDrawing() {
        try {
            drawing.save(file);
            status.setText("Saved to " + file.getName());
        } catch (DrawingFileException ex) {
            showError(ex);
        } finally {
            finishEvent();
        }
    }

    private void openDrawing() {
        try {
            ArrayList<String> errors = drawing.open(file);
            if (errors.isEmpty()) {
                status.setText("Opened " + file.getName());
            } else {
                status.setText("Opened, skipped: " + String.join(", ", errors));
            }
        } catch (DrawingFileException ex) {
            showError(ex);
        } finally {
            finishEvent();
        }
    }

    // ---------- mouse handlers ----------
    private void mousePressed(MouseEvent e) {
        try {
            startX = e.getX();
            startY = e.getY();
            lastX = startX;
            lastY = startY;

            if (currentTool == Tool.DRAW) {
                drawing.select(null);
                newShape = currentType.create(startX, startY);
                newShape.setFill(fillPicker.getValue());
                newShape.setStroke(strokePicker.getValue());
            } else if ((currentTool == Tool.MOVE || currentTool == Tool.RECOLOR)
                    && title.contains(startX, startY)) {
                useTitle();
            } else {
                useShapeAt(startX, startY);
            }
        } catch (NumberFormatException ex) {
            status.setText("Error: the factor must be a number.");
        } catch (ShapeNotSelectedException | InvalidShapeException ex) {
            showError(ex);
        } finally {
            finishEvent();
        }
    }

    // the title is not a shape: we use it as Movable or Colorable
    private void useTitle() {
        if (currentTool == Tool.MOVE) {
            moving = title;
            canvas.setCursor(Cursor.CLOSED_HAND);
        } else {
            Colorable target = title;
            target.setFill(fillPicker.getValue());
            target.setStroke(strokePicker.getValue());
            status.setText("Title recolored");
        }
    }

    private void useShapeAt(double x, double y) throws InvalidShapeException {
        drawing.select(drawing.findShapeAt(x, y));

        if (currentTool == Tool.SELECT) {
            Shape shape = drawing.getSelected();
            if (shape == null) {
                status.setText("Nothing selected");
            } else {
                status.setText("Selected " + shape + ", area " + (int) shape.area());
            }
        } else if (currentTool == Tool.MOVE) {
            moving = requireSelected();
        } else if (currentTool == Tool.RESIZE) {
            Resizable target = requireSelected();
            target.resize(Double.parseDouble(factorField.getText().trim()));
            status.setText("Resized");
        } else if (currentTool == Tool.RECOLOR) {
            Colorable target = requireSelected();
            target.setFill(fillPicker.getValue());
            target.setStroke(strokePicker.getValue());
            status.setText("Recolored");
        }
    }

    private void mouseDragged(MouseEvent e) {
        try {
            if (newShape != null) {
                newShape.stretch(startX, startY, e.getX(), e.getY());
            } else if (moving != null) {
                moving.moveBy(e.getX() - lastX, e.getY() - lastY);
                lastX = e.getX();
                lastY = e.getY();
            }
        } catch (RuntimeException ex) {
            showError(ex);
        } finally {
            finishEvent();
        }
    }

    private void mouseReleased(MouseEvent e) {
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
    }

    // ---------- helper methods ----------
    private Shape requireSelected() {
        Shape shape = drawing.getSelected();
        if (shape == null) {
            throw new ShapeNotSelectedException("Please select a shape first.");
        }
        return shape;
    }

    private void showError(Exception ex) {
        status.setText("Error: " + ex.getMessage());
    }

    // called in every finally block
    private void finishEvent() {
        if (moving == null) {
            canvas.setCursor(Cursor.DEFAULT);
        }
        redraw();
    }

    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // polymorphism: each shape runs its own draw()
        for (Shape shape : drawing.getShapes()) {
            shape.draw(gc);
        }
        if (newShape != null) {
            newShape.draw(gc);   // preview while dragging
        }
        title.draw(gc);
    }

    public static void main(String[] args) {
        Application.launch(args);
    }
}
