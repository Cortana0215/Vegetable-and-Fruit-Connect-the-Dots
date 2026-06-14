package com.example.fruitconnect;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private GameView gameView;
    private TextView scoreTextView;
    private ProgressBar timerProgressBar;
    private TextView timerTextView;
    private CountDownTimer countDownTimer;
    private long timeLeftInMillis;
    private long totalTimeInMillis;
    private int currentLevel;
    private LevelManager.LevelConfig levelConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // 全面屏沉浸式适配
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
        timerProgressBar = findViewById(R.id.timerProgressBar);
        timerTextView = findViewById(R.id.timerTextView);
        Button hintButton = findViewById(R.id.hintButton);
        Button shuffleButton = findViewById(R.id.shuffleButton);

        currentLevel = getIntent().getIntExtra("LEVEL", 1);
        levelConfig = LevelManager.getInstance().getLevelConfig(currentLevel - 1);
        
        totalTimeInMillis = levelConfig.timeInSeconds * 1000L;
        timeLeftInMillis = totalTimeInMillis;
        
        gameView.initGame(levelConfig.rows, levelConfig.cols, levelConfig.fruitTypes);
        
        gameView.setGameListener(new GameView.GameListener() {
            @Override
            public void onScoreUpdated(int score) {
                scoreTextView.setText(getString(R.string.score_label, score));
            }

            @Override
            public void onGameCleared() {
                if (countDownTimer != null) countDownTimer.cancel();
                handleWin();
            }
        });

        hintButton.setOnClickListener(v -> gameView.showHint());
        shuffleButton.setOnClickListener(v -> gameView.shuffle());

        startTimer();
    }

    private void handleWin() {
        LevelManager.getInstance().unlockNextLevel(this, currentLevel);
        
        // 计算星级
        int stars = 1;
        float ratio = (float) timeLeftInMillis / totalTimeInMillis;
        if (ratio > 0.7f) stars = 3;
        else if (ratio > 0.4f) stars = 2;
        
        StringBuilder starStr = new StringBuilder();
        for (int i = 0; i < stars; i++) starStr.append("⭐");
        
        String message = getString(R.string.win_message, currentLevel, starStr, (int)(timeLeftInMillis / 1000));

        new AlertDialog.Builder(this)
                .setTitle(R.string.win_title)
                .setMessage(message)
                .setPositiveButton(R.string.next_level, (dialog, which) -> {
                    if (currentLevel < 20) {
                        Intent intent = new Intent(this, MainActivity.class);
                        intent.putExtra("LEVEL", currentLevel + 1);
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

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                int secondsLeft = (int) (millisUntilFinished / 1000);
                timerTextView.setText(getString(R.string.timer_seconds, secondsLeft));
                timerProgressBar.setProgress((int) (millisUntilFinished * 100 / totalTimeInMillis));
            }

            @Override
            public void onFinish() {
                timerProgressBar.setProgress(0);
                timerTextView.setText(getString(R.string.timer_seconds, 0));
                showGameOverDialog(getString(R.string.times_up));
            }
        }.start();
    }

    private void showGameOverDialog(String message) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.game_over)
                .setMessage(message)
                .setPositiveButton(R.string.restart, (dialog, which) -> {
                    timeLeftInMillis = totalTimeInMillis;
                    gameView.initGame(levelConfig.rows, levelConfig.cols, levelConfig.fruitTypes);
                    scoreTextView.setText(getString(R.string.score_label, 0));
                    startTimer();
                })
                .setNegativeButton(R.string.exit, (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
