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
    // NOTE: Use your computer's local IP address instead of 'localhost'
    private static final String URL = "jdbc:mysql://10.0.2.2:3306/fruit_game?useSSL=false";
    private static final String USER = "root";
    private static final String PASS = "Zrz258369@";

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface DatabaseCallback<T> {
        void onResult(T result);
        void onError(String error);
    }

    public static void login(String username, String password, DatabaseCallback<Boolean> callback) {
        executor.execute(() -> {
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ?")) {
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                boolean success = rs.next();
                mainHandler.post(() -> callback.onResult(success));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    public static void register(String username, String password, DatabaseCallback<Boolean> callback) {
        executor.execute(() -> {
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)")) {
                ps.setString(1, username);
                ps.setString(2, password);
                int rows = ps.executeUpdate();
                mainHandler.post(() -> callback.onResult(rows > 0));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    private static Connection getConnection() throws SQLException, ClassNotFoundException {
        // Updated driver for newer MySQL versions if needed, but 5.1.49 uses this:
        Class.forName("com.mysql.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
