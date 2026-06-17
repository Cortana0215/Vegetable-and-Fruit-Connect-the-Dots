package com.example.fruitconnect;

import android.content.Context;
import android.content.SharedPreferences;

public class LevelManager {
    private static LevelManager instance;
    private static final String PREF_NAME = "GameProgress";
    private static final String KEY_UNLOCKED_LEVEL = "UnlockedLevel";
    private static final int TOTAL_LEVELS = 200;
    
    public static class LevelConfig {
        public int rows;
        public int cols;
        public int fruitTypes;

        public LevelConfig(int rows, int cols, int fruitTypes) {
            this.rows = rows;
            this.cols = cols;
            this.fruitTypes = fruitTypes;
        }
    }

    private LevelConfig[] levels;

    private LevelManager() {
        levels = new LevelConfig[TOTAL_LEVELS];
        for (int i = 0; i < TOTAL_LEVELS; i++) {
            int rows, cols, types;
            // 难度生成算法
            if (i < 20) { // 入门: 4x4, 4x6
                rows = 4;
                cols = (i < 10) ? 4 : 6;
                types = 4 + (i / 5);
            } else if (i < 50) { // 初级: 6x6, 6x8
                rows = 6;
                cols = (i < 35) ? 6 : 8;
                types = 8 + ((i - 20) / 6);
            } else if (i < 100) { // 中级: 8x8, 8x10
                rows = 8;
                cols = (i < 75) ? 8 : 10;
                types = 12 + ((i - 50) / 10);
            } else { // 高级: 10x10, 10x12
                rows = 10;
                cols = (i < 150) ? 10 : 12;
                types = 18 + ((i - 100) / 15);
            }
            // 确保 fruitTypes 不超过最大图标数 (我们将提供约40个图标)
            types = Math.min(types, 40);
            levels[i] = new LevelConfig(rows, cols, types);
        }
    }

    public static LevelManager getInstance() {
        if (instance == null) {
            instance = new LevelManager();
        }
        return instance;
    }

    public LevelConfig getLevelConfig(int levelIndex) {
        if (levelIndex >= 0 && levelIndex < TOTAL_LEVELS) {
            return levels[levelIndex];
        }
        return levels[0];
    }

    public int getUnlockedLevel(Context context) {
        String currentUser = DatabaseHelper.getCurrentUser(context);
        String prefName = PREF_NAME + "_" + currentUser;
        SharedPreferences prefs = context.getSharedPreferences(prefName, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_UNLOCKED_LEVEL, 1);
    }

    public void unlockNextLevel(Context context, int currentLevel) {
        int unlocked = getUnlockedLevel(context);
        if (currentLevel == unlocked && unlocked < TOTAL_LEVELS) {
            String currentUser = DatabaseHelper.getCurrentUser(context);
            String prefName = PREF_NAME + "_" + currentUser;
            SharedPreferences prefs = context.getSharedPreferences(prefName, Context.MODE_PRIVATE);
            prefs.edit().putInt(KEY_UNLOCKED_LEVEL, unlocked + 1).apply();
        }
    }
}
