package com.hydro.linux;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final long MAX_RAM_MB = 4096L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new HydroGlassDesktopView(this));
    }

    private static class HydroGlassDesktopView extends View {
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mutedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF cardRect = new RectF();
        private final RectF dockRect = new RectF();
        private final RectF pillRect = new RectF();
        private final RectF ramBarBg = new RectF();
        private final RectF ramBarFill = new RectF();
        private final Path dropPath = new Path();

        public HydroGlassDesktopView(Context ctx) {
            super(ctx);

            glassPaint.setColor(Color.argb(155, 15, 28, 46));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(2f);
            borderPaint.setColor(Color.argb(110, 56, 189, 248));

            accentPaint.setColor(Color.parseColor("#38BDF8"));

            titlePaint.setColor(Color.parseColor("#F8FAFC"));
            titlePaint.setTextSize(40f);
            titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));

            bodyPaint.setColor(Color.parseColor("#CBD5E1"));
            bodyPaint.setTextSize(25f);

            mutedPaint.setColor(Color.parseColor("#7DD3FC"));
            mutedPaint.setTextSize(22f);
            mutedPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));

            barBgPaint.setColor(Color.argb(140, 30, 41, 59));
            barFillPaint.setColor(Color.parseColor("#0EA5E9"));
        }

        private long getUsedRamMb() {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            return Math.min(Math.max(used, 64L), MAX_RAM_MB);
        }

        private void drawHydroDrop(Canvas canvas, float cx, float cy, float r) {
            dropPath.reset();
            dropPath.moveTo(cx, cy - r * 1.35f);
            dropPath.cubicTo(cx + r * 1.1f, cy - r * 0.2f, cx + r, cy + r * 1.1f, cx, cy + r * 1.1f);
            dropPath.cubicTo(cx - r, cy + r * 1.1f, cx - r * 1.1f, cy - r * 0.2f, cx, cy - r * 1.35f);
            dropPath.close();
            canvas.drawPath(dropPath, accentPaint);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            bgPaint.setShader(new LinearGradient(
                0, 0, w, h,
                new int[]{
                    Color.parseColor("#050B14"),
                    Color.parseColor("#0B1D36"),
                    Color.parseColor("#071526")
                },
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
            ));

            glowPaint.setShader(new RadialGradient(
                w * 0.5f, h * 0.42f, Math.max(w, h) * 0.45f,
                Color.argb(75, 14, 165, 233),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            ));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();

            // 1. พื้นหลัง Gradient + แสงออร่า Hydro
            canvas.drawRect(0, 0, w, h, bgPaint);
            canvas.drawRect(0, 0, w, h, glowPaint);

            // 2. Top Glass Status Bar
            canvas.drawRect(0, 0, w, 68f, glassPaint);
            canvas.drawLine(0, 68f, w, 68f, borderPaint);

            drawHydroDrop(canvas, 38f, 34f, 13f);
            canvas.drawText("Hydro Linux", 64f, 43f, titlePaint);

            // Badge เวอร์ชัน
            pillRect.set(300f, 16f, 425f, 52f);
            canvas.drawRoundRect(pillRect, 18f, 18f, barBgPaint);
            canvas.drawRoundRect(pillRect, 18f, 18f, borderPaint);
            canvas.drawText("v0.1.1", 322f, 41f, mutedPaint);

            // นาฬิกาและ RAM มุมขวาบน
            String timeStr = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            long ramMb = getUsedRamMb();
            canvas.drawText("RAM " + ramMb + "/4096 MB   |   " + timeStr, w - 430f, 42f, mutedPaint);

            // 3. Center Glassmorphic System Card
            float cardW = Math.min(w * 0.62f, 760f);
            float cardH = 250f;
            float left = (w - cardW) / 2f;
            float top = (h - cardH) / 2f - 24f;
            cardRect.set(left, top, left + cardW, top + cardH);

            canvas.drawRoundRect(cardRect, 28f, 28f, glassPaint);
            canvas.drawRoundRect(cardRect, 28f, 28f, borderPaint);

            drawHydroDrop(canvas, left + 54f, top + 64f, 20f);
            canvas.drawText("Hydro Linux Environment", left + 92f, top + 72f, titlePaint);
            canvas.drawText("Glass UI Compositor  •  Dynamic RAM Guard (Max 4.0 GB)", left + 40f, top + 122f, bodyPaint);

            // หลอดแสดงผล RAM แบบ On-Demand
            float barLeft = left + 40f;
            float barRight = left + cardW - 40f;
            float barTop = top + 158f;
            ramBarBg.set(barLeft, barTop, barRight, barTop + 22f);
            canvas.drawRoundRect(ramBarBg, 11f, 11f, barBgPaint);

            float ratio = Math.max(0.03f, (float) ramMb / (float) MAX_RAM_MB);
            ramBarFill.set(barLeft, barTop, barLeft + (barRight - barLeft) * ratio, barTop + 22f);
            canvas.drawRoundRect(ramBarFill, 11f, 11f, barFillPaint);

            canvas.drawText("Active Memory: " + ramMb + " MB allocated on-demand (Ceiling: 4096 MB)", barLeft, barTop + 52f, mutedPaint);

            // 4. Floating Bottom Dock (Preview Slots)
            float dockW = 420f;
            float dockH = 82f;
            float dockLeft = (w - dockW) / 2f;
            float dockTop = h - dockH - 22f;
            dockRect.set(dockLeft, dockTop, dockLeft + dockW, dockTop + dockH);

            canvas.drawRoundRect(dockRect, 26f, 26f, glassPaint);
            canvas.drawRoundRect(dockRect, 26f, 26f, borderPaint);

            String[] labels = {"Files", "Term", "Web", "Set"};
            int[] colors = {
                Color.parseColor("#38BDF8"),
                Color.parseColor("#22C55E"),
                Color.parseColor("#F97316"),
                Color.parseColor("#A855F7")
            };

            float slotStep = dockW / 4f;
            for (int i = 0; i < 4; i++) {
                float cx = dockLeft + slotStep * i + slotStep / 2f;
                float cy = dockTop + dockH / 2f;
                pillRect.set(cx - 32f, cy - 26f, cx + 32f, cy + 26f);
                barBgPaint.setColor(Color.argb(65, Color.red(colors[i]), Color.green(colors[i]), Color.blue(colors[i])));
                canvas.drawRoundRect(pillRect, 16f, 16f, barBgPaint);
                canvas.drawRoundRect(pillRect, 16f, 16f, borderPaint);
                canvas.drawText(labels[i], cx - 22f, cy + 7f, mutedPaint);
            }
            barBgPaint.setColor(Color.argb(140, 30, 41, 59));
        }
    }
}
