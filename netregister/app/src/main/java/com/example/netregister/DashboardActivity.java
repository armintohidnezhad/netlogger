package com.example.netregister.ui;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netregister.R;
import com.example.netregister.data.AppDatabase;
import com.example.netregister.data.ConnectionEventEntity;
import com.example.netregister.data.UserEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class DashboardActivity extends AppCompatActivity {

    private ImageView imgProfileDash;
    private TextView tvName, tvUsername, tvPhone, tvPassword;
    private TextView tvLastConnection;
    private RecyclerView rvHistory;

    private ConnectionHistoryAdapter adapter;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd  HH:mm:ss", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        imgProfileDash = findViewById(R.id.imgProfileDash);
        tvName = findViewById(R.id.tvName);
        tvUsername = findViewById(R.id.tvUsername);
        tvPhone = findViewById(R.id.tvPhone);
        tvPassword = findViewById(R.id.tvPassword);

        tvLastConnection = findViewById(R.id.tvLastConnection);
        rvHistory = findViewById(R.id.rvHistory);

        adapter = new ConnectionHistoryAdapter();
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(adapter);

        int userId = getIntent().getIntExtra("userId", -1);

        loadUser(userId);
        loadConnectionInfo();
    }

    private void loadUser(int userId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            UserEntity u = AppDatabase.getInstance(this).userDao().getById(userId);

            runOnUiThread(() -> {
                if (u == null) {
                    tvName.setText("کاربر پیدا نشد.");
                    return;
                }

                tvName.setText(u.firstName + " " + u.lastName);
                tvUsername.setText("نام‌کاربری: " + u.username);
                tvPhone.setText("شماره: " + u.phone);

                // نمایش رمز (طبق درخواست شما)
                tvPassword.setText("رمز عبور: " + u.password);

                if (u.photoUri != null && !u.photoUri.trim().isEmpty()) {
                    try { imgProfileDash.setImageURI(Uri.parse(u.photoUri)); } catch (Exception ignored) {}
                }
            });
        });
    }

    private void loadConnectionInfo() {
        Executors.newSingleThreadExecutor().execute(() -> {
            ConnectionEventEntity latest = AppDatabase.getInstance(this).connectionEventDao().getLatest();
            List<ConnectionEventEntity> list = AppDatabase.getInstance(this).connectionEventDao().getLatestList(30);

            runOnUiThread(() -> {
                if (latest == null) {
                    tvLastConnection.setText("تاریخچه اتصال موجود نیست.");
                } else {
                    String status = latest.connected ? "آخرین وضعیت: وصل" : "آخرین وضعیت: قطع";
                    String time = sdf.format(new Date(latest.timestamp));
                    tvLastConnection.setText(status + " | " + time);
                }
                adapter.setItems(list);
            });
        });
    }
}
