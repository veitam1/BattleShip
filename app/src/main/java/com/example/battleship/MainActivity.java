package com.example.battleship;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.battleship.Board.ShotResult;

import java.util.ArrayList;
import java.util.List;


public class MainActivity extends AppCompatActivity {

    private Game game;
    private PlayerBoardView playerBoardView;
    private AIBoardView aiBoardView;
    private TextView textViewStatus;
    private Button buttonNewGame;
    private Button buttonToggleOrientation;

    private boolean placementMode;
    private boolean horizontalPlacement = true;
    private List<Integer> remainingShipSizes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupGame();
        setupClickListeners();
    }

    private void initViews() {
        playerBoardView = findViewById(R.id.playerBoardView);
        aiBoardView = findViewById(R.id.aiBoardView);
        textViewStatus = findViewById(R.id.textViewStatus);
        buttonNewGame = findViewById(R.id.buttonNewGame);
        buttonToggleOrientation = findViewById(R.id.buttonToggleOrientation);
    }

    private void setupGame() {
        // Создаем новую игру в режиме ручной расстановки
        game = new Game(false);

        // Режим расстановки
        placementMode = true;
        horizontalPlacement = true;
        remainingShipSizes = new ArrayList<>();
        for (int size : Board.SHIP_SIZES) {
            remainingShipSizes.add(size);
        }
        updateOrientationButton();
        textViewStatus.setText(getPlacementMessage());

        // Устанавливаем доски в View
        playerBoardView.setBoard(game.getPlayerBoard(), false);
        aiBoardView.setBoard(game.getAiBoard(), true);

        updateGameStatus();
    }

    private void setupClickListeners() {
        // Размещение кораблей игроком
        playerBoardView.setOnCellClickListener((x, y) -> {
            if (!placementMode) return;

            int cellState = game.getPlayerBoard().getGrid()[y][x];

            // Удаление уже размещенного корабля
            if (cellState == 1) {
                Ship ship = game.getPlayerBoard().getShipAt(x, y);
                if (ship != null) {
                    game.getPlayerBoard().removeShip(ship);
                    remainingShipSizes.add(0, ship.getSize());
                    playerBoardView.invalidate();
                    textViewStatus.setText("Корабль снят. " + getPlacementMessage());
                }
                return;
            }

            // Размещение нового корабля
            if (remainingShipSizes.isEmpty()) return;
            int size = remainingShipSizes.get(0);
            if (game.placePlayerShip(x, y, size, horizontalPlacement)) {
                remainingShipSizes.remove(0);
                playerBoardView.invalidate();
                if (remainingShipSizes.isEmpty()) {
                    placementMode = false;
                    game.startBattleIfReady(true);
                    textViewStatus.setText("Корабли расставлены. Ваш ход!");
                } else {
                    textViewStatus.setText(getPlacementMessage());
                }
            } else {
                textViewStatus.setText("Нельзя разместить корабль здесь. Попробуйте другое место.");
            }
        });

        // Обработка нажатия на поле AI
        aiBoardView.setOnCellClickListener((x, y) -> {
            if (placementMode) {
                textViewStatus.setText("Сначала разместите все свои корабли.");
                return;
            }

            if (game.isGameOver()) {
                textViewStatus.setText("Игра окончена. Нажмите 'Новая игра'");
                return;
            }

            if (game.getCurrentState() != Game.GameState.PLAYER_TURN) {
                textViewStatus.setText("Сейчас ход противника...");
                return;
            }

            handlePlayerShot(x, y);
        });

        // Переключение ориентации при расстановке
        buttonToggleOrientation.setOnClickListener(v -> {
            horizontalPlacement = !horizontalPlacement;
            updateOrientationButton();
            if (placementMode) {
                textViewStatus.setText(getPlacementMessage());
            }
        });

        // Кнопка "Новая игра"
        buttonNewGame.setOnClickListener(v -> {
            setupGame();
            textViewStatus.setText(getPlacementMessage());
        });
    }

    private String getPlacementMessage() {
        if (remainingShipSizes == null || remainingShipSizes.isEmpty()) {
            return "Все корабли расставлены.";
        }
        int size = remainingShipSizes.get(0);
        String orientation = horizontalPlacement ? "горизонтально" : "вертикально";
        return "Расставьте корабли. Сейчас корабль на " + size + " клеток (" + orientation + ")";
    }

    private void updateOrientationButton() {
        String text = horizontalPlacement ? "Ориентация: горизонтально" : "Ориентация: вертикально";
        buttonToggleOrientation.setText(text);
    }

    private void handlePlayerShot(int x, int y) {
        ShotResult result = game.playerShootAt(x, y);

        if (result == ShotResult.ALREADY_SHOT) {
            textViewStatus.setText("Сюда уже стреляли. Выберите другую клетку.");
            return;
        }

        // После каждого хода обновляем отображение
        playerBoardView.invalidate();
        aiBoardView.invalidate();

        if (game.isGameOver()) {
            showGameOver();
            return;
        }

        switch (result) {
            case HIT:
                textViewStatus.setText("Попадание! Стреляйте снова.");
                break;
            case SUNK:
                textViewStatus.setText("Корабль потоплен! Стреляйте снова.");
                break;
            case MISS:
                textViewStatus.setText("Промах. Ход противника...");
                handleAiTurn();
                break;
        }
    }

    private void handleAiTurn() {
        StringBuilder statusBuilder = new StringBuilder("Ход противника: ");
        for (AIPlayer.MoveResult move : game.aiTurn()) {
            switch (move.result) {
                case HIT:
                    statusBuilder.append("Попадание! ");
                    break;
                case SUNK:
                    statusBuilder.append("Корабль потоплен! ");
                    break;
                case MISS:
                    statusBuilder.append("Промах. Ваш ход.");
                    break;
            }
        }

        // Обновляем доски после хода AI
        playerBoardView.invalidate();
        aiBoardView.invalidate();

        if (game.isGameOver()) {
            showGameOver();
        } else {
            textViewStatus.setText(statusBuilder.toString().trim());
        }
    }

    private void showGameOver() {
        if (game.isPlayerWinner()) {
            textViewStatus.setText("Вы выиграли! Нажмите 'Новая игра'");
        } else {
            textViewStatus.setText("Вы проиграли. Нажмите 'Новая игра'");
        }
    }

    private void updateGameStatus() {
        if (placementMode) {
            textViewStatus.setText(getPlacementMessage());
            return;
        }

        if (game.isGameOver()) {
            showGameOver();
        } else {
            textViewStatus.setText("Ваш ход. Стреляйте по полю противника.");
        }
    }
}