package com.example.fruitconnect;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private GameView gameView;
    private TextView scoreTextView;
    private TextView timerTextView;
    private ImageButton pauseButton;
    private int secondsLeft = 0; // For Time Attack
    private int secondsElapsed = 0; // For Classic
    private Handler timerHandler = new Handler(Looper.getMainLooper());
    private int currentLevel;
    private LevelManager.LevelConfig levelConfig;
    private GameMode gameMode = GameMode.CLASSIC;
    private int score = 0;
    private boolean isPaused = false;

    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isPaused) return;
            
            if (gameMode == GameMode.CLASSIC) {
                secondsElapsed++;
                updateTimerDisplay(secondsElapsed);
            } else {
                secondsLeft--;
                updateTimerDisplay(secondsLeft);
                if (secondsLeft <= 0) {
                    handleGameOver();
                    return;
                }
            }
            timerHandler.postDelayed(this, 1000);
        }
    };

    private void updateTimerDisplay(int seconds) {
        int mins = seconds / 60;
        int secs = seconds % 60;
        timerTextView.setText(getString(R.string.timer_format, mins, secs));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // 全面屏沉浸式
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            final WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
        }

        gameView = findViewById(R.id.gameView);
        scoreTextView = findViewById(R.id.scoreTextView);
        scoreTextView.setText(getString(R.string.score_label, 0)); // 初始化得分显示
        timerTextView = findViewById(R.id.timerTextView);
        pauseButton = findViewById(R.id.pauseButton);
        Button hintButton = findViewById(R.id.hintButton);
        Button shuffleButton = findViewById(R.id.shuffleButton);

        currentLevel = getIntent().getIntExtra("LEVEL", 1);
        String modeStr = getIntent().getStringExtra("MODE");
        if (modeStr != null) gameMode = GameMode.valueOf(modeStr);

        levelConfig = LevelManager.getInstance().getLevelConfig(currentLevel - 1);
        
        if (gameMode == GameMode.TIME_ATTACK) {
            secondsLeft = 60; // Start with 60 seconds
        } else if (gameMode == GameMode.ENDLESS) {
            secondsLeft = 120; // 2 minutes
            gameView.setEndlessMode(true);
        }

        gameView.initGame(levelConfig.rows, levelConfig.cols, levelConfig.fruitTypes);
        
        gameView.setGameListener(new GameView.GameListener() {
            @Override
            public void onScoreUpdated(int newScore) {
                score = newScore;
                scoreTextView.setText(getString(R.string.score_label, score));
            }

            @Override
            public void onGameCleared() {
                timerHandler.removeCallbacks(timerRunnable);
                handleWin();
            }

            @Override
            public void onMatchBonus() {
                if (gameMode == GameMode.TIME_ATTACK || gameMode == GameMode.ENDLESS) {
                    secondsLeft += 2; // Bonus 2 seconds for every match
                }
            }
        });

        hintButton.setOnClickListener(v -> {
            if (!isPaused) gameView.showHint();
        });
        shuffleButton.setOnClickListener(v -> {
            if (!isPaused) gameView.shuffle();
        });
        pauseButton.setOnClickListener(v -> showPauseDialog());

        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void showPauseDialog() {
        isPaused = true;
        gameView.setPaused(true);
        new AlertDialog.Builder(this)
                .setTitle(R.string.game_paused)
                .setCancelable(false)
                .setPositiveButton(R.string.resume, (dialog, which) -> {
                    isPaused = false;
                    gameView.setPaused(false);
                    timerHandler.postDelayed(timerRunnable, 1000);
                })
                .setNegativeButton(R.string.quit, (dialog, which) -> finish())
                .show();
    }

    private void handleWin() {
        LevelManager.getInstance().unlockNextLevel(this, currentLevel);
        
        String stars = (secondsElapsed < 60) ? "⭐⭐⭐" : (secondsElapsed < 120) ? "⭐⭐" : "⭐";
        String message = getString(R.string.win_message, currentLevel, stars, secondsElapsed);

        new AlertDialog.Builder(this)
                .setTitle(R.string.win_title)
                .setMessage(message)
                .setPositiveButton(R.string.next_level, (dialog, which) -> {
                    if (currentLevel < 200) {
                        Intent intent = new Intent(this, MainActivity.class);
                        intent.putExtra("LEVEL", currentLevel + 1);
                        intent.putExtra("MODE", gameMode.name());
                        startActivity(intent);
                        finish();
                    } else {
                        finish();
                    }
                })
                .setNegativeButton(R.string.back_to_menu, (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void handleGameOver() {
        timerHandler.removeCallbacks(timerRunnable);
        String title = (gameMode == GameMode.CLASSIC) ? getString(R.string.times_up) : getString(R.string.game_over);
        String message = (gameMode == GameMode.CLASSIC) ? "关卡未完成" : "最终得分: " + score;

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.restart, (dialog, which) -> {
                    recreate();
                })
                .setNegativeButton(R.string.back_to_menu, (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        isPaused = true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Don't auto-resume game timer here, let the user click the resume button if we showed the dialog
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timerHandler.removeCallbacks(timerRunnable);
    }
}
