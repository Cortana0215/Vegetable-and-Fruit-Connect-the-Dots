package com.example.fruitconnect;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

public class DatabaseHelper {
    private static final String PREF_USERS = "LocalUsers";
    private static final String PREF_NICKNAMES = "LocalNicknames";
    private static final String PREF_SESSION = "UserSession";
    private static final String KEY_CURRENT_USER = "current_user_phone";
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface DatabaseCallback<T> {
        void onResult(T result);
        void onError(String error);
    }

    /**
     * 保存当前登录用户
     */
    public static void setCurrentUser(Context context, String phone) {
        SharedPreferences sessionPrefs = context.getSharedPreferences(PREF_SESSION, Context.MODE_PRIVATE);
        sessionPrefs.edit().putString(KEY_CURRENT_USER, phone).apply();
    }

    /**
     * 获取当前登录用户
     */
    public static String getCurrentUser(Context context) {
        SharedPreferences sessionPrefs = context.getSharedPreferences(PREF_SESSION, Context.MODE_PRIVATE);
        return sessionPrefs.getString(KEY_CURRENT_USER, null);
    }

    /**
     * 判断是否已登录
     */
    public static boolean isLoggedIn(Context context) {
        return getCurrentUser(context) != null;
    }

    /**
     * 本地登录验证
     */
    public static void login(Context context, String phone, String password, DatabaseCallback<String> callback) {
        SharedPreferences userPrefs = context.getSharedPreferences(PREF_USERS, Context.MODE_PRIVATE);
        SharedPreferences nickPrefs = context.getSharedPreferences(PREF_NICKNAMES, Context.MODE_PRIVATE);
        
        String savedPassword = userPrefs.getString(phone, null);
        
        if (savedPassword != null && savedPassword.equals(password)) {
            setCurrentUser(context, phone); // 登录成功，保存当前用户
            String nickname = nickPrefs.getString(phone, "玩家");
            mainHandler.postDelayed(() -> callback.onResult(nickname), 200);
        } else {
            mainHandler.postDelayed(() -> callback.onResult(null), 200);
        }
    }

    /**
     * 获取当前登录用户的昵称
     */
    public static String getCurrentNickname(Context context) {
        String phone = getCurrentUser(context);
        SharedPreferences nickPrefs = context.getSharedPreferences(PREF_NICKNAMES, Context.MODE_PRIVATE);
        return nickPrefs.getString(phone, "玩家");
    }

    /**
     * 更新昵称
     */
    public static void updateNickname(Context context, String newNickname) {
        String phone = getCurrentUser(context);
        SharedPreferences nickPrefs = context.getSharedPreferences(PREF_NICKNAMES, Context.MODE_PRIVATE);
        nickPrefs.edit().putString(phone, newNickname).apply();
    }

    /**
     * 更新密码
     */
    public static boolean updatePassword(Context context, String oldPass, String newPass) {
        String phone = getCurrentUser(context);
        SharedPreferences userPrefs = context.getSharedPreferences(PREF_USERS, Context.MODE_PRIVATE);
        String savedPass = userPrefs.getString(phone, null);
        
        if (savedPass != null && savedPass.equals(oldPass)) {
            userPrefs.edit().putString(phone, newPass).apply();
            return true;
        }
        return false;
    }

    /**
     * 退出登录
     */
    public static void logout(Context context) {
        SharedPreferences sessionPrefs = context.getSharedPreferences(PREF_SESSION, Context.MODE_PRIVATE);
        sessionPrefs.edit().remove(KEY_CURRENT_USER).apply();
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
