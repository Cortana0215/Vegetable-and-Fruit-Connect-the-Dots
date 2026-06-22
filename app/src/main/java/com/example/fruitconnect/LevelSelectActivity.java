package com.example.fruitconnect;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.GridView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class LevelSelectActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "GameSettings";
    private static final String KEY_SKIP_LEVEL = "AllowSkipLevel";
    private boolean isSkipEnabled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_select);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        isSkipEnabled = prefs.getBoolean(KEY_SKIP_LEVEL, false);

        SwitchMaterial skipSwitch = findViewById(R.id.skipLevelSwitch);
        skipSwitch.setChecked(isSkipEnabled);

        GridView gridView = findViewById(R.id.levelGridView);
        
        // 计算按钮尺寸
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int screenWidth = displayMetrics.widthPixels;
        int padding = (int) (32 * displayMetrics.density);
        int spacing = (int) (8 * displayMetrics.density * 5);
        int buttonSize = (screenWidth - padding - spacing) / 6;

        BaseAdapter adapter = new BaseAdapter() {
            @Override
            public int getCount() { return 200; }
            @Override
            public Object getItem(int position) { return position + 1; }
            @Override
            public long getItemId(int position) { return position; }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                Button btn;
                if (convertView == null) {
                    btn = new Button(LevelSelectActivity.this);
                    btn.setLayoutParams(new GridView.LayoutParams(buttonSize, buttonSize));
                    btn.setTextSize(16);
                    btn.setPadding(0, 0, 0, 0);
                    btn.setAllCaps(false);
                } else {
                    btn = (Button) convertView;
                }

                int level = position + 1;
                btn.setText(String.valueOf(level));
                int unlockedLevel = LevelManager.getInstance().getUnlockedLevel(LevelSelectActivity.this);
                
                if (isSkipEnabled || level <= unlockedLevel) {
                    btn.setBackgroundResource(R.drawable.bg_level_unlocked);
                    btn.setTextColor(Color.WHITE);
                    btn.setEnabled(true);
                    btn.setOnClickListener(v -> {
                        Intent intent = new Intent(LevelSelectActivity.this, MainActivity.class);
                        intent.putExtra("LEVEL", level);
                        startActivity(intent);
                    });
                } else {
                    btn.setBackgroundResource(R.drawable.bg_level_locked);
                    btn.setTextColor(Color.GRAY);
                    btn.setEnabled(false);
                    btn.setOnClickListener(null);
                }
                
                return btn;
            }
        };

        gridView.setAdapter(adapter);

        skipSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isSkipEnabled = isChecked;
            prefs.edit().putBoolean(KEY_SKIP_LEVEL, isChecked).apply();
            adapter.notifyDataSetChanged();
        });
    }
}
