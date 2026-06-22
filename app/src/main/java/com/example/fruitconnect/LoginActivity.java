package com.example.fruitconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 自动登录逻辑
        if (DatabaseHelper.isLoggedIn(this)) {
            startActivity(new Intent(this, WelcomeActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        EditText phoneEditText = findViewById(R.id.usernameEditText);
        EditText passwordEditText = findViewById(R.id.passwordEditText);
        Button loginButton = findViewById(R.id.loginButton);
        TextView goToRegister = findViewById(R.id.goToRegisterText);

        loginButton.setOnClickListener(v -> {
            String phone = phoneEditText.getText().toString().trim();
            String pass = passwordEditText.getText().toString();

            if (!phone.isEmpty() && !pass.isEmpty()) {
                DatabaseHelper.login(LoginActivity.this, phone, pass, new DatabaseHelper.DatabaseCallback<String>() {
                    @Override
                    public void onResult(String nickname) {
                        if (nickname != null) {
                            Toast.makeText(LoginActivity.this, R.string.login_success, Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivity.this, WelcomeActivity.class);
                            intent.putExtra("USERNAME", nickname); // 登录成功后传递昵称
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(LoginActivity.this, "手机号或密码错误", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(LoginActivity.this, "发生错误: " + error, Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                Toast.makeText(this, "请填写完整手机号和密码", Toast.LENGTH_SHORT).show();
            }
        });

        goToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }
}
