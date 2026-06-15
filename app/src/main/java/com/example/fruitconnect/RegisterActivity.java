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

        EditText phoneEdit = findViewById(R.id.regPhoneEditText);
        EditText nicknameEdit = findViewById(R.id.regNicknameEditText);
        EditText passwordEdit = findViewById(R.id.regPasswordEditText);
        EditText confirmPasswordEdit = findViewById(R.id.regConfirmPasswordEditText);
        Button registerButton = findViewById(R.id.registerButton);
        TextView backToLogin = findViewById(R.id.backToLoginText);

        registerButton.setOnClickListener(v -> {
            String phone = phoneEdit.getText().toString().trim();
            String nickname = nicknameEdit.getText().toString().trim();
            String pass = passwordEdit.getText().toString();
            String confirmPass = confirmPasswordEdit.getText().toString();

            if (phone.isEmpty() || nickname.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
                return;
            }

            // 手机号校验: 1开头的11位数字
            if (!Pattern.matches("^1[3-9]\\d{9}$", phone)) {
                Toast.makeText(this, R.string.invalid_phone, Toast.LENGTH_SHORT).show();
                return;
            }

            // 密码校验: 字母+数字，长度>6
            if (!Pattern.matches("^(?=.*[A-Za-z])(?=.*\\d).{7,}$", pass)) {
                Toast.makeText(this, "密码必须包含字母和数字，且大于6位", Toast.LENGTH_SHORT).show();
                return;
            }

            // 两次密码一致性校验
            if (!pass.equals(confirmPass)) {
                Toast.makeText(this, R.string.pass_not_match, Toast.LENGTH_SHORT).show();
                return;
            }

            DatabaseHelper.register(RegisterActivity.this, phone, pass, nickname, new DatabaseHelper.DatabaseCallback<Boolean>() {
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
                    Toast.makeText(RegisterActivity.this, "发生错误: " + error, Toast.LENGTH_LONG).show();
                }
            });
        });

        backToLogin.setOnClickListener(v -> finish());
    }
}
