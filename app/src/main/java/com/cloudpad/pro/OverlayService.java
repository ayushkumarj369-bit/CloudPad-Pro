package com.cloudpad.pro;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public class OverlayService extends Service {

    private WindowManager windowManager;
    private final List<View> overlayViews = new ArrayList<>();
    private boolean isEditMode = false;
    private Vibrator vibrator;
    private float globalOpacity = 0.8f;

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        startForegroundNotification();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        clearOverlays();
        String preset = "DEFAULT";
        if (intent != null) {
            globalOpacity = intent.getFloatExtra("opacity", 0.8f);
            String p = intent.getStringExtra("preset");
            if (p != null) preset = p;
        }
        createGamepadLayout(preset);
        return START_STICKY;
    }

    private void startForegroundNotification() {
        String channelId = "cloudpad_pro_channel";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, "CloudPad Pro Active", NotificationManager.IMPORTANCE_LOW);
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, channelId)
                : new Notification.Builder(this);
        Notification notification = builder
                .setContentTitle("CloudPad Pro")
                .setContentText("Floating gamepad active")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .build();
        startForeground(101, notification);
    }

    private void createGamepadLayout(String preset) {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int w = dm.widthPixels;
        int h = dm.heightPixels;

        addToggleEditButton(w / 2 - 120, 20);

        if ("CRICKET".equals(preset)) {
            addButton("SHOT", (int) (w * 0.78), (int) (h * 0.65), 160, Color.parseColor("#0EA5E9"), w * 0.78f, h * 0.65f);
            addButton("LOFT", (int) (w * 0.86), (int) (h * 0.45), 140, Color.parseColor("#F59E0B"), w * 0.86f, h * 0.45f);
            addButton("RUN", (int) (w * 0.68), (int) (h * 0.76), 130, Color.parseColor("#10B981"), w * 0.68f, h * 0.76f);
            addButton("DEF", (int) (w * 0.68), (int) (h * 0.50), 130, Color.parseColor("#6366F1"), w * 0.68f, h * 0.50f);
            addButton("L", (int) (w * 0.08), (int) (h * 0.62), 130, Color.parseColor("#334155"), w * 0.08f, h * 0.62f);
            addButton("R", (int) (w * 0.20), (int) (h * 0.62), 130, Color.parseColor("#334155"), w * 0.20f, h * 0.62f);
        } else {
            addButton("U", (int) (w * 0.14), (int) (h * 0.46), 120, Color.parseColor("#334155"), w * 0.14f, h * 0.46f);
            addButton("D", (int) (w * 0.14), (int) (h * 0.72), 120, Color.parseColor("#334155"), w * 0.14f, h * 0.72f);
            addButton("L", (int) (w * 0.06), (int) (h * 0.59), 120, Color.parseColor("#334155"), w * 0.06f, h * 0.59f);
            addButton("R", (int) (w * 0.22), (int) (h * 0.59), 120, Color.parseColor("#334155"), w * 0.22f, h * 0.59f);

            addButton("A", (int) (w * 0.80), (int) (h * 0.72), 135, Color.parseColor("#10B981"), w * 0.80f, h * 0.72f);
            addButton("B", (int) (w * 0.88), (int) (h * 0.58), 135, Color.parseColor("#EF4444"), w * 0.88f, h * 0.58f);
            addButton("X", (int) (w * 0.72), (int) (h * 0.58), 135, Color.parseColor("#3B82F6"), w * 0.72f, h * 0.58f);
            addButton("Y", (int) (w * 0.80), (int) (h * 0.44), 135, Color.parseColor("#F59E0B"), w * 0.80f, h * 0.44f);
        }
    }

    private void addToggleEditButton(int x, int y) {
        TextView btn = new TextView(this);
        btn.setText("LOCKED (Tap to Move)");
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(11);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(24, 12, 24, 12);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#CC1E293B"));
        bg.setCornerRadius(30);
        bg.setStroke(2, Color.parseColor("#38BDF8"));
        btn.setBackground(bg);

        WindowManager.LayoutParams params = createLayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT, x, y);

        btn.setOnClickListener(v -> {
            isEditMode = !isEditMode;
            btn.setText(isEditMode ? "EDIT MODE (Drag Buttons)" : "LOCKED (Tap to Move)");
            bg.setStroke(2, isEditMode ? Color.parseColor("#F59E0B") : Color.parseColor("#38BDF8"));
        });

        windowManager.addView(btn, params);
        overlayViews.add(btn);
    }

    private void addButton(String label, int x, int y, int size, int colorHex, float targetX, float targetY) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(14);
        btn.setGravity(Gravity.CENTER);
        btn.setAlpha(globalOpacity);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(colorHex);
        bg.setStroke(4, Color.WHITE);
        btn.setBackground(bg);

        WindowManager.LayoutParams params = createLayoutParams(size, size, x, y);

        btn.setOnTouchListener(new View.OnTouchListener() {
            int initX, initY;
            float touchX, touchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initX = params.x;
                        initY = params.y;
                        touchX = event.getRawX();
                        touchY = event.getRawY();
                        btn.setScaleX(0.90f);
                        btn.setScaleY(0.90f);
                        vibrate();
                        if (!isEditMode && PadAccessibilityService.isRunning()) {
                            PadAccessibilityService.getInstance().performTap(params.x + size / 2f, params.y + size / 2f, 55);
                        }
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        if (isEditMode) {
                            params.x = initX + (int) (event.getRawX() - touchX);
                            params.y = initY + (int) (event.getRawY() - touchY);
                            windowManager.updateViewLayout(btn, params);
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        btn.setScaleX(1.0f);
                        btn.setScaleY(1.0f);
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(btn, params);
        overlayViews.add(btn);
    }

    private void vibrate() {
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(25);
            }
        }
    }

    private WindowManager.LayoutParams createLayoutParams(int w, int h, int x, int y) {
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                w, h, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = x;
        params.y = y;
        return params;
    }

    private void clearOverlays() {
        for (View v : overlayViews) {
            try {
                windowManager.removeView(v);
            } catch (Exception ignored) {
            }
        }
        overlayViews.clear();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        clearOverlays();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
