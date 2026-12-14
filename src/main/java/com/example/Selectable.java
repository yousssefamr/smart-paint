package com.example;

public interface Selectable {
    boolean isSelected();
    void setSelected(boolean selected);
    boolean contains(double px, double py);
}
