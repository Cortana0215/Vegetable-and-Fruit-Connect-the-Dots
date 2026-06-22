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
            
            // 为了保持图标大小一致（50dp）且不超出屏幕，我们需要限制最大行列数
            // 同时随着关卡推进，矩阵逐渐变大
            
            if (i < 20) { // 极简：4x4
                cols = 4;
                rows = 4;
                types = 4 + (i / 5);
            } else if (i < 50) { // 初级：4x6 到 4x8
                cols = 4;
                rows = 6 + ((i - 20) / 15) * 2;
                types = 8 + (i / 10);
            } else if (i < 100) { // 中级：6x8 到 6x10
                cols = 6;
                rows = 8 + ((i - 50) / 25) * 2;
                types = 12 + (i / 12);
            } else if (i < 150) { // 高级：6x10 到 6x12
                cols = 6;
                rows = 10 + ((i - 100) / 25) * 2;
                types = 18 + (i / 15);
            } else { // 终极：6x14 (这几乎是50dp图标在普通手机上的纵向极限)
                cols = 6;
                rows = 14;
                types = 25 + (i / 20);
            }
            
            // 确保总数是偶数
            if ((rows * cols) % 2 != 0) {
                rows++;
            }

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
