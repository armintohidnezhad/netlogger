package com.example.netregister.ui;

import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.netregister.R;
import com.example.netregister.data.AppDatabase;
import com.example.netregister.data.ConnectionEventEntity;
import com.example.netregister.util.NetworkReceiver;

import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private NetworkReceiver receiver;
    private TextView statusText;
    private boolean navigated = false;

    private Boolean lastState = null; // برای اینکه تکراری ذخیره نکنیم

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        statusText = findViewById(R.id.statusText);

        receiver = new NetworkReceiver(connected -> runOnUiThread(() -> {
            statusText.setText(connected ? "اینترنت وصل شد. در حال انتقال..." : "اینترنت قطع است. لطفاً اینترنت را روشن کنید.");

            // ذخیره تاریخچه فقط وقتی تغییر وضعیت داریم
            if (lastState == null || lastState != connected) {
                lastState = connected;
                saveConnectionEvent(connected);
            }

            if (connected) {
                goNextOnce();
            } else {
                navigated = false; // اگر دوباره وصل شد، دوباره منتقل شود
            }
        }));
    }

    private void saveConnectionEvent(boolean connected) {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase.getInstance(this)
                    .connectionEventDao()
                    .insert(new ConnectionEventEntity(System.currentTimeMillis(), connected));
        });
    }

    private void goNextOnce() {
        if (navigated) return;
        navigated = true;

        Executors.newSingleThreadExecutor().execute(() -> {
            int count = AppDatabase.getInstance(this).userDao().countUsers();
            runOnUiThread(() -> {
                Intent i = new Intent(this, count > 0 ? LoginActivity.class : RegisterActivity.class);
                startActivity(i);
                finish();
            });
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerReceiver(receiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
        receiver.onReceive(this, null);
    }

    @Override
    protected void onStop() {
        super.onStop();
        try { unregisterReceiver(receiver); } catch (Exception ignored) {}
    }
}
