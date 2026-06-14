package com.example.fruitconnect;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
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
                    btn.setLayoutParams(new GridView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 
                        200 // 固定高度
                    ));
                } else {
                    btn = (Button) convertView;
                }

                int level = position + 1;
                btn.setText(String.valueOf(level));
                
                if (level <= unlockedLevel) {
                    btn.setBackgroundColor(Color.parseColor("#FFB74D")); // 暖橙色
                    btn.setTextColor(Color.WHITE);
                    btn.setEnabled(true);
                    btn.setOnClickListener(v -> {
                        Intent intent = new Intent(LevelSelectActivity.this, MainActivity.class);
                        intent.putExtra("LEVEL", level);
                        startActivity(intent);
                    });
                } else {
                    btn.setBackgroundColor(Color.parseColor("#EEEEEE"));
                    btn.setTextColor(Color.GRAY);
                    btn.setEnabled(false);
                }
                
                return btn;
            }
        });
    }
}
