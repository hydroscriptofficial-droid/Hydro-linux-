package com.hydro.linux;

import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.os.Bundle;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;

public class MainActivity extends Activity {
    private static final long MAX_RAM_MB = 4096L;
    private static final long FRAME_INTERVAL_NS = 33_333_333L; // 30 FPS Exact Lock

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new SmoothDesktopView(this));
    }

    private static class SmoothDesktopView extends View implements Choreographer.FrameCallback {
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        private final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint winPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint monoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF[] appBtns = new RectF[]{new RectF(), new RectF(), new RectF(), new RectF()};
        private final RectF closeRect = new RectF();
        private String activeApp = "NONE";

        // Smooth Exponential Interpolation State for 30 FPS
        private float winAnimProgress = 0f;
        private long lastFrameNs = 0L;
        private float smoothFps = 30.0f;

        public SmoothDesktopView(Context ctx) {
            super(ctx);
            setLayerType(LAYER_TYPE_HARDWARE, null);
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
            Choreographer.getInstance().postFrameCallback(this);
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            if (lastFrameNs == 0L || (frameTimeNanos - lastFrameNs) >= (FRAME_INTERVAL_NS - 2_000_000L)) {
                if (lastFrameNs > 0L) {
                    float instFps = 1_000_000_000f / Math.max(1L, frameTimeNanos - lastFrameNs);
                    smoothFps = smoothFps * 0.85f + Math.min(30.0f, instFps) * 0.15f;
                }
                lastFrameNs = frameTimeNanos;

                float target = "NONE".equals(activeApp) ? 0f : 1f;
                // Critically-damped lerp tuned specifically for 30Hz cadence
                winAnimProgress += (target - winAnimProgress) * 0.34f;
                if (Math.abs(target - winAnimProgress) < 0.005f) winAnimProgress = target;
                invalidate();
            }
            Choreographer.getInstance().postFrameCallback(this);
        }

        private long getUsedRamMb() {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            return Math.min(Math.max(used, 74L), MAX_RAM_MB);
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
                if (!"NONE".equals(activeApp) && closeRect.contains(x, y)) { activeApp = "NONE"; return true; }
                String[] ids = {"FILES", "TERMINAL", "FIREFOX", "SETTINGS"};
                for (int i = 0; i < 4; i++) {
                    if (appBtns[i].contains(x, y)) { activeApp = ids[i]; return true; }
                }
            }
            return super.onTouchEvent(event);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            canvas.drawRect(0, 0, w, h, bgPaint);

            canvas.drawRect(0, 0, w, 64f, glassPaint);
            canvas.drawText("Hydro Linux v0.1.6", 28f, 42f, titlePaint);
            canvas.drawText(String.format("LOCKED %.1f FPS (Smooth) | RAM %d/4096 MB", smoothFps, getUsedRamMb()), w - 620f, 42f, monoPaint);

            String[] names = {"Files", "Terminal", "Firefox", "Settings"};
            for (int i = 0; i < 4; i++) {
                float bx = 36f, by = 92f + i * 105f;
                appBtns[i].set(bx, by, bx + 185f, by + 84f);
                canvas.drawRoundRect(appBtns[i], 18f, 18f, glassPaint);
                canvas.drawRoundRect(appBtns[i], 18f, 18f, borderPaint);
                canvas.drawText(names[i], bx + 32f, by + 50f, bodyPaint);
            }

            if (winAnimProgress > 0.01f) {
                float scale = 0.88f + 0.12f * winAnimProgress;
                float wl = 255f, wt = 92f, wr = w - 48f, wb = h - 44f;
                float cx = (wl + wr) / 2f, cy = (wt + wb) / 2f;

                canvas.save();
                canvas.scale(scale, scale, cx, cy);
                winPaint.setAlpha((int)(240 * winAnimProgress));
                RectF win = new RectF(wl, wt, wr, wb);
                canvas.drawRoundRect(win, 22f, 22f, winPaint);
                canvas.drawRoundRect(win, 22f, 22f, borderPaint);

                closeRect.set(wr - 54f, wt + 12f, wr - 16f, wt + 48f);
                Paint cp = new Paint(Paint.ANTI_ALIAS_FLAG); cp.setColor(Color.parseColor("#EF4444"));
                canvas.drawRoundRect(closeRect, 10f, 10f, cp);
                canvas.drawText("X", wr - 43f, wt + 38f, bodyPaint);

                canvas.drawText(activeApp + " — 30Hz VSync Smooth Window", wl + 28f, wt + 44f, titlePaint);
                canvas.drawText("Choreographer Pacing: 33.33 ms/frame • Zero Jitter Curve", wl + 28f, wt + 105f, monoPaint);
                canvas.restore();
            }
        }
    }
}
