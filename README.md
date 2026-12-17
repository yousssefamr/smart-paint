# 🎨 Smart Paint

> A lightweight desktop paint application built with **Java** and **JavaFX** 🖥️

Smart Paint is a simple, clean drawing app that lets you create, select, move, resize, and recolor shapes on a canvas — all with a layer-based document model and plain-text file persistence.

---

## ✨ Features

- 🟢 **Shapes** — draw `Circle`, `Rectangle`, `Line`, `Triangle`, and `Ellipse`
- 🖱️ **Tools** — `Draw`, `Select`, `Move`, `Resize`, and `Recolor` modes
- ➕ **Layers** — manage shapes on separate layers for full drawing-order control
- 📝 **Text** — add text labels to your drawings
- 🎯 **Selection** — select, move, and resize individual shapes
- 💾 **Persistence** — save and load drawings as plain-text files
- 🧱 **Clean architecture** — strategy-based shape factory (`ShapeType`), interfaces (`Movable`, `Resizable`, `Colorable`, `Selectable`), and custom exceptions for invalid operations

---

## 🔧 Tech Stack

| Technology | Purpose |
|---|---|
| ☕ Java 25 | Core language |
| 🎯 JavaFX 21 | GUI toolkit (`javafx-controls`) |
| 📦 Maven | Build & dependency management |

---

## 🚀 Getting Started

### Requirements

- ⚙️ JDK **25** (or newer)
- 📦 [Maven](https://maven.apache.org/) **3.6+**

### Clone the project

```bash
git clone <repository-url>
cd smart-paint
```

### Run the app

```bash
mvn clean javafx:run
```

The `javafx-maven-plugin` is pre-configured with the main class `com.example.SmartPaintApp`, so a single command is all you need to launch the window. 🖱️

---

## 📁 Project Structure

```
smart-paint/
├── pom.xml                     # Maven build config (JavaFX plugin)
├── drawing.txt                 # Sample drawing file
└── src/main/java/com/example/
    ├── SmartPaintApp.java      # 🎬 JavaFX application entry point
    ├── Launcher.java           # 🚪 Plain main() wrapper
    ├── Drawing.java            # 🖼️ The canvas document (shapes list + save/load)
    ├── Layer.java              # 📚 Drawing layers
    ├── Shape.java              # 🔷 Base shape class
    ├── ShapeType.java          # ⚙️ Shape factory enum (Circle, Rectangle, ...)
    ├── Tool.java               # 🛠️ Tool enum (Draw, Select, Move, ...)
    ├── CircleShape.java        # ⭕
    ├── RectangleShape.java     # ⬜
    ├── LineShape.java          # ➰
    ├── TriangleShape.java      # 🔺
    ├── EllipseShape.java       # 🥚
    ├── TextLabel.java          # 📝
    ├── Movable.java            # ✋ Interface
    ├── Resizable.java          # ↔️ Interface
    ├── Colorable.java          # 🌈 Interface
    ├── Selectable.java         # 🎯 Interface
    ├── DrawingFileException.java
    ├── InvalidShapeException.java
    └── ShapeNotSelectedException.java
```

---

## 📖 How It Works

1. **Pick a tool** from the toolbar — the app state changes accordingly 🛠️
2. **Draw** shapes by clicking and dragging on the canvas 🖌️
3. **Select** a shape, then **move**, **resize**, or **recolor** it with the corresponding tools 🎨
4. **Save / load** drawings to/from `.txt` files — the format is plain text and human-readable 😊

Drawing order is preserved: shapes are stored in a list in the order they were added, so later shapes render on top of earlier ones.

---

## 🏃 Build

```bash
mvn clean package
```

---

## 📄 License

This project is released as-is for personal/educational use. © com.example
