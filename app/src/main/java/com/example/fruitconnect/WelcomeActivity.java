package com.example.fruitconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        Button startButton = findViewById(R.id.startButton);
        Button timeAttackButton = findViewById(R.id.timeAttackButton);
        Button endlessButton = findViewById(R.id.endlessButton);
        Button levelSelectButton = findViewById(R.id.levelSelectButton);
        android.view.View profileButton = findViewById(R.id.profileButton);
        Button exitButton = findViewById(R.id.exitButton);
        TextView welcomeText = findViewById(R.id.userWelcomeText);
        
        String username = DatabaseHelper.getCurrentNickname(this);
        welcomeText.setText(getString(R.string.welcome_back, username));

        startButton.setOnClickListener(v -> {
            int unlocked = LevelManager.getInstance().getUnlockedLevel(this);
            startGame(unlocked, GameMode.CLASSIC);
        });

        timeAttackButton.setOnClickListener(v -> startGame(1, GameMode.TIME_ATTACK));
        endlessButton.setOnClickListener(v -> startGame(1, GameMode.ENDLESS));

        levelSelectButton.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, LevelSelectActivity.class);
            startActivity(intent);
        });

        profileButton.setOnClickListener(v -> {
            startActivity(new Intent(WelcomeActivity.this, ProfileActivity.class));
        });

        exitButton.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 刷新昵称，防止在账号管理修改后没同步
        TextView welcomeText = findViewById(R.id.userWelcomeText);
        String username = DatabaseHelper.getCurrentNickname(this);
        welcomeText.setText(getString(R.string.welcome_back, username));
    }

    private void startGame(int level, GameMode mode) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("LEVEL", level);
        intent.putExtra("MODE", mode.name());
        startActivity(intent);
    }
}
