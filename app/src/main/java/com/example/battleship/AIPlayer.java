package com.example.battleship;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

public class AIPlayer {
    private Board playerBoard;
    private Random random;
    private Deque<int[]> targets; // Очередь соседних клеток после попадания

    public static class MoveResult {
        public final int x;
        public final int y;
        public final Board.ShotResult result;

        public MoveResult(int x, int y, Board.ShotResult result) {
            this.x = x;
            this.y = y;
            this.result = result;
        }
    }

    public AIPlayer(Board playerBoard) {
        this.playerBoard = playerBoard;
        this.random = new Random();
        this.targets = new ArrayDeque<>();
    }

    /**
     * Делает выстрел по доске игрока. AI пытается добить корабли, стреляя рядом
     * с последним попаданием. Возвращает информацию о сделанном выстреле.
     */
    public MoveResult makeMove() {
        int[] cell = chooseTarget();
        int x = cell[0];
        int y = cell[1];

        Board.ShotResult result = playerBoard.shootAt(x, y);

        if (result == Board.ShotResult.HIT || result == Board.ShotResult.SUNK) {
            addNeighboursToQueue(x, y);
            if (result == Board.ShotResult.SUNK) {
                targets.clear();
            }
        }

        return new MoveResult(x, y, result);
    }

    /**
     * Выбираем клетку для выстрела: сначала из очереди «интересных» целей,
     * затем случайную свободную клетку.
     */
    private int[] chooseTarget() {
        while (!targets.isEmpty()) {
            int[] candidate = targets.pollFirst();
            int cx = candidate[0];
            int cy = candidate[1];
            int state = playerBoard.getGrid()[cy][cx];
            if (state == 0 || state == 1) {
                return candidate;
            }
        }

        int x, y, attempts = 0;
        do {
            x = random.nextInt(Board.BOARD_SIZE);
            y = random.nextInt(Board.BOARD_SIZE);
            attempts++;
        } while ((playerBoard.getGrid()[y][x] == 2 || playerBoard.getGrid()[y][x] == 3) && attempts < 200);

        return new int[]{x, y};
    }

    /**
     * Добавляем соседние клетки вокруг попадания, чтобы попытаться добить корабль.
     */
    private void addNeighboursToQueue(int x, int y) {
        List<int[]> neighbours = new ArrayList<>();
        neighbours.add(new int[]{x + 1, y});
        neighbours.add(new int[]{x - 1, y});
        neighbours.add(new int[]{x, y + 1});
        neighbours.add(new int[]{x, y - 1});
        Collections.shuffle(neighbours, random);

        for (int[] n : neighbours) {
            int nx = n[0];
            int ny = n[1];
            if (nx >= 0 && nx < Board.BOARD_SIZE && ny >= 0 && ny < Board.BOARD_SIZE) {
                int state = playerBoard.getGrid()[ny][nx];
                if (state == 0 || state == 1) {
                    targets.addLast(new int[]{nx, ny});
                }
            }
        }
    }
}
