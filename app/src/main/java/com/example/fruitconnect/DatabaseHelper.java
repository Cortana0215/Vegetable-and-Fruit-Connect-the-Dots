package com.example.fruitconnect;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

public class DatabaseHelper {
    private static final String PREF_USERS = "LocalUsers";
    private static final String PREF_NICKNAMES = "LocalNicknames";
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface DatabaseCallback<T> {
        void onResult(T result);
        void onError(String error);
    }

    /**
     * 本地登录验证
     */
    public static void login(Context context, String phone, String password, DatabaseCallback<String> callback) {
        SharedPreferences userPrefs = context.getSharedPreferences(PREF_USERS, Context.MODE_PRIVATE);
        SharedPreferences nickPrefs = context.getSharedPreferences(PREF_NICKNAMES, Context.MODE_PRIVATE);
        
        String savedPassword = userPrefs.getString(phone, null);
        
        if (savedPassword != null && savedPassword.equals(password)) {
            String nickname = nickPrefs.getString(phone, "玩家");
            mainHandler.postDelayed(() -> callback.onResult(nickname), 200);
        } else {
            mainHandler.postDelayed(() -> callback.onResult(null), 200);
        }
    }

    /**
     * 本地注册
     */
    public static void register(Context context, String phone, String password, String nickname, DatabaseCallback<Boolean> callback) {
        SharedPreferences userPrefs = context.getSharedPreferences(PREF_USERS, Context.MODE_PRIVATE);
        SharedPreferences nickPrefs = context.getSharedPreferences(PREF_NICKNAMES, Context.MODE_PRIVATE);
        
        if (userPrefs.contains(phone)) {
            mainHandler.postDelayed(() -> callback.onResult(false), 200);
            return;
        }

        userPrefs.edit().putString(phone, password).apply();
        nickPrefs.edit().putString(phone, nickname).apply();
        mainHandler.postDelayed(() -> callback.onResult(true), 200);
    }
}
