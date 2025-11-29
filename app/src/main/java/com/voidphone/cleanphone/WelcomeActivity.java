package com.voidphone.cleanphone;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        // Initialize NTP background sync at app start
        TrustedTimeProvider.initialize(this);

        Button btnContinue = findViewById(R.id.btnContinue);
        if (btnContinue == null) {
            android.util.Log.e("WelcomeActivity", "Button not found in layout");
            finish();
            return;
        }
        
        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, TutorialActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}
