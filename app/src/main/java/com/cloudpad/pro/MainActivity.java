package com.cloudpad.pro;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView txtStatus;
    private SeekBar seekOpacity;
    private RadioButton rbCricket;
    private RadioButton rbXbox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtStatus = findViewById(R.id.txtStatus);
        seekOpacity = findViewById(R.id.seekOpacity);
        rbCricket = findViewById(R.id.rbCricket);
        rbXbox = findViewById(R.id.rbXbox);

        Button btnOverlay = findViewById(R.id.btnOverlayPerm);
        Button btnAccess = findViewById(R.id.btnAccessPerm);
        Button btnStart = findViewById(R.id.btnStart);
        Button btnStop = findViewById(R.id.btnStop);

        btnOverlay.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Overlay permission already enabled!", Toast.LENGTH_SHORT).show();
            }
        });

        btnAccess.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            startActivity(intent);
            Toast.makeText(this, "CloudPad Pro ko ON karein", Toast.LENGTH_LONG).show();
        });

        btnStart.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Pehle Overlay permission dein!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!PadAccessibilityService.isRunning()) {
                Toast.makeText(this, "Pehle Accessibility Service ON karein!", Toast.LENGTH_SHORT).show();
                return;
            }

            float opacity = Math.max(0.25f, seekOpacity.getProgress() / 100f);
            String preset = (rbXbox != null && rbXbox.isChecked())
                    ? "XBOX"
                    : ((rbCricket != null && rbCricket.isChecked()) ? "CRICKET" : "DEFAULT");

            Intent intent = new Intent(this, OverlayService.class);
            intent.putExtra("opacity", opacity);
            intent.putExtra("preset", preset);
            intent.putExtra("version", "v5");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }
            Toast.makeText(this, "CloudPad Pro v5 (" + preset + ") Started!", Toast.LENGTH_SHORT).show();
        });

        btnStop.setOnClickListener(v -> {
            stopService(new Intent(this, OverlayService.class));
            Toast.makeText(this, "Overlay Stopped", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void updateStatus() {
        boolean overlay = Settings.canDrawOverlays(this);
        boolean access = PadAccessibilityService.isRunning();
        txtStatus.setText("v5 | Overlay: " + (overlay ? "OK" : "MISSING")
                + "   |   Accessibility: " + (access ? "ACTIVE" : "OFF"));
    }
}
