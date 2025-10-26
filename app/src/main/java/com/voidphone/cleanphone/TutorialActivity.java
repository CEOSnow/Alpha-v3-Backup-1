package com.voidphone.cleanphone;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class TutorialActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial);

        Button btnContinue = findViewById(R.id.btnContinue);
        if (btnContinue == null) {
            android.util.Log.e("TutorialActivity", "Button not found in layout");
            finish();
            return;
        }
        
        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(TutorialActivity.this, BlockgroupsActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}
