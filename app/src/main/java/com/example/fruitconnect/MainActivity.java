package com.example.fruitconnect;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private GameView gameView;
    private TextView scoreTextView;
    private TextView timerTextView;
    private int secondsElapsed = 0;
    private Handler timerHandler = new Handler(Looper.getMainLooper());
    private int currentLevel;
    private LevelManager.LevelConfig levelConfig;

    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            secondsElapsed++;
            int mins = secondsElapsed / 60;
            int secs = secondsElapsed % 60;
            timerTextView.setText(getString(R.string.timer_format, mins, secs));
            timerHandler.postDelayed(this, 1000);
        }
    };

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
        timerTextView = findViewById(R.id.timerTextView);
        Button hintButton = findViewById(R.id.hintButton);
        Button shuffleButton = findViewById(R.id.shuffleButton);

        currentLevel = getIntent().getIntExtra("LEVEL", 1);
        levelConfig = LevelManager.getInstance().getLevelConfig(currentLevel - 1);
        
        gameView.initGame(levelConfig.rows, levelConfig.cols, levelConfig.fruitTypes);
        
        gameView.setGameListener(new GameView.GameListener() {
            @Override
            public void onScoreUpdated(int score) {
                scoreTextView.setText(getString(R.string.score_label, score));
            }

            @Override
            public void onGameCleared() {
                timerHandler.removeCallbacks(timerRunnable);
                handleWin();
            }
        });

        hintButton.setOnClickListener(v -> gameView.showHint());
        shuffleButton.setOnClickListener(v -> gameView.shuffle());

        timerHandler.postDelayed(timerRunnable, 1000);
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timerHandler.removeCallbacks(timerRunnable);
    }
}
