package com.example.fruitconnect;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText username = findViewById(R.id.regUsernameEditText);
        EditText password = findViewById(R.id.regPasswordEditText);
        Button registerButton = findViewById(R.id.registerButton);
        TextView backToLogin = findViewById(R.id.backToLoginText);

        registerButton.setOnClickListener(v -> {
            String user = username.getText().toString();
            String pass = password.getText().toString();

            // 手机号校验: 1开头的11位数字
            if (!Pattern.matches("^1[3-9]\\d{9}$", user)) {
                Toast.makeText(this, R.string.invalid_phone, Toast.LENGTH_SHORT).show();
                return;
            }

            // 密码校验: 字母+数字，长度>6
            if (!Pattern.matches("^(?=.*[A-Za-z])(?=.*\\d).{7,}$", pass)) {
                Toast.makeText(this, R.string.invalid_pass, Toast.LENGTH_SHORT).show();
                return;
            }

            DatabaseHelper.register(user, pass, new DatabaseHelper.DatabaseCallback<Boolean>() {
                @Override
                public void onResult(Boolean success) {
                    if (success) {
                        Toast.makeText(RegisterActivity.this, "注册成功，请登录", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, "该手机号已被注册", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(RegisterActivity.this, "网络错误: " + error, Toast.LENGTH_LONG).show();
                }
            });
        });

        backToLogin.setOnClickListener(v -> finish());
    }
}
