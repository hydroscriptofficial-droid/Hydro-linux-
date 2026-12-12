package com.hydro.linux;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.MotionEvent;
import android.view.View;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final long MAX_RAM_MB = 4096L;
    private static final int REQ_PICK_DEB = 1017;
    private DesktopView desktopView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        desktopView = new DesktopView(this);
        setContentView(desktopView);
    }

    public void openDebFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, REQ_PICK_DEB);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_DEB && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String fileName = "unknown.deb";
            long fileSize = 0L;
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    int sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE);
                    if (nameIdx >= 0) fileName = cursor.getString(nameIdx);
                    if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx);
                }
            } catch (Exception ignored) {}

            boolean validDeb = false;
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                if (is != null) {
                    byte[] magic = new byte[8];
                    int read = is.read(magic);
                    if (read == 8 && "!<arch>\n".equals(new String(magic, StandardCharsets.US_ASCII))) {
                        validDeb = true;
                    }
                }
            } catch (Exception ignored) {}

            desktopView.onDebSelected(fileName, fileSize, validDeb);
        }
    }

    private static class DesktopView extends View {
        private final MainActivity host;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint winPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint monoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint debBtnPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF[] appBtns = new RectF[]{new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
        private final RectF pickActionRect = new RectF();
        private final RectF closeRect = new RectF();

        private String activeApp = "DEB_INSTALLER";
        private String selectedDebName = "No .deb package selected";
        private String selectedDebInfo = "Tap 'Select .deb from Device' to load a Debian package";

        public DesktopView(MainActivity activity) {
            super(activity);
            this.host = activity;
            glassPaint.setColor(Color.argb(170, 15, 28, 46));
            winPaint.setColor(Color.argb(240, 11, 20, 34));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(2f);
            borderPaint.setColor(Color.argb(140, 56, 189, 248));
            titlePaint.setColor(Color.parseColor("#F8FAFC"));
            titlePaint.setTextSize(34f);
            titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            bodyPaint.setColor(Color.parseColor("#E2E8F0"));
            bodyPaint.setTextSize(23f);
            monoPaint.setColor(Color.parseColor("#38BDF8"));
            monoPaint.setTextSize(20f);
            monoPaint.setTypeface(Typeface.MONOSPACE);
            debBtnPaint.setColor(Color.parseColor("#0284C7"));
        }

        public void onDebSelected(String name, long bytes, boolean validHeader) {
            this.activeApp = "DEB_INSTALLER";
            this.selectedDebName = "Package: " + name + " (" + (bytes / 1024L) + " KB)";
            if (validHeader && name.endsWith(".deb")) {
                this.selectedDebInfo = "Status: VALID Debian Archive (!<arch>) • Ready for Hydro dpkg";
            } else {
                this.selectedDebInfo = "Status: Loaded file (Warning: Not a standard .deb ar header)";
            }
            invalidate();
        }

        private long getUsedRamMb() {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            return Math.min(Math.max(used, 78L), MAX_RAM_MB);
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
                if ("DEB_INSTALLER".equals(activeApp) && pickActionRect.contains(x, y)) {
                    host.openDebFilePicker();
                    return true;
                }
                String[] ids = {"FILES", "TERMINAL", "FIREFOX", "SETTINGS", "DEB_INSTALLER"};
                for (int i = 0; i < 5; i++) {
                    if (appBtns[i].contains(x, y)) {
                        activeApp = ids[i];
                        if ("DEB_INSTALLER".equals(ids[i])) host.openDebFilePicker();
                        invalidate();
                        return true;
                    }
                }
            }
            return super.onTouchEvent(event);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            canvas.drawRect(0, 0, w, h, bgPaint);

            canvas.drawRect(0, 0, w, 64f, glassPaint);
            canvas.drawText("Hydro Linux v0.1.7", 28f, 42f, titlePaint);
            canvas.drawText("30 FPS | RAM: " + getUsedRamMb() + "/4096 MB", w - 430f, 42f, monoPaint);

            String[] names = {"Files", "Terminal", "Firefox", "Settings", "Load .deb"};
            for (int i = 0; i < 5; i++) {
                float bx = 32f, by = 84f + i * 88f;
                appBtns[i].set(bx, by, bx + 190f, by + 72f);
                canvas.drawRoundRect(appBtns[i], 16f, 16f, i == 4 ? debBtnPaint : glassPaint);
                canvas.drawRoundRect(appBtns[i], 16f, 16f, borderPaint);
                canvas.drawText(names[i], bx + 26f, by + 44f, bodyPaint);
            }

            if (!"NONE".equals(activeApp)) {
                float wl = 250f, wt = 84f, wr = w - 40f, wb = h - 36f;
                RectF win = new RectF(wl, wt, wr, wb);
                canvas.drawRoundRect(win, 22f, 22f, winPaint);
                canvas.drawRoundRect(win, 22f, 22f, borderPaint);

                closeRect.set(wr - 52f, wt + 12f, wr - 16f, wt + 48f);
                Paint cp = new Paint(Paint.ANTI_ALIAS_FLAG); cp.setColor(Color.parseColor("#EF4444"));
                canvas.drawRoundRect(closeRect, 10f, 10f, cp);
                canvas.drawText("X", wr - 42f, wt + 38f, bodyPaint);

                if ("DEB_INSTALLER".equals(activeApp)) {
                    canvas.drawText("Hydro .deb Package Loader", wl + 28f, wt + 44f, titlePaint);
                    pickActionRect.set(wl + 28f, wt + 76f, wl + 390f, wt + 132f);
                    canvas.drawRoundRect(pickActionRect, 14f, 14f, debBtnPaint);
                    canvas.drawText("Select .deb from Device", wl + 52f, wt + 112f, bodyPaint);

                    canvas.drawText(selectedDebName, wl + 28f, wt + 185f, bodyPaint);
                    canvas.drawText(selectedDebInfo, wl + 28f, wt + 228f, monoPaint);
                } else {
                    canvas.drawText(activeApp + " (Preview Window)", wl + 28f, wt + 44f, titlePaint);
                    canvas.drawText("Click 'Load .deb' on the dock to import a .deb file from storage.", wl + 28f, wt + 110f, bodyPaint);
                }
            }
        }
    }
}
