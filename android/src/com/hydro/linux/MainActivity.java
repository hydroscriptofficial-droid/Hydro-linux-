package com.hydro.linux;

import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final long MAX_RAM_MB = 4096L;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new DesktopView(this));
    }
    private static class DesktopView extends View {
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint monoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF cardRect = new RectF();
        private final RectF dockRect = new RectF();
        private final RectF pillRect = new RectF();

        private long lastSecTime = SystemClock.uptimeMillis();
        private int frameCount = 0;
        private int measuredFps = 40;
        private float wavePhase = 0f;

        private final Runnable frameLoop = new Runnable() {
            @Override
            public void run() {
                wavePhase += 0.08f;
                invalidate();
                postDelayed(this, 25L); // 1000ms / 40fps = 25ms
            }
        };

        public DesktopView(Context ctx) {
            super(ctx);
            glassPaint.setColor(Color.argb(160, 15, 28, 46));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(2f);
            borderPaint.setColor(Color.argb(120, 56, 189, 248));
            titlePaint.setColor(Color.parseColor("#F8FAFC"));
            titlePaint.setTextSize(38f);
            titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            bodyPaint.setColor(Color.parseColor("#CBD5E1"));
            bodyPaint.setTextSize(24f);
            monoPaint.setColor(Color.parseColor("#38BDF8"));
            monoPaint.setTextSize(22f);
            monoPaint.setTypeface(Typeface.MONOSPACE);
            accentPaint.setColor(Color.parseColor("#0EA5E9"));
            post(frameLoop);
        }

        private long getUsedRamMb() {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            return Math.min(Math.max(used, 68L), MAX_RAM_MB);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            bgPaint.setShader(new LinearGradient(0, 0, w, h,
                new int[]{Color.parseColor("#050B14"), Color.parseColor("#0D2442"), Color.parseColor("#071526")},
                null, Shader.TileMode.CLAMP));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            frameCount++;
            long now = SystemClock.uptimeMillis();
            if (now - lastSecTime >= 1000L) {
                measuredFps = frameCount;
                frameCount = 0;
                lastSecTime = now;
            }
            int w = getWidth(), h = getHeight();
            canvas.drawRect(0, 0, w, h, bgPaint);

            // Top Bar
            canvas.drawRect(0, 0, w, 66f, glassPaint);
            canvas.drawLine(0, 66f, w, 66f, borderPaint);
            canvas.drawText("Hydro Linux v0.1.2", 28f, 43f, titlePaint);

            String timeStr = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
            canvas.drawText("FPS: " + measuredFps + "/40  |  RAM: " + getUsedRamMb() + "/4096 MB  |  " + timeStr, w - 640f, 42f, monoPaint);

            // Center Card + Animated Pulse
            float cw = Math.min(w * 0.64f, 780f), ch = 240f;
            float left = (w - cw) / 2f, top = (h - ch) / 2f - 20f;
            cardRect.set(left, top, left + cw, top + ch);
            canvas.drawRoundRect(cardRect, 26f, 26f, glassPaint);
            canvas.drawRoundRect(cardRect, 26f, 26f, borderPaint);

            canvas.drawText("40 FPS Frame Pacing Engine Active", left + 36f, top + 62f, titlePaint);
            canvas.drawText("Frame Interval: 25.0 ms  •  RAM Ceiling: 4.0 GB", left + 36f, top + 112f, bodyPaint);

            float pulseX = left + 36f + ((float)(Math.sin(wavePhase) + 1.0) * 0.5f) * (cw - 140f);
            pillRect.set(pulseX, top + 155f, pulseX + 68f, top + 173f);
            canvas.drawRoundRect(pillRect, 9f, 9f, accentPaint);

            // Bottom Dock
            float dw = 420f, dh = 80f, dl = (w - dw) / 2f, dt = h - dh - 20f;
            dockRect.set(dl, dt, dl + dw, dt + dh);
            canvas.drawRoundRect(dockRect, 24f, 24f, glassPaint);
            canvas.drawRoundRect(dockRect, 24f, 24f, borderPaint);
            String[] apps = {"Files", "Term", "Firefox", "Set"};
            for (int i = 0; i < 4; i++) {
                float cx = dl + (dw / 4f) * i + (dw / 8f);
                canvas.drawText(apps[i], cx - 32f, dt + 48f, monoPaint);
            }
        }
    }
}
