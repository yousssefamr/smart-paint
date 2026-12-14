package com.example;

import java.util.ArrayList;

// a generic class: T can be Shape or any subclass of Shape
public class Layer<T extends Shape> {
    private ArrayList<T> items = new ArrayList<>();

    public void add(T item) {
        items.add(item);
    }

    public T get(int index) {
        return items.get(index);
    }

    public int size() {
        return items.size();
    }

    public ArrayList<T> getAll() {
        return items;
    }
}
