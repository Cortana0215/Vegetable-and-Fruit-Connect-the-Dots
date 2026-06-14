package com.example.fruitconnect;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameView extends View {
    private int ROWS = 10;
    private int COLS = 8;
    // We use a larger grid to allow paths around the edges
    private int[][] grid;
    private int cellWidth, cellHeight;
    private Point selectedPoint = null;
    private final Paint paint = new Paint();
    private int numFruitTypes = 12; 
    private final String[] fruitEmojis = {"🍎", "🍌", "🍇", "🍓", "🍉", "🍒", "🍍", "🥝", "🍊", "🍑", "🍐", "🍋"};
    private int offsetX, offsetY;
    
    public interface GameListener {
        void onScoreUpdated(int score);
        void onGameCleared();
    }
    
    private GameListener gameListener;
    private int score = 0;

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        // Default init
        initGame(4, 4, 4);
        paint.setAntiAlias(true);
    }

    public void setGameListener(GameListener listener) {
        this.gameListener = listener;
    }

    public void initGame(int r, int c, int types) {
        this.ROWS = r;
        this.COLS = c;
        this.numFruitTypes = types;
        this.grid = new int[ROWS + 2][COLS + 2];
        
        score = 0;
        selectedPoint = null;
        List<Integer> fruits = new ArrayList<>();
        int totalCells = ROWS * COLS;
        int totalPairs = totalCells / 2;
        for (int i = 0; i < totalPairs; i++) {
            int type = (i % numFruitTypes) + 1;
            fruits.add(type);
            fruits.add(type);
        }
        Collections.shuffle(fruits);

        int index = 0;
        for (int row = 1; row <= ROWS; row++) {
            for (int col = 1; col <= COLS; col++) {
                grid[row][col] = fruits.get(index++);
            }
        }

        if (getWidth() > 0) {
            updateOffsets(getWidth(), getHeight());
        }
        invalidate();
    }

    private void updateOffsets(int w, int h) {
        int availWidth = w / (COLS + 2);
        int availHeight = h / (ROWS + 2);
        int size = Math.min(availWidth, availHeight);
        cellWidth = size;
        cellHeight = size;
        offsetX = (w - (COLS + 2) * cellWidth) / 2;
        offsetY = (h - (ROWS + 2) * cellHeight) / 2;
    }

    public void shuffle() {
        List<Integer> remainingFruits = new ArrayList<>();
        for (int r = 1; r <= ROWS; r++) {
            for (int c = 1; c <= COLS; c++) {
                if (grid[r][c] > 0) {
                    remainingFruits.add(grid[r][c]);
                }
            }
        }
        Collections.shuffle(remainingFruits);
        int index = 0;
        for (int r = 1; r <= ROWS; r++) {
            for (int c = 1; c <= COLS; c++) {
                if (grid[r][c] > 0) {
                    grid[r][c] = remainingFruits.get(index++);
                }
            }
        }
        selectedPoint = null;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        updateOffsets(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.translate(offsetX, offsetY);
        for (int r = 1; r <= ROWS; r++) {
            for (int c = 1; c <= COLS; c++) {
                if (grid[r][c] > 0) {
                    drawFruit(canvas, r, c, grid[r][c]);
                }
            }
        }

        if (selectedPoint != null) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(Color.parseColor("#FFD600")); // Gold
            paint.setStrokeWidth(10);
            float left = selectedPoint.y * cellWidth + 5;
            float top = selectedPoint.x * cellHeight + 5;
            float right = (selectedPoint.y + 1) * cellWidth - 5;
            float bottom = (selectedPoint.x + 1) * cellHeight - 5;
            canvas.drawRoundRect(left, top, right, bottom, 15, 15, paint);
        }

        if (connectionPath != null && connectionPath.size() >= 2) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(Color.parseColor("#4CAF50")); // Green line
            paint.setStrokeWidth(12);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeCap(Paint.Cap.ROUND);

            for (int i = 0; i < connectionPath.size() - 1; i++) {
                Point p1 = connectionPath.get(i);
                Point p2 = connectionPath.get(i + 1);
                canvas.drawLine(p1.y * cellWidth + cellWidth / 2f, p1.x * cellHeight + cellHeight / 2f,
                        p2.y * cellWidth + cellWidth / 2f, p2.x * cellHeight + cellHeight / 2f, paint);
            }
        }
    }

    private void drawFruit(Canvas canvas, int r, int c, int type) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        float left = c * cellWidth + 8;
        float top = r * cellHeight + 8;
        float right = (c + 1) * cellWidth - 8;
        float bottom = (r + 1) * cellHeight - 8;
        canvas.drawRoundRect(left, top, right, bottom, 15, 15, paint);
        
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.LTGRAY);
        paint.setStrokeWidth(2);
        canvas.drawRoundRect(left, top, right, bottom, 15, 15, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setTextSize(cellWidth * 0.6f);
        paint.setTextAlign(Paint.Align.CENTER);
        String emoji = fruitEmojis[(type - 1) % fruitEmojis.length];
        
        Paint.FontMetrics fm = paint.getFontMetrics();
        float textY = r * cellHeight + cellHeight / 2f - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(emoji, c * cellWidth + cellWidth / 2f, textY, paint);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            performClick();
            int c = (int) ((event.getX() - offsetX) / cellWidth);
            int r = (int) ((event.getY() - offsetY) / cellHeight);

            if (r >= 1 && r <= ROWS && c >= 1 && c <= COLS && grid[r][c] > 0) {
                if (selectedPoint == null) {
                    selectedPoint = new Point(r, c);
                } else {
                    if (selectedPoint.x == r && selectedPoint.y == c) {
                        selectedPoint = null;
                    } else if (grid[r][c] == grid[selectedPoint.x][selectedPoint.y]) {
                        Point currentPoint = new Point(r, c);
                        List<Point> path = getConnectPath(selectedPoint, currentPoint);
                        if (path != null) {
                            connectionPath = path;
                            
                            grid[r][c] = 0;
                            grid[selectedPoint.x][selectedPoint.y] = 0;
                            score += 10;
                            if (gameListener != null) {
                                gameListener.onScoreUpdated(score);
                                if (isGameCleared()) {
                                    gameListener.onGameCleared();
                                }
                            }
                            selectedPoint = null;
                            
                            // Auto-clear path after 300ms
                            postDelayed(() -> {
                                connectionPath = null;
                                invalidate();
                            }, 300);
                        } else {
                            selectedPoint = currentPoint;
                        }
                    } else {
                        selectedPoint = new Point(r, c);
                    }
                }
                invalidate();
            }
        }
        return true;
    }

    private boolean isGameCleared() {
        for (int r = 1; r <= ROWS; r++) {
            for (int c = 1; c <= COLS; c++) {
                if (grid[r][c] > 0) return false;
            }
        }
        return true;
    }

    public Point[] findMatch() {
        for (int r1 = 1; r1 <= ROWS; r1++) {
            for (int c1 = 1; c1 <= COLS; c1++) {
                if (grid[r1][c1] == 0) continue;
                for (int r2 = 1; r2 <= ROWS; r2++) {
                    for (int c2 = 1; c2 <= COLS; c2++) {
                        if (r1 == r2 && c1 == c2) continue;
                        if (grid[r1][c1] == grid[r2][c2]) {
                            Point p1 = new Point(r1, c1);
                            Point p2 = new Point(r2, c2);
                            if (canConnect(p1, p2)) {
                                return new Point[]{p1, p2};
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    public void showHint() {
        Point[] match = findMatch();
        if (match != null) {
            // Briefly highlight the match
            selectedPoint = match[0];
            invalidate();
            // In a real app, you might want to flash both or draw a line
        } else {
            shuffle();
            Toast.makeText(getContext(), R.string.no_matches, Toast.LENGTH_SHORT).show();
        }
    }

    private List<Point> connectionPath = null;

    private List<Point> getConnectPath(Point p1, Point p2) {
        List<Point> path;
        
        path = checkLinePath(p1, p2);
        if (path != null) return path;
        
        path = checkOneTurnPath(p1, p2);
        if (path != null) return path;
        
        path = checkTwoTurnsPath(p1, p2);
        if (path != null) return path;
        
        return null;
    }

    private List<Point> checkLinePath(Point p1, Point p2) {
        if (p1.x == p2.x) {
            int start = Math.min(p1.y, p2.y);
            int end = Math.max(p1.y, p2.y);
            for (int i = start + 1; i < end; i++) {
                if (grid[p1.x][i] != 0) return null;
            }
            List<Point> path = new ArrayList<>();
            path.add(p1);
            path.add(p2);
            return path;
        } else if (p1.y == p2.y) {
            int start = Math.min(p1.x, p2.x);
            int end = Math.max(p1.x, p2.x);
            for (int i = start + 1; i < end; i++) {
                if (grid[i][p1.y] != 0) return null;
            }
            List<Point> path = new ArrayList<>();
            path.add(p1);
            path.add(p2);
            return path;
        }
        return null;
    }

    private List<Point> checkOneTurnPath(Point p1, Point p2) {
        Point p3 = new Point(p1.x, p2.y);
        Point p4 = new Point(p2.x, p1.y);

        if (grid[p3.x][p3.y] == 0 && checkLinePath(p1, p3) != null && checkLinePath(p3, p2) != null) {
            List<Point> path = new ArrayList<>();
            path.add(p1);
            path.add(p3);
            path.add(p2);
            return path;
        }
        if (grid[p4.x][p4.y] == 0 && checkLinePath(p1, p4) != null && checkLinePath(p4, p2) != null) {
            List<Point> path = new ArrayList<>();
            path.add(p1);
            path.add(p4);
            path.add(p2);
            return path;
        }
        return null;
    }

    private List<Point> checkTwoTurnsPath(Point p1, Point p2) {
        // Vertical scan
        for (int i = 0; i < ROWS + 2; i++) {
            Point p3 = new Point(i, p1.y);
            if (i != p1.x && grid[i][p1.y] != 0) continue;
            if (checkLinePath(p1, p3) != null) {
                List<Point> pathFromP3 = checkOneTurnPath(p3, p2);
                if (pathFromP3 != null) {
                    List<Point> path = new ArrayList<>();
                    path.add(p1);
                    path.addAll(pathFromP3);
                    return path;
                }
            }
        }
        // Horizontal scan
        for (int j = 0; j < COLS + 2; j++) {
            Point p3 = new Point(p1.x, j);
            if (j != p1.y && grid[p1.x][j] != 0) continue;
            if (checkLinePath(p1, p3) != null) {
                List<Point> pathFromP3 = checkOneTurnPath(p3, p2);
                if (pathFromP3 != null) {
                    List<Point> path = new ArrayList<>();
                    path.add(p1);
                    path.addAll(pathFromP3);
                    return path;
                }
            }
        }
        return null;
    }

    private boolean canConnect(Point p1, Point p2) {
        return getConnectPath(p1, p2) != null;
    }
}
