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
        Button levelSelectButton = findViewById(R.id.levelSelectButton);
        Button exitButton = findViewById(R.id.exitButton);
        TextView welcomeText = findViewById(R.id.userWelcomeText);
        
        String username = getIntent().getStringExtra("USERNAME");
        if (username != null) {
            welcomeText.setText(getString(R.string.welcome_back, username));
        }

        startButton.setOnClickListener(v -> {
            int unlocked = LevelManager.getInstance().getUnlockedLevel(this);
            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            intent.putExtra("LEVEL", unlocked);
            startActivity(intent);
        });

        levelSelectButton.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, LevelSelectActivity.class);
            startActivity(intent);
        });

        exitButton.setOnClickListener(v -> finish());
    }
}
