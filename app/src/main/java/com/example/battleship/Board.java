package com.example.battleship;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Board {
    /**
     * Результат выстрела по клетке.
     */
    public enum ShotResult {
        MISS,
        HIT,
        SUNK,
        ALREADY_SHOT
    }
    public static final int BOARD_SIZE = 10;
    public static final int[] SHIP_SIZES = {4, 3, 3, 2, 2, 2, 1, 1, 1, 1}; // Классическая расстановка

    private int[][] grid; // 0 - пусто, 1 - корабль, 2 - промах, 3 - попадание
    private List<Ship> ships;

    public Board() {
        grid = new int[BOARD_SIZE][BOARD_SIZE];
        ships = new ArrayList<>();
        initializeGrid();
    }

    private void initializeGrid() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                grid[i][j] = 0; // Инициализируем все клетки как пустые
            }
        }
    }

    // Размещение кораблей случайным образом (для AI и начала игры для игрока)
    public void placeShipsRandomly() {
        ships.clear();
        initializeGrid(); // Очищаем поле перед новой расстановкой
        Random random = new Random();

        for (int shipSize : SHIP_SIZES) {
            boolean placed = false;
            while (!placed) {
                int x = random.nextInt(BOARD_SIZE);
                int y = random.nextInt(BOARD_SIZE);
                boolean horizontal = random.nextBoolean();

                if (canPlaceShip(x, y, shipSize, horizontal)) {
                    placeShip(x, y, shipSize, horizontal);
                    placed = true;
                }
            }
        }
    }

    // Проверка, можно ли разместить корабль в данной позиции
    public boolean canPlaceShip(int startX, int startY, int size, boolean horizontal) {
        if (horizontal) {
            if (startX + size > BOARD_SIZE) return false;
            for (int i = startX - 1; i < startX + size + 1; i++) {
                for (int j = startY - 1; j < startY + 2; j++) {
                    if (i >= 0 && i < BOARD_SIZE && j >= 0 && j < BOARD_SIZE) {
                        if (grid[j][i] == 1) return false; // Проверяем клетку и область вокруг
                    }
                }
            }
        } else {
            if (startY + size > BOARD_SIZE) return false;
            for (int i = startY - 1; i < startY + size + 1; i++) {
                for (int j = startX - 1; j < startX + 2; j++) {
                    if (i >= 0 && i < BOARD_SIZE && j >= 0 && j < BOARD_SIZE) {
                        if (grid[i][j] == 1) return false;
                    }
                }
            }
        }
        return true;
    }

    // Размещение корабля на поле
    public void placeShip(int startX, int startY, int size, boolean horizontal) {
        Ship ship = new Ship(size, horizontal);
        List<int[]> coords = new ArrayList<>();

        if (horizontal) {
            for (int i = startX; i < startX + size; i++) {
                grid[startY][i] = 1;
                coords.add(new int[]{i, startY});
            }
        } else {
            for (int i = startY; i < startY + size; i++) {
                grid[i][startX] = 1;
                coords.add(new int[]{startX, i});
            }
        }
        ship.setCoordinates(coords);
        ships.add(ship);
    }

    // Обработка выстрела по полю.
    public ShotResult shootAt(int x, int y) {
        if (grid[y][x] == 2 || grid[y][x] == 3) {
            return ShotResult.ALREADY_SHOT;
        }

        if (grid[y][x] == 0) { // Промах
            grid[y][x] = 2;
            return ShotResult.MISS;
        } else if (grid[y][x] == 1) { // Попадание
            grid[y][x] = 3;
            // Находим корабль и наносим урон
            for (Ship ship : ships) {
                for (int[] coord : ship.getCoordinates()) {
                    if (coord[0] == x && coord[1] == y) {
                        ship.hit();
                        if (ship.isSunk()) {
                            markAroundSunkShip(ship);
                            return ShotResult.SUNK;
                        }
                        return ShotResult.HIT;
                    }
                }
            }
        }
        return ShotResult.MISS;
    }

    /**
     * Отмечаем клетки вокруг потопленного корабля как промахи, чтобы AI и игрок
     * не стреляли туда повторно и визуально видели контур корабля.
     */
    private void markAroundSunkShip(Ship ship) {
        for (int[] coord : ship.getCoordinates()) {
            int x = coord[0];
            int y = coord[1];
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    int nx = x + dx;
                    int ny = y + dy;
                    if (nx >= 0 && nx < BOARD_SIZE && ny >= 0 && ny < BOARD_SIZE) {
                        if (grid[ny][nx] == 0) {
                            grid[ny][nx] = 2;
                        }
                    }
                }
            }
        }
    }

    // Проверяем, все ли корабли на поле потоплены
    public boolean allShipsSunk() {
        for (Ship ship : ships) {
            if (!ship.isSunk()) {
                return false;
            }
        }
        return true;
    }

    // --- Getters ---
    public int[][] getGrid() {
        return grid;
    }

    public List<Ship> getShips() {
        return ships;
    }

    // Возвращает корабль в заданной клетке или null
    public Ship getShipAt(int x, int y) {
        for (Ship ship : ships) {
            for (int[] coord : ship.getCoordinates()) {
                if (coord[0] == x && coord[1] == y) {
                    return ship;
                }
            }
        }
        return null;
    }

    // Удаляет корабль с поля (используется на этапе расстановки)
    public void removeShip(Ship ship) {
        if (ship == null) return;
        for (int[] coord : ship.getCoordinates()) {
            int x = coord[0];
            int y = coord[1];
            if (y >= 0 && y < BOARD_SIZE && x >= 0 && x < BOARD_SIZE) {
                grid[y][x] = 0;
            }
        }
        ships.remove(ship);
    }
}
