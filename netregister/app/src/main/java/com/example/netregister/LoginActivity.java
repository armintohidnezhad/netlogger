package com.example.netregister.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.netregister.R;
import com.example.netregister.data.AppDatabase;
import com.example.netregister.data.UserEntity;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText usernameEd, passEd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameEd = findViewById(R.id.edUsernameLogin);
        passEd     = findViewById(R.id.edPasswordLogin);

        String pre = getIntent().getStringExtra("prefill_username");
        if (pre != null) usernameEd.setText(pre);

        Button btn = findViewById(R.id.btnLogin);
        btn.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        String un = val(usernameEd);
        String pw = val(passEd);

        if (un.isEmpty() || pw.isEmpty()) {
            Toast.makeText(this, "نام‌کاربری و رمز را وارد کنید.", Toast.LENGTH_SHORT).show();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            UserEntity user = AppDatabase.getInstance(this).userDao().login(un, pw);

            runOnUiThread(() -> {
                if (user != null) {
                    Intent i = new Intent(LoginActivity.this, DashboardActivity.class);
                    i.putExtra("userId", user.id);
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(this, "نام‌کاربری یا رمز اشتباه است.", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private String val(TextInputEditText ed) {
        return ed.getText() == null ? "" : ed.getText().toString().trim();
    }
}
