package com.example.fruitconnect;

import android.os.Handler;
import android.os.Looper;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DatabaseHelper {
    // 请将 10.0.2.2 替换为您服务器的公网 IP 或 局域网 IP
    // 10.0.2.2 仅适用于 Android 模拟器访问电脑本机
    private static final String URL = "jdbc:mysql://10.0.2.2:3306/fruit_game?useSSL=false&useUnicode=true&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASS = "Zrz258369@";

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface DatabaseCallback<T> {
        void onResult(T result);
        void onError(String error);
    }

    public static void login(String phone, String password, DatabaseCallback<String> callback) {
        executor.execute(() -> {
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT nickname FROM users WHERE phone = ? AND password = ?")) {
                ps.setString(1, phone);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    String nickname = rs.getString("nickname");
                    mainHandler.post(() -> callback.onResult(nickname));
                } else {
                    mainHandler.post(() -> callback.onResult(null));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    public static void register(String phone, String password, String nickname, DatabaseCallback<Boolean> callback) {
        executor.execute(() -> {
            try (Connection conn = getConnection()) {
                // 先检查手机号是否已存在
                try (PreparedStatement check = conn.prepareStatement("SELECT id FROM users WHERE phone = ?")) {
                    check.setString(1, phone);
                    if (check.executeQuery().next()) {
                        mainHandler.post(() -> callback.onResult(false));
                        return;
                    }
                }
                
                // 执行插入
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO users (phone, password, nickname) VALUES (?, ?, ?)")) {
                    ps.setString(1, phone);
                    ps.setString(2, password);
                    ps.setString(3, nickname);
                    int rows = ps.executeUpdate();
                    mainHandler.post(() -> callback.onResult(rows > 0));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    private static Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("com.mysql.jdbc.Driver");
        Connection conn = DriverManager.getConnection(URL, USER, PASS);
        // 强制连接会话使用 UTF-8 编码，解决部分环境下中文乱码问题
        try (java.sql.Statement stmt = conn.createStatement()) {
            stmt.execute("SET NAMES utf8mb4");
        }
        return conn;
    }
}
