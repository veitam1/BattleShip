package com.example.battleship;

import java.util.ArrayList;
import java.util.List;

public class Ship {
    private int size;        // Размер корабля (1-4)
    private boolean horizontal; // Ориентация: true - горизонтальная, false - вертикальная
    private int health;      // Текущее "здоровье" корабля (изначально равно size)
    private List<int[]> coordinates; // Список координат {x, y}, которые занимает корабль

    public Ship(int size, boolean horizontal) {
        this.size = size;
        this.horizontal = horizontal;
        this.health = size;
        this.coordinates = new ArrayList<>();
    }

    // Проверяем, потоплен ли корабль
    public boolean isSunk() {
        return health <= 0;
    }

    // Обработка попадания в корабль
    public void hit() {
        if (health > 0) {
            health--;
        }
    }

    // --- Getters and Setters ---
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public boolean isHorizontal() { return horizontal; }
    public void setHorizontal(boolean horizontal) { this.horizontal = horizontal; }

    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }

    public List<int[]> getCoordinates() { return coordinates; }
    public void setCoordinates(List<int[]> coordinates) { this.coordinates = coordinates; }
}