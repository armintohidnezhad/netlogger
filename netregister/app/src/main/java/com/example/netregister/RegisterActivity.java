package com.example.netregister.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.netregister.R;
import com.example.netregister.data.AppDatabase;
import com.example.netregister.data.UserEntity;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.Executors;


public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText firstNameEd, lastNameEd, usernameEd, passEd, phoneEd;
    private View imgProfile;
    private Uri selectedPhotoUri = null;

    private MaterialCardView cardRegister;
    private Animation animSlideUpFade;
    private Animation animPulse;

    // انتخاب عکس از گالری
    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedPhotoUri = uri;

                    // اگر imgProfile ImageView هست:
                    try {
                        ((android.widget.ImageView) imgProfile).setImageURI(uri);
                    } catch (Exception ignored) {}

                    // تلاش برای نگه‌داشتن دسترسی URI (در بعضی گوشی‌ها لازم)
                    try {
                        final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                        getContentResolver().takePersistableUriPermission(uri, takeFlags);
                    } catch (Exception ignored) {}
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // ویوها
        cardRegister = findViewById(R.id.cardRegister);
        imgProfile = findViewById(R.id.imgProfile);

        firstNameEd = findViewById(R.id.edFirstName);
        lastNameEd  = findViewById(R.id.edLastName);
        usernameEd  = findViewById(R.id.edUsername);
        passEd      = findViewById(R.id.edPassword);
        phoneEd     = findViewById(R.id.edPhone);

        Button btnRegister = findViewById(R.id.btnRegister);

        // ---- انیمیشن‌ها (فعال‌سازی کامل) ----
        animSlideUpFade = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade);
        animPulse = AnimationUtils.loadAnimation(this, R.anim.pulse);

        // انیمیشن ورود کارت
        if (cardRegister != null) cardRegister.startAnimation(animSlideUpFade);

        // انیمیشن پالس برای عکس
        if (imgProfile != null) imgProfile.startAnimation(animPulse);
        // ------------------------------------

        // کلیک روی عکس برای انتخاب
        imgProfile.setOnClickListener(v -> pickImage.launch("image/*"));

        // ثبت‌نام
        btnRegister.setOnClickListener(v -> doRegister());
    }

    private void doRegister() {
        String fn = val(firstNameEd);
        String ln = val(lastNameEd);
        String un = val(usernameEd);
        String pw = val(passEd);
        String ph = val(phoneEd);

        if (fn.isEmpty() || ln.isEmpty() || un.isEmpty() || pw.isEmpty() || ph.isEmpty()) {
            Toast.makeText(this, "همه فیلدها اجباری است.", Toast.LENGTH_SHORT).show();
            return;
        }

        String photoUriStr = (selectedPhotoUri == null) ? null : selectedPhotoUri.toString();

        // دکمه برای حس بهتر یک انیمیشن کوچک بگیرد (اختیاری)
        View btn = findViewById(R.id.btnRegister);
        if (btn != null) btn.animate().scaleX(0.98f).scaleY(0.98f).setDuration(80)
                .withEndAction(() -> btn.animate().scaleX(1f).scaleY(1f).setDuration(80).start())
                .start();

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                AppDatabase.getInstance(this).userDao()
                        .insert(new UserEntity(fn, ln, un, pw, ph, photoUriStr));

                runOnUiThread(() -> {
                    Toast.makeText(this, "ثبت‌نام موفق بود.", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(RegisterActivity.this, LoginActivity.class);
                    i.putExtra("prefill_username", un);
                    startActivity(i);
                    finish();
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "نام‌کاربری تکراری است یا خطا رخ داد.", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private String val(TextInputEditText ed) {
        return ed.getText() == null ? "" : ed.getText().toString().trim();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // جلوگیری از لیک: انیمیشن‌ها را پاک کن
        if (imgProfile != null) imgProfile.clearAnimation();
        if (cardRegister != null) cardRegister.clearAnimation();
    }
}
