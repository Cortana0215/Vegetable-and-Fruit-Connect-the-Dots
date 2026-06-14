package com.example.fruitconnect;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.GridView;
import androidx.appcompat.app.AppCompatActivity;

public class LevelSelectActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_select);

        GridView gridView = findViewById(R.id.levelGridView);
        int unlockedLevel = LevelManager.getInstance().getUnlockedLevel(this);

        // 计算按钮尺寸：屏幕宽度减去内边距和间距，除以列数
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int screenWidth = displayMetrics.widthPixels;
        int padding = (int) (32 * displayMetrics.density); // 左右 padding 16dp * 2
        int spacing = (int) (8 * displayMetrics.density * 5); // 5个间隙 * 8dp
        int buttonSize = (screenWidth - padding - spacing) / 6;

        gridView.setAdapter(new BaseAdapter() {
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
                
                if (level <= unlockedLevel) {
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
                }
                
                return btn;
            }
        });
    }
}
