package com.example.fruitconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView currentAccountText = findViewById(R.id.currentAccountText);
        EditText editNickname = findViewById(R.id.editNickname);
        Button updateNicknameButton = findViewById(R.id.updateNicknameButton);
        EditText oldPassword = findViewById(R.id.oldPassword);
        EditText newPassword = findViewById(R.id.newPassword);
        Button updatePasswordButton = findViewById(R.id.updatePasswordButton);
        Button switchAccountButton = findViewById(R.id.switchAccountButton);
        Button backButton = findViewById(R.id.backButton);

        String phone = DatabaseHelper.getCurrentUser(this);
        String nickname = DatabaseHelper.getCurrentNickname(this);
        
        currentAccountText.setText(getString(R.string.current_account, phone));
        editNickname.setText(nickname);

        updateNicknameButton.setOnClickListener(v -> {
            String newNick = editNickname.getText().toString().trim();
            if (!newNick.isEmpty()) {
                DatabaseHelper.updateNickname(this, newNick);
                Toast.makeText(this, R.string.nickname_updated, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.invalid_nickname, Toast.LENGTH_SHORT).show();
            }
        });

        updatePasswordButton.setOnClickListener(v -> {
            String oldP = oldPassword.getText().toString();
            String newP = newPassword.getText().toString();
            if (newP.length() < 6) {
                Toast.makeText(this, R.string.pass_too_short, Toast.LENGTH_SHORT).show();
                return;
            }
            if (DatabaseHelper.updatePassword(this, oldP, newP)) {
                Toast.makeText(this, R.string.pass_updated, Toast.LENGTH_SHORT).show();
                oldPassword.setText("");
                newPassword.setText("");
            } else {
                Toast.makeText(this, R.string.old_pass_error, Toast.LENGTH_SHORT).show();
            }
        });

        switchAccountButton.setOnClickListener(v -> {
            DatabaseHelper.logout(this);
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        backButton.setOnClickListener(v -> finish());
    }
}
