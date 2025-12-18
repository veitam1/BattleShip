package com.example.battleship;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class BoardView extends View {
    private static final int BOARD_SIZE = 10;
    private Board board;
    private boolean isAiBoard;
    private OnCellClickListener cellClickListener;

    private Paint gridPaint;
    private Paint shipPaint;
    private Paint hitPaint;
    private Paint missPaint;
    private Paint textPaint;

    private float cellSize;
    private float boardSize;
    private float offsetX;
    private float offsetY;

    public interface OnCellClickListener {
        void onCellClick(int x, int y);
    }

    public BoardView(Context context) {
        super(context);
        init();
    }

    public BoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        gridPaint = new Paint();
        gridPaint.setColor(Color.BLACK);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(2);

        shipPaint = new Paint();
        shipPaint.setColor(Color.BLUE);

        hitPaint = new Paint();
        hitPaint.setColor(Color.RED);

        missPaint = new Paint();
        missPaint.setColor(Color.GRAY);

        textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(24);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setBoard(Board board, boolean isAiBoard) {
        this.board = board;
        this.isAiBoard = isAiBoard;
        invalidate();
    }

    public void setOnCellClickListener(OnCellClickListener listener) {
        this.cellClickListener = listener;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        boardSize = Math.min(w, h);
        cellSize = boardSize / BOARD_SIZE;
        offsetX = (w - boardSize) / 2f;
        offsetY = (h - boardSize) / 2f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (board == null) return;

        drawGrid(canvas);
        drawShipsAndShots(canvas);
    }

    private void drawGrid(Canvas canvas) {
        for (int i = 0; i <= BOARD_SIZE; i++) {
            // Vertical lines
            float x = i * cellSize;
            canvas.drawLine(offsetX + x, offsetY, offsetX + x, offsetY + boardSize, gridPaint);

            // Horizontal lines
            float y = i * cellSize;
            canvas.drawLine(offsetX, offsetY + y, offsetX + boardSize, offsetY + y, gridPaint);
        }
    }

    private void drawShipsAndShots(Canvas canvas) {
        for (int y = 0; y < BOARD_SIZE; y++) {
            for (int x = 0; x < BOARD_SIZE; x++) {
                float left = offsetX + x * cellSize;
                float top = offsetY + y * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;

                int cellState = board.getGrid()[y][x];

                switch (cellState) {
                    case 0: // Empty
                        break;
                    case 1: // Ship
                        if (!isAiBoard) {
                            canvas.drawRect(left, top, right, bottom, shipPaint);
                        }
                        break;
                    case 2: // Miss
                        canvas.drawRect(left, top, right, bottom, missPaint);
                        float missX = left + cellSize / 2;
                        float missY = top + cellSize / 2 - ((textPaint.descent() + textPaint.ascent()) / 2);
                        canvas.drawText("•", missX, missY, textPaint);
                        break;
                    case 3: // Hit
                        canvas.drawRect(left, top, right, bottom, hitPaint);
                        float hitX = left + cellSize / 2;
                        float hitY = top + cellSize / 2 - ((textPaint.descent() + textPaint.ascent()) / 2);
                        canvas.drawText("X", hitX, hitY, textPaint);
                        break;
                }
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN && cellClickListener != null) {
            float x = event.getX();
            float y = event.getY();

            if (x >= offsetX && x < offsetX + boardSize && y >= offsetY && y < offsetY + boardSize) {
                int cellX = (int) ((x - offsetX) / cellSize);
                int cellY = (int) ((y - offsetY) / cellSize);

                cellClickListener.onCellClick(cellX, cellY);
                return true;
            }
        }
        return super.onTouchEvent(event);
    }
}
