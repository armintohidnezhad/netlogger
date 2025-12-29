package com.example.netlogger;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TextView statusText;
    private RecyclerView historyRv;

    private AppDatabase db;
    private ExecutorService io;

    private ConnectivityManager cm;
    private ConnectivityManager.NetworkCallback callback;

    private boolean lastConnected;

    private HistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        historyRv = findViewById(R.id.historyRv);

        adapter = new HistoryAdapter();
        historyRv.setLayoutManager(new LinearLayoutManager(this));
        historyRv.setAdapter(adapter);

        db = AppDatabase.getInstance(this);
        io = Executors.newSingleThreadExecutor();

        // تاریخچه را زنده نمایش بده
        db.disconnectSessionDao().getAll().observe(this, adapter::submit);

        cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        lastConnected = NetworkUtil.isConnected(this);
        statusText.setText("Status: " + (lastConnected ? "CONNECTED" : "DISCONNECTED"));

        // اگر برنامه باز شد و همین الان قطع بود، یک سشن باز کن که از همین لحظه حساب بشه
        if (!lastConnected) {
            openDisconnectIfNotOpen();
        }

        callback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                handleChange(true);
            }

            @Override
            public void onLost(Network network) {
                // ممکنه شبکه دیگری فعال باشد، دوباره چک می‌کنیم
                handleChange(NetworkUtil.isConnected(MainActivity.this));
            }
        };
    }

    @Override
    protected void onResume() {
        super.onResume();
        cm.registerDefaultNetworkCallback(callback);
    }

    @Override
    protected void onPause() {
        super.onPause();
        try { cm.unregisterNetworkCallback(callback); } catch (Exception ignored) {}
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }

    private void handleChange(boolean nowConnected) {
        runOnUiThread(() -> {
            if (nowConnected == lastConnected) return;

            long now = System.currentTimeMillis();
            lastConnected = nowConnected;

            statusText.setText("Status: " + (nowConnected ? "CONNECTED" : "DISCONNECTED"));

            if (!nowConnected) {
                // شروع قطعی
                openDisconnectIfNotOpen();
                showDialog("اینترنت قطع شد",
                        "شروع قطعی: " + TimeUtil.format(now));
            } else {
                // پایان قطعی (اگر داشتیم)
                closeOpenDisconnect(now);
            }
        });
    }

    private void openDisconnectIfNotOpen() {
        io.execute(() -> {
            DisconnectSession open = db.disconnectSessionDao().getOpenSync();
            if (open != null) return; // قبلا باز شده

            long start = System.currentTimeMillis();
            db.disconnectSessionDao().insert(
                    new DisconnectSession("گزارش قطعی اینترنت", start, null, null)
            );
        });
    }

    private void closeOpenDisconnect(long endMillis) {
        io.execute(() -> {
            DisconnectSession open = db.disconnectSessionDao().getOpenSync();
            if (open == null) {
                // وصل شدیم ولی سشن قطعی نداریم، پس فقط دیالوگ وصل نمایش بده
                runOnUiThread(() -> showDialog("اینترنت وصل شد",
                        "زمان اتصال: " + TimeUtil.format(endMillis)));
                return;
            }

            long durSec = TimeUtil.toSeconds(endMillis - open.startMillis);
            db.disconnectSessionDao().close(open.id, endMillis, durSec);

            runOnUiThread(() -> showDialog("اینترنت وصل شد",
                    "پایان قطعی: " + TimeUtil.format(endMillis) + "\n" +
                            "مدت قطعی: " + TimeUtil.formatDuration(durSec)));
        });
    }

    private void showDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("باشه", (d, w) -> d.dismiss())
                .show();
    }
}
