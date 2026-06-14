package com.example.fruitconnect;

import android.content.Context;
import android.content.SharedPreferences;

public class LevelManager {
    private static LevelManager instance;
    private static final String PREF_NAME = "GameProgress";
    private static final String KEY_UNLOCKED_LEVEL = "UnlockedLevel";
    
    public static class LevelConfig {
        public int rows;
        public int cols;
        public int timeInSeconds;
        public int fruitTypes;

        public LevelConfig(int rows, int cols, int timeInSeconds, int fruitTypes) {
            this.rows = rows;
            this.cols = cols;
            this.timeInSeconds = timeInSeconds;
            this.fruitTypes = fruitTypes;
        }
    }

    private LevelConfig[] levels;

    private LevelManager() {
        levels = new LevelConfig[20];
        // 初始化20个关卡，难度逐渐提升
        for (int i = 0; i < 20; i++) {
            int rows, cols, time, types;
            if (i < 5) { // 简单
                rows = 4;
                cols = 4;
                time = 120 - (i * 10); // 120, 110, 100, 90, 80
                types = 4 + i;
            } else if (i < 10) { // 中等
                rows = 6;
                cols = 6;
                time = 100 - ((i - 5) * 8); // 100, 92, 84, 76, 68
                types = 8 + (i - 5);
            } else if (i < 15) { // 困难
                rows = 8;
                cols = 8;
                time = 90 - ((i - 10) * 5); // 90, 85, 80, 75, 70
                types = 10 + (i - 10);
            } else { // 专家
                rows = 10;
                cols = 8; // 屏幕宽度限制，列数不宜过多
                time = 80 - ((i - 15) * 4); // 80, 76, 72, 68, 64
                types = 12;
            }
            levels[i] = new LevelConfig(rows, cols, time, types);
        }
    }

    public static LevelManager getInstance() {
        if (instance == null) {
            instance = new LevelManager();
        }
        return instance;
    }

    public LevelConfig getLevelConfig(int levelIndex) {
        if (levelIndex >= 0 && levelIndex < levels.length) {
            return levels[levelIndex];
        }
        return levels[0];
    }

    public int getUnlockedLevel(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_UNLOCKED_LEVEL, 1);
    }

    public void unlockNextLevel(Context context, int currentLevel) {
        int unlocked = getUnlockedLevel(context);
        if (currentLevel == unlocked && unlocked < 20) {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit().putInt(KEY_UNLOCKED_LEVEL, unlocked + 1).apply();
        }
    }
}
