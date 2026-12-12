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
        private final Paint btnPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint closePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF[] dockButtons = new RectF[]{new RectF(), new RectF(), new RectF()};
        private final RectF winRect = new RectF();
        private final RectF closeRect = new RectF();
        private String activeApp = "NONE"; // NONE, FILES, TERMINAL, FIREFOX

        public DesktopView(Context ctx) {
            super(ctx);
            glassPaint.setColor(Color.argb(165, 15, 28, 46));
            winPaint.setColor(Color.argb(235, 11, 20, 34));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(2f);
            borderPaint.setColor(Color.argb(140, 56, 189, 248));
            titlePaint.setColor(Color.parseColor("#F8FAFC"));
            titlePaint.setTextSize(34f);
            titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            bodyPaint.setColor(Color.parseColor("#E2E8F0"));
            bodyPaint.setTextSize(24f);
            monoPaint.setColor(Color.parseColor("#38BDF8"));
            monoPaint.setTextSize(22f);
            monoPaint.setTypeface(Typeface.MONOSPACE);
            btnPaint.setColor(Color.argb(190, 22, 42, 70));
            closePaint.setColor(Color.parseColor("#EF4444"));
        }

        private long getUsedRamMb() {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            if (!"NONE".equals(activeApp)) used += 24L;
            return Math.min(Math.max(used, 76L), MAX_RAM_MB);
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
                if (!"NONE".equals(activeApp) && closeRect.contains(x, y)) {
                    activeApp = "NONE";
                    invalidate();
                    return true;
                }
                if (dockButtons[0].contains(x, y)) { activeApp = "FILES"; invalidate(); return true; }
                if (dockButtons[1].contains(x, y)) { activeApp = "TERMINAL"; invalidate(); return true; }
                if (dockButtons[2].contains(x, y)) { activeApp = "FIREFOX"; invalidate(); return true; }
            }
            return super.onTouchEvent(event);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            canvas.drawRect(0, 0, w, h, bgPaint);

            // Top Bar
            canvas.drawRect(0, 0, w, 64f, glassPaint);
            canvas.drawText("Hydro Linux v0.1.3", 28f, 42f, titlePaint);
            canvas.drawText("RAM: " + getUsedRamMb() + " / 4096 MB (Max 4GB)", w - 460f, 42f, monoPaint);

            // Desktop Shortcut Icons (Left)
            String[] names = {"Files", "Terminal", "Firefox"};
            int[] badgeColors = {Color.parseColor("#38BDF8"), Color.parseColor("#22C55E"), Color.parseColor("#F97316")};
            for (int i = 0; i < 3; i++) {
                float bx = 36f, by = 100f + i * 125f;
                dockButtons[i].set(bx, by, bx + 175f, by + 98f);
                canvas.drawRoundRect(dockButtons[i], 20f, 20f, btnPaint);
                canvas.drawRoundRect(dockButtons[i], 20f, 20f, borderPaint);
                Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
                dot.setColor(badgeColors[i]);
                canvas.drawCircle(bx + 34f, by + 49f, 14f, dot);
                canvas.drawText(names[i], bx + 60f, by + 57f, bodyPaint);
            }

            // Mock Window if opened
            if (!"NONE".equals(activeApp)) {
                float wl = 250f, wt = 96f, wr = w - 48f, wb = h - 48f;
                winRect.set(wl, wt, wr, wb);
                canvas.drawRoundRect(winRect, 24f, 24f, winPaint);
                canvas.drawRoundRect(winRect, 24f, 24f, borderPaint);

                closeRect.set(wr - 58f, wt + 14f, wr - 18f, wt + 54f);
                canvas.drawRoundRect(closeRect, 12f, 12f, closePaint);
                canvas.drawText("X", wr - 46f, wt + 42f, titlePaint);

                if ("FILES".equals(activeApp)) {
                    canvas.drawText("Hydro File Manager (Preview Stub)", wl + 28f, wt + 44f, titlePaint);
                    canvas.drawText("/home/hydro/Desktop", wl + 28f, wt + 100f, monoPaint);
                    canvas.drawText("[DIR]  Documents/     [DIR]  Downloads/     [FILE] hydro-kernel.img", wl + 28f, wt + 150f, bodyPaint);
                    canvas.drawText("Status: UI Preview Only (Filesystem mount not linked yet)", wl + 28f, wt + 210f, monoPaint);
                } else if ("TERMINAL".equals(activeApp)) {
                    canvas.drawText("Hydro Terminal Emulator (Preview Stub)", wl + 28f, wt + 44f, titlePaint);
                    canvas.drawText("hydro@hydro-linux:~$ uname -a", wl + 28f, wt + 105f, monoPaint);
                    canvas.drawText("Linux hydro-arm64 6.6.0-hydro #1 SMP PREEMPT aarch64", wl + 28f, wt + 145f, bodyPaint);
                    canvas.drawText("hydro@hydro-linux:~$ _  (Shell backend disabled in v0.1.3)", wl + 28f, wt + 195f, monoPaint);
                } else if ("FIREFOX".equals(activeApp)) {
                    canvas.drawText("Mozilla Firefox ESR - Hydro Edition (Preview Stub)", wl + 28f, wt + 44f, titlePaint);
                    canvas.drawText("URL: https://hydro-linux.local/welcome", wl + 28f, wt + 105f, monoPaint);
                    canvas.drawText("Web engine sandbox is in preview mode (Network inactive in v0.1.3)", wl + 28f, wt + 155f, bodyPaint);
                }
            } else {
                canvas.drawText("Tap Files, Terminal, or Firefox on the left to test UI windows", 280f, h / 2f, bodyPaint);
            }
        }
    }
}
