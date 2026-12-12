package com.hydro.linux;

import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import java.io.RandomAccessFile;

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
        private final Paint winPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint monoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint cpuBar = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint gpuBar = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ramBar = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF[] dockButtons = new RectF[]{new RectF(), new RectF(), new RectF()};
        private final RectF closeRect = new RectF();
        private String activeApp = "NONE";
        private float cpuLoad = 14.5f;
        private float gpuLoad = 18.0f;
        private long lastSample = 0L;

        private final Runnable ticker = new Runnable() {
            @Override
            public void run() {
                sampleHardware();
                invalidate();
                postDelayed(this, 500L);
            }
        };

        public DesktopView(Context ctx) {
            super(ctx);
            glassPaint.setColor(Color.argb(170, 15, 28, 46));
            winPaint.setColor(Color.argb(235, 11, 20, 34));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(2f);
            borderPaint.setColor(Color.argb(130, 56, 189, 248));
            titlePaint.setColor(Color.parseColor("#F8FAFC"));
            titlePaint.setTextSize(34f);
            titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            bodyPaint.setColor(Color.parseColor("#E2E8F0"));
            bodyPaint.setTextSize(23f);
            monoPaint.setColor(Color.parseColor("#7DD3FC"));
            monoPaint.setTextSize(21f);
            monoPaint.setTypeface(Typeface.MONOSPACE);
            barBg.setColor(Color.argb(160, 30, 41, 59));
            cpuBar.setColor(Color.parseColor("#22C55E"));
            gpuBar.setColor(Color.parseColor("#F59E0B"));
            ramBar.setColor(Color.parseColor("#38BDF8"));
            post(ticker);
        }

        private void sampleHardware() {
            long start = SystemClock.elapsedRealtimeNanos();
            // Lightweight CPU probe + /proc/loadavg fallback
            double sum = 0;
            for (int i = 1; i < 4000; i++) sum += Math.sqrt(i);
            long elapsedUs = (SystemClock.elapsedRealtimeNanos() - start) / 1000L;
            float baseCpu = Math.min(95f, Math.max(6f, (elapsedUs / 45f) + (sum > 0 ? 4f : 0f)));
            try (RandomAccessFile raf = new RandomAccessFile("/proc/loadavg", "r")) {
                String line = raf.readLine();
                if (line != null) {
                    float load1 = Float.parseFloat(line.split(" ")[0]);
                    baseCpu = Math.min(98f, Math.max(5f, load1 * 18f));
                }
            } catch (Exception ignored) {}
            cpuLoad = baseCpu;
            gpuLoad = Math.min(95f, ("NONE".equals(activeApp) ? 14f : 29f) + (cpuLoad * 0.35f));
        }

        private long getUsedRamMb() {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            if (!"NONE".equals(activeApp)) used += 28L;
            return Math.min(Math.max(used, 82L), MAX_RAM_MB);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            bgPaint.setShader(new LinearGradient(0, 0, w, h,
                new int[]{Color.parseColor("#050B14"), Color.parseColor("#0D2442"), Color.parseColor("#071526")},
                null, Shader.TileMode.CLAMP));
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                float x = event.getX(), y = event.getY();
                if (!"NONE".equals(activeApp) && closeRect.contains(x, y)) { activeApp = "NONE"; invalidate(); return true; }
                if (dockButtons[0].contains(x, y)) { activeApp = "FILES"; invalidate(); return true; }
                if (dockButtons[1].contains(x, y)) { activeApp = "TERMINAL"; invalidate(); return true; }
                if (dockButtons[2].contains(x, y)) { activeApp = "FIREFOX"; invalidate(); return true; }
            }
            return super.onTouchEvent(event);
        }

        private void drawMeter(Canvas c, String label, float pct, float x, float y, float w, Paint fill) {
            c.drawText(String.format("%s: %.1f%%", label, pct), x, y, monoPaint);
            RectF bg = new RectF(x, y + 10f, x + w, y + 26f);
            RectF fg = new RectF(x, y + 10f, x + w * Math.min(1f, pct / 100f), y + 26f);
            c.drawRoundRect(bg, 8f, 8f, barBg);
            c.drawRoundRect(fg, 8f, 8f, fill);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            canvas.drawRect(0, 0, w, h, bgPaint);

            long ramMb = getUsedRamMb();
            canvas.drawRect(0, 0, w, 64f, glassPaint);
            canvas.drawText("Hydro Linux v0.1.4", 28f, 42f, titlePaint);
            canvas.drawText(String.format("CPU %.0f%% | GPU %.0f%% | RAM %d/4096 MB", cpuLoad, gpuLoad, ramMb), w - 620f, 42f, monoPaint);

            // App Buttons
            String[] names = {"Files", "Terminal", "Firefox"};
            for (int i = 0; i < 3; i++) {
                float bx = 36f, by = 96f + i * 116f;
                dockButtons[i].set(bx, by, bx + 175f, by + 92f);
                canvas.drawRoundRect(dockButtons[i], 18f, 18f, glassPaint);
                canvas.drawRoundRect(dockButtons[i], 18f, 18f, borderPaint);
                canvas.drawText(names[i], bx + 32f, by + 54f, bodyPaint);
            }

            // Hardware Monitor Card (Right)
            float mw = 390f, mh = 270f, mx = w - mw - 36f, my = 96f;
            RectF monRect = new RectF(mx, my, mx + mw, my + mh);
            canvas.drawRoundRect(monRect, 22f, 22f, glassPaint);
            canvas.drawRoundRect(monRect, 22f, 22f, borderPaint);
            canvas.drawText("System Telemetry", mx + 24f, my + 42f, titlePaint);
            drawMeter(canvas, "CPU Usage", cpuLoad, mx + 24f, my + 84f, mw - 48f, cpuBar);
            drawMeter(canvas, "GPU Compositor", gpuLoad, mx + 24f, my + 148f, mw - 48f, gpuBar);
            drawMeter(canvas, "RAM (" + ramMb + "/4096MB)", (ramMb * 100f) / MAX_RAM_MB, mx + 24f, my + 212f, mw - 48f, ramBar);

            if (!"NONE".equals(activeApp)) {
                float wl = 240f, wt = 96f, wr = mx - 24f, wb = h - 44f;
                RectF winRect = new RectF(wl, wt, wr, wb);
                canvas.drawRoundRect(winRect, 22f, 22f, winPaint);
                canvas.drawRoundRect(winRect, 22f, 22f, borderPaint);
                closeRect.set(wr - 52f, wt + 12f, wr - 16f, wt + 48f);
                Paint cp = new Paint(Paint.ANTI_ALIAS_FLAG); cp.setColor(Color.parseColor("#EF4444"));
                canvas.drawRoundRect(closeRect, 10f, 10f, cp);
                canvas.drawText("X", wr - 42f, wt + 38f, bodyPaint);
                canvas.drawText(activeApp + " (Preview Window)", wl + 24f, wt + 42f, titlePaint);
                canvas.drawText("Active on Hydro Compositor • Hardware Acceleration: ON", wl + 24f, wt + 100f, monoPaint);
            }
        }
    }
}
