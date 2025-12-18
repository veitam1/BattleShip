package com.example.battleship;

public class Game {
    public enum GameState {
        SETUP,
        PLAYER_TURN,
        AI_TURN,
        GAME_OVER
    }

    private Board playerBoard;
    private Board aiBoard;
    private AIPlayer aiPlayer;
    private GameState currentState;
    private boolean playerPlacementDone;

    public Game() {
        this(true);
    }

    public Game(boolean autoPlacePlayerShips) {
        playerBoard = new Board();
        aiBoard = new Board();

        // Расставляем корабли
        if (autoPlacePlayerShips) {
            playerBoard.placeShipsRandomly();
            playerPlacementDone = true;
            currentState = GameState.PLAYER_TURN;
        } else {
            playerPlacementDone = false;
            currentState = GameState.SETUP;
        }

        aiBoard.placeShipsRandomly();

        // Создаем AI после создания доски игрока
        aiPlayer = new AIPlayer(playerBoard);
    }

    public Board.ShotResult playerShootAt(int x, int y) {
        if (currentState != GameState.PLAYER_TURN || isGameOver()) {
            return Board.ShotResult.ALREADY_SHOT;
        }

        Board.ShotResult result = aiBoard.shootAt(x, y);

        if (aiBoard.allShipsSunk()) {
            currentState = GameState.GAME_OVER;
        } else if (result == Board.ShotResult.MISS) {
            currentState = GameState.AI_TURN;
        }

        return result;
    }

    /**
     * Ход AI до первого промаха или конца игры. Возвращает последовательность
     * сделанных выстрелов, чтобы UI мог показать результат.
     */
    public java.util.List<AIPlayer.MoveResult> aiTurn() {
        java.util.List<AIPlayer.MoveResult> moves = new java.util.ArrayList<>();
        if (currentState != GameState.AI_TURN || isGameOver()) return moves;

        boolean keepShooting = true;
        while (keepShooting && !isGameOver()) {
            AIPlayer.MoveResult move = aiPlayer.makeMove();
            moves.add(move);

            if (playerBoard.allShipsSunk()) {
                currentState = GameState.GAME_OVER;
                break;
            }

            if (move.result == Board.ShotResult.MISS) {
                keepShooting = false;
                currentState = GameState.PLAYER_TURN;
            }
        }
        return moves;
    }

    public boolean canPlacePlayerShip(int x, int y, int size, boolean horizontal) {
        return currentState == GameState.SETUP && playerBoard.canPlaceShip(x, y, size, horizontal);
    }

    public boolean placePlayerShip(int x, int y, int size, boolean horizontal) {
        if (!canPlacePlayerShip(x, y, size, horizontal)) return false;
        playerBoard.placeShip(x, y, size, horizontal);
        return true;
    }

    public void startBattleIfReady(boolean allShipsPlaced) {
        if (currentState == GameState.SETUP && allShipsPlaced) {
            playerPlacementDone = true;
            currentState = GameState.PLAYER_TURN;
        }
    }

    public GameState getCurrentState() {
        return currentState;
    }

    public Board getPlayerBoard() {
        return playerBoard;
    }

    public Board getAiBoard() {
        return aiBoard;
    }

    public boolean isPlayerPlacementDone() {
        return playerPlacementDone;
    }

    public boolean isGameOver() {
        return currentState == GameState.GAME_OVER;
    }

    public boolean isPlayerWinner() {
        return isGameOver() && aiBoard.allShipsSunk();
    }
}