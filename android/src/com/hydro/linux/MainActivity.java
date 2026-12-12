package com.hydro.linux;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;

public class MainActivity extends Activity {
    private static final long MAX_RAM_MB = 4096L; // จำกัดสูงสุด 4GB

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new HydroDesktopView(this));
    }

    private static class HydroDesktopView extends View {
        private final Paint bgPaint = new Paint();
        private final Paint barPaint = new Paint();
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        public HydroDesktopView(Context ctx) {
            super(ctx);
            bgPaint.setColor(Color.parseColor("#0D1520"));
            barPaint.setColor(Color.parseColor("#162336"));

            textPaint.setColor(Color.parseColor("#38BDF8"));
            textPaint.setTextSize(42f);

            subPaint.setColor(Color.parseColor("#E2E8F0"));
            subPaint.setTextSize(28f);
        }

        private long getUsedRamMb() {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            return Math.min(Math.max(used, 48L), MAX_RAM_MB);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();

            // พื้นหลัง Desktop พื้นฐาน
            canvas.drawRect(0, 0, w, h, bgPaint);

            // Top Panel
            canvas.drawRect(0, 0, w, 64, barPaint);
            canvas.drawText("Hydro Linux v0.1.0 [Basic UI]", 28f, 44f, textPaint);

            long ramMb = getUsedRamMb();
            String memInfo = "RAM: " + ramMb + " MB / " + MAX_RAM_MB + " MB (Cap 4GB)";
            canvas.drawText(memInfo, w - 580f, 44f, subPaint);

            // ข้อความกลางหน้าจอ
            canvas.drawText("Hydro Linux Kernel User-Space Ready", 60f, h / 2f - 20f, textPaint);
            canvas.drawText("Mode: On-Demand Memory (Max 4.0 GB)", 60f, h / 2f + 30f, subPaint);
        }
    }
}
