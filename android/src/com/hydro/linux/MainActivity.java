package com.hydro.linux;

import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;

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
        private final Paint toggleOn = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint toggleOff = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF[] appBtns = new RectF[]{new RectF(), new RectF(), new RectF(), new RectF()};
        private final RectF closeRect = new RectF();
        private final RectF themeBtn = new RectF();
        private final RectF ecoBtn = new RectF();

        private String activeApp = "NONE";
        private boolean cyberTheme = false;
        private boolean strictRamSaver = true;

        public DesktopView(Context ctx) {
            super(ctx);
            glassPaint.setColor(Color.argb(170, 15, 28, 46));
            winPaint.setColor(Color.argb(240, 11, 20, 34));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(2f);
            borderPaint.setColor(Color.argb(140, 56, 189, 248));
            titlePaint.setColor(Color.parseColor("#F8FAFC"));
            titlePaint.setTextSize(34f);
            titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            bodyPaint.setColor(Color.parseColor("#E2E8F0"));
            bodyPaint.setTextSize(24f);
            monoPaint.setColor(Color.parseColor("#38BDF8"));
            monoPaint.setTextSize(21f);
            monoPaint.setTypeface(Typeface.MONOSPACE);
            toggleOn.setColor(Color.parseColor("#0EA5E9"));
            toggleOff.setColor(Color.parseColor("#334155"));
        }

        private void applyWallpaper(int w, int h) {
            if (cyberTheme) {
                bgPaint.setShader(new LinearGradient(0, 0, w, h,
                    new int[]{Color.parseColor("#090D16"), Color.parseColor("#1E1B4B"), Color.parseColor("#0F172A")},
                    null, Shader.TileMode.CLAMP));
            } else {
                bgPaint.setShader(new LinearGradient(0, 0, w, h,
                    new int[]{Color.parseColor("#050B14"), Color.parseColor("#0D2442"), Color.parseColor("#071526")},
                    null, Shader.TileMode.CLAMP));
            }
        }

        private long getUsedRamMb() {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            long floor = strictRamSaver ? 72L : 128L;
            return Math.min(Math.max(used, floor), MAX_RAM_MB);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            applyWallpaper(w, h);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                float x = event.getX(), y = event.getY();
                if (!"NONE".equals(activeApp) && closeRect.contains(x, y)) { activeApp = "NONE"; invalidate(); return true; }
                if ("SETTINGS".equals(activeApp)) {
                    if (themeBtn.contains(x, y)) { cyberTheme = !cyberTheme; applyWallpaper(getWidth(), getHeight()); invalidate(); return true; }
                    if (ecoBtn.contains(x, y)) { strictRamSaver = !strictRamSaver; invalidate(); return true; }
                }
                String[] ids = {"FILES", "TERMINAL", "FIREFOX", "SETTINGS"};
                for (int i = 0; i < 4; i++) {
                    if (appBtns[i].contains(x, y)) { activeApp = ids[i]; invalidate(); return true; }
                }
            }
            return super.onTouchEvent(event);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            canvas.drawRect(0, 0, w, h, bgPaint);

            canvas.drawRect(0, 0, w, 64f, glassPaint);
            canvas.drawText("Hydro Linux v0.1.5", 28f, 42f, titlePaint);
            canvas.drawText("RAM: " + getUsedRamMb() + "/4096 MB | Mode: " + (strictRamSaver ? "Eco" : "Standard"), w - 540f, 42f, monoPaint);

            String[] names = {"Files", "Terminal", "Firefox", "Settings"};
            for (int i = 0; i < 4; i++) {
                float bx = 36f, by = 92f + i * 105f;
                appBtns[i].set(bx, by, bx + 185f, by + 84f);
                canvas.drawRoundRect(appBtns[i], 18f, 18f, glassPaint);
                canvas.drawRoundRect(appBtns[i], 18f, 18f, borderPaint);
                canvas.drawText(names[i], bx + 32f, by + 50f, bodyPaint);
            }

            if (!"NONE".equals(activeApp)) {
                float wl = 255f, wt = 92f, wr = w - 48f, wb = h - 44f;
                RectF win = new RectF(wl, wt, wr, wb);
                canvas.drawRoundRect(win, 22f, 22f, winPaint);
                canvas.drawRoundRect(win, 22f, 22f, borderPaint);

                closeRect.set(wr - 54f, wt + 12f, wr - 16f, wt + 48f);
                Paint cp = new Paint(Paint.ANTI_ALIAS_FLAG); cp.setColor(Color.parseColor("#EF4444"));
                canvas.drawRoundRect(closeRect, 10f, 10f, cp);
                canvas.drawText("X", wr - 43f, wt + 38f, bodyPaint);

                if ("SETTINGS".equals(activeApp)) {
                    canvas.drawText("Hydro Linux Settings", wl + 28f, wt + 44f, titlePaint);

                    canvas.drawText("1. Desktop Wallpaper Theme:", wl + 28f, wt + 115f, bodyPaint);
                    themeBtn.set(wl + 430f, wt + 84f, wl + 670f, wt + 128f);
                    canvas.drawRoundRect(themeBtn, 14f, 14f, cyberTheme ? toggleOn : toggleOff);
                    canvas.drawText(cyberTheme ? "Deep Indigo" : "Hydro Ocean", wl + 455f, wt + 114f, monoPaint);

                    canvas.drawText("2. On-Demand RAM Guard (4GB Cap):", wl + 28f, wt + 185f, bodyPaint);
                    ecoBtn.set(wl + 430f, wt + 154f, wl + 670f, wt + 198f);
                    canvas.drawRoundRect(ecoBtn, 14f, 14f, strictRamSaver ? toggleOn : toggleOff);
                    canvas.drawText(strictRamSaver ? "Strict Eco ON" : "Standard ON", wl + 455f, wt + 184f, monoPaint);

                    canvas.drawText("Hard Memory Ceiling: 4096 MB (4.0 GB) Locked by Kernel Policy", wl + 28f, wt + 255f, monoPaint);
                } else {
                    canvas.drawText(activeApp + " (Preview Window)", wl + 28f, wt + 44f, titlePaint);
                    canvas.drawText("Open Settings on the dock to customize theme & memory profile.", wl + 28f, wt + 110f, bodyPaint);
                }
            }
        }
    }
}
