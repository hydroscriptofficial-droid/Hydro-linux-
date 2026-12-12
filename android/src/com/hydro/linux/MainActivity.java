package com.hydro.linux;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.GZIPInputStream;

public class MainActivity extends Activity {
    private static final long MAX_RAM_MB = 4096L;
    private static final long FRAME_INTERVAL_NS = 33_333_333L; // ล็อก 30 FPS Smooth
    private static final int REQ_PICK_DEB = 2020;

    private DesktopView desktopView;
    private LinearLayout terminalInputBar;
    private EditText cmdInput;

    private File rootfsDir;
    private File currentDir;
    private File dpkgDbDir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initHydroRootfs();

        FrameLayout container = new FrameLayout(this);
        desktopView = new DesktopView(this);
        container.addView(desktopView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        // แถบพิมพ์คำสั่ง Terminal ด้านล่าง (แสดงเฉพาะตอนเปิดหน้าต่าง Terminal)
        terminalInputBar = new LinearLayout(this);
        terminalInputBar.setOrientation(LinearLayout.HORIZONTAL);
        terminalInputBar.setBackgroundColor(Color.parseColor("#0F172A"));
        terminalInputBar.setPadding(16, 8, 16, 8);

        cmdInput = new EditText(this);
        cmdInput.setHint("Type Linux command (e.g. ls -la, uname -a, free -m, hydro-pkg list)...");
        cmdInput.setHintTextColor(Color.parseColor("#64748B"));
        cmdInput.setTextColor(Color.parseColor("#38BDF8"));
        cmdInput.setTypeface(Typeface.MONOSPACE);
        cmdInput.setSingleLine(true);
        cmdInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        cmdInput.setImeOptions(EditorInfo.IME_ACTION_SEND);
        cmdInput.setOnEditorActionListener(new android.widget.TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(android.widget.TextView v, int actionId, android.view.KeyEvent event) {
                submitTerminalCommand();
                return true;
            }
        });

        Button runBtn = new Button(this);
        runBtn.setText("RUN");
        runBtn.setTextColor(Color.WHITE);
        runBtn.setBackgroundColor(Color.parseColor("#0284C7"));
        runBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { submitTerminalCommand(); }
        });

        LinearLayout.LayoutParams editParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        terminalInputBar.addView(cmdInput, editParams);
        terminalInputBar.addView(runBtn);

        FrameLayout.LayoutParams barParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        barParams.setMargins(245, 0, 44, 42);
        container.addView(terminalInputBar, barParams);

        setContentView(container);
        updateTerminalBarVisibility(true);
    }

    private void initHydroRootfs() {
        rootfsDir = new File(getFilesDir(), "rootfs");
        File homeDir = new File(rootfsDir, "home/hydro");
        File binDir = new File(rootfsDir, "usr/bin");
        dpkgDbDir = new File(rootfsDir, "var/lib/hydro-dpkg");
        homeDir.mkdirs();
        binDir.mkdirs();
        dpkgDbDir.mkdirs();
        currentDir = homeDir;

        File welcome = new File(homeDir, "welcome.txt");
        if (!welcome.exists()) {
            try (FileWriter fw = new FileWriter(welcome)) {
                fw.write("Welcome to Hydro Linux v0.2.0 User-Space RootFS!\nRAM Ceiling: 4096 MB\n");
            } catch (IOException ignored) {}
        }
    }

    public void updateTerminalBarVisibility(boolean visible) {
        if (terminalInputBar != null) {
            terminalInputBar.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    private void submitTerminalCommand() {
        String raw = cmdInput.getText().toString().trim();
        if (raw.isEmpty()) return;
        cmdInput.setText("");
        desktopView.appendTerminalLine("hydro@linux:" + getVirtualPath(currentDir) + "$ " + raw);
        String out = executeHydroShell(raw);
        if (!out.isEmpty()) {
            for (String line : out.split("\n")) {
                desktopView.appendTerminalLine(line);
            }
        }
    }

    private String getVirtualPath(File dir) {
        String rootPath = rootfsDir.getAbsolutePath();
        String abs = dir.getAbsolutePath();
        if (abs.equals(rootPath)) return "/";
        if (abs.startsWith(rootPath)) return abs.substring(rootPath.length());
        return abs;
    }

    private String executeHydroShell(String cmd) {
        if ("clear".equals(cmd)) {
            desktopView.clearTerminal();
            return "";
        }
        if ("help".equals(cmd)) {
            return "Built-in & POSIX commands: ls, pwd, cd <dir>, cat <file>, uname -a, free -m, hydro-pkg list, clear";
        }
        if ("pwd".equals(cmd)) {
            return getVirtualPath(currentDir);
        }
        if (cmd.equals("cd") || cmd.startsWith("cd ")) {
            String target = cmd.equals("cd") ? "/home/hydro" : cmd.substring(3).trim();
            File next;
            if (target.startsWith("/")) {
                next = new File(rootfsDir, target.substring(1));
            } else if ("..".equals(target)) {
                File p = currentDir.getParentFile();
                next = (p != null && p.getAbsolutePath().startsWith(rootfsDir.getAbsolutePath())) ? p : rootfsDir;
            } else {
                next = new File(currentDir, target);
            }
            if (next.exists() && next.isDirectory()) {
                currentDir = next;
                return "";
            }
            return "sh: cd: " + target + ": No such directory";
        }
        if ("free -m".equals(cmd) || "free".equals(cmd)) {
            long used = desktopView.getUsedRamMb();
            return String.format(Locale.US,
                    "              total        used        free\nMem:           4096         %3d        %4d (On-Demand Cap 4GB)",
                    used, 4096L - used);
        }
        if ("hydro-pkg list".equals(cmd)) {
            File[] pkgs = dpkgDbDir.listFiles();
            if (pkgs == null || pkgs.length == 0) {
                return "No .deb packages installed yet. Use 'Install .deb' button to unpack a package.";
            }
            StringBuilder sb = new StringBuilder("Installed Hydro .deb packages:\n");
            for (File f : pkgs) sb.append("  - ").append(f.getName().replace(".info", "")).append("\n");
            return sb.toString().trim();
        }

        // รันคำสั่งจริงผ่าน /system/bin/sh ใน Sandbox
        try {
            ProcessBuilder pb = new ProcessBuilder("/system/bin/sh", "-c", cmd);
            pb.directory(currentDir);
            pb.redirectErrorStream(true);
            Map<String, String> env = pb.environment();
            String customBin = new File(rootfsDir, "usr/bin").getAbsolutePath() + ":" + new File(rootfsDir, "bin").getAbsolutePath();
            env.put("HOME", new File(rootfsDir, "home/hydro").getAbsolutePath());
            env.put("HYDRO_ROOTFS", rootfsDir.getAbsolutePath());
            env.put("PATH", customBin + ":/system/bin:/system/xbin");

            Process proc = pb.start();
            StringBuilder output = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(proc.getInputStream()))) {
                String line;
                int lines = 0;
                while ((line = br.readLine()) != null && lines < 40) {
                    output.append(line).append("\n");
                    lines++;
                }
            }
            proc.waitFor();
            return output.toString().trim();
        } catch (Exception e) {
            return "sh: error: " + e.getMessage();
        }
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
            String fileName = "package.deb";
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIdx >= 0) fileName = cursor.getString(nameIdx);
                }
            } catch (Exception ignored) {}
            installDebFromUri(uri, fileName);
        }
    }

    // แกะไฟล์ .deb จริง (อ่าน ar archive -> แตก data.tar.gz / data.tar ลง rootfs)
    private void installDebFromUri(Uri uri, String fileName) {
        try (InputStream rawIn = getContentResolver().openInputStream(uri)) {
            if (rawIn == null) {
                desktopView.onDebResult(fileName, false, "Cannot open input stream.");
                return;
            }
            byte[] allBytes = readAllBytes(rawIn);
            if (allBytes.length < 8 || !"!<arch>\n".equals(new String(allBytes, 0, 8, StandardCharsets.US_ASCII))) {
                desktopView.onDebResult(fileName, false, "Invalid .deb header (missing !<arch> magic).");
                return;
            }

            int pos = 8;
            int extractedFiles = 0;
            String controlSummary = "";

            while (pos + 60 <= allBytes.length) {
                String memberName = new String(allBytes, pos, 16, StandardCharsets.US_ASCII).trim();
                if (memberName.endsWith("/")) memberName = memberName.substring(0, memberName.length() - 1);
                String sizeStr = new String(allBytes, pos + 48, 10, StandardCharsets.US_ASCII).trim();
                int memberSize = Integer.parseInt(sizeStr);
                int dataStart = pos + 60;
                int dataEnd = Math.min(allBytes.length, dataStart + memberSize);

                if (memberName.startsWith("control.tar")) {
                    byte[] slice = Arrays.copyOfRange(allBytes, dataStart, dataEnd);
                    controlSummary = inspectControlTar(slice, memberName.endsWith(".gz"));
                } else if (memberName.startsWith("data.tar")) {
                    byte[] slice = Arrays.copyOfRange(allBytes, dataStart, dataEnd);
                    extractedFiles += extractTarPayload(slice, memberName.endsWith(".gz"), rootfsDir);
                }

                pos = dataStart + memberSize;
                if ((pos & 1) == 1) pos++; // ar alignment 2-byte boundary
            }

            File record = new File(dpkgDbDir, fileName + ".info");
            try (FileWriter fw = new FileWriter(record)) {
                fw.write("PackageFile: " + fileName + "\nExtractedFiles: " + extractedFiles + "\n" + controlSummary);
            }

            desktopView.onDebResult(fileName, true,
                    "Installed into /rootfs (" + extractedFiles + " files unpacked). Run 'hydro-pkg list' in Terminal!");
        } catch (Exception e) {
            desktopView.onDebResult(fileName, false, "Unpack error: " + e.getMessage());
        }
    }

    private String inspectControlTar(byte[] payload, boolean gzipped) {
        try {
            InputStream in = new ByteArrayInputStream(payload);
            if (gzipped) in = new GZIPInputStream(in);
            byte[] header = new byte[512];
            while (readFully(in, header) == 512) {
                if (header[0] == 0) break;
                String name = extractTarString(header, 0, 100);
                long size = parseOctal(header, 124, 12);
                long padded = ((size + 511L) / 512L) * 512L;
                if (name.endsWith("control") && size > 0 && size < 65536) {
                    byte[] buf = new byte[(int) size];
                    readFully(in, buf);
                    long rem = padded - size;
                    if (rem > 0) in.skip(rem);
                    return new String(buf, StandardCharsets.UTF_8);
                } else {
                    in.skip(padded);
                }
            }
        } catch (Exception ignored) {}
        return "";
    }

    private int extractTarPayload(byte[] payload, boolean gzipped, File destRoot) throws IOException {
        InputStream in = new ByteArrayInputStream(payload);
        if (gzipped) in = new GZIPInputStream(in);
        byte[] header = new byte[512];
        int count = 0;

        while (readFully(in, header) == 512) {
            if (header[0] == 0) break;
            String rawPath = extractTarString(header, 0, 100);
            String prefix = extractTarString(header, 345, 155);
            if (!prefix.isEmpty()) rawPath = prefix + "/" + rawPath;
            if (rawPath.startsWith("./")) rawPath = rawPath.substring(2);
            if (rawPath.startsWith("/")) rawPath = rawPath.substring(1);

            long size = parseOctal(header, 124, 12);
            char typeFlag = (char) header[156];
            long padded = ((size + 511L) / 512L) * 512L;

            if (!rawPath.isEmpty() && !rawPath.contains("..")) {
                File outFile = new File(destRoot, rawPath);
                if (typeFlag == '5' || rawPath.endsWith("/")) {
                    outFile.mkdirs();
                } else if (typeFlag == '0' || typeFlag == 0) {
                    if (outFile.getParentFile() != null) outFile.getParentFile().mkdirs();
                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        long remaining = size;
                        byte[] buf = new byte[4096];
                        while (remaining > 0) {
                            int toRead = (int) Math.min(buf.length, remaining);
                            int r = in.read(buf, 0, toRead);
                            if (r <= 0) break;
                            fos.write(buf, 0, r);
                            remaining -= r;
                        }
                    }
                    outFile.setExecutable(true, false);
                    count++;
                    long skipBytes = padded - size;
                    if (skipBytes > 0) in.skip(skipBytes);
                    continue;
                }
            }
            if (padded > 0) in.skip(padded);
        }
        return count;
    }

    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int r;
        while ((r = is.read(buf)) != -1) baos.write(buf, 0, r);
        return baos.toByteArray();
    }

    private static int readFully(InputStream is, byte[] buf) throws IOException {
        int off = 0;
        while (off < buf.length) {
            int r = is.read(buf, off, buf.length - off);
            if (r < 0) break;
            off += r;
        }
        return off;
    }

    private static String extractTarString(byte[] buf, int offset, int len) {
        int end = offset;
        while (end < offset + len && buf[end] != 0) end++;
        return new String(buf, offset, end - offset, StandardCharsets.US_ASCII).trim();
    }

    private static long parseOctal(byte[] buf, int offset, int len) {
        String s = extractTarString(buf, offset, len).replaceAll("[^0-7]", "");
        return s.isEmpty() ? 0L : Long.parseLong(s, 8);
    }

    public List<String> listRootfsEntries() {
        List<String> items = new ArrayList<>();
        File[] files = currentDir.listFiles();
        if (files != null) {
            Arrays.sort(files, new Comparator<File>() {
                @Override public int compare(File a, File b) { return a.getName().compareTo(b.getName()); }
            });
            for (File f : files) {
                items.add((f.isDirectory() ? "[DIR]  " : "[FILE] ") + f.getName() + (f.isFile() ? " (" + f.length() + " B)" : "/"));
            }
        }
        if (items.isEmpty()) items.add("(empty directory)");
        return items;
    }

    private static class DesktopView extends View implements Choreographer.FrameCallback {
        private final MainActivity host;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint winPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint monoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint accentBtn = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF[] dockBtns = new RectF[]{new RectF(), new RectF(), new RectF(), new RectF()};
        private final RectF pickDebBtn = new RectF();
        private final RectF closeBtn = new RectF();

        private String activeApp = "TERMINAL";
        private final List<String> termLines = new ArrayList<>();
        private String debStatusTitle = "Ready to unpack .deb packages into /rootfs";
        private String debStatusDetail = "Supports standard Debian ar + data.tar.gz / data.tar archives";
        private long lastFrameNs = 0L;
        private float smoothFps = 30.0f;

        public DesktopView(MainActivity activity) {
            super(activity);
            this.host = activity;
            glassPaint.setColor(Color.argb(175, 15, 28, 46));
            winPaint.setColor(Color.argb(242, 9, 17, 30));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(2f);
            borderPaint.setColor(Color.argb(145, 56, 189, 248));
            titlePaint.setColor(Color.parseColor("#F8FAFC"));
            titlePaint.setTextSize(32f);
            titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            bodyPaint.setColor(Color.parseColor("#E2E8F0"));
            bodyPaint.setTextSize(22f);
            monoPaint.setColor(Color.parseColor("#38BDF8"));
            monoPaint.setTextSize(20f);
            monoPaint.setTypeface(Typeface.MONOSPACE);
            accentBtn.setColor(Color.parseColor("#0284C7"));

            termLines.add("Hydro Linux v0.2.0 [aarch64-android-sandbox]");
            termLines.add("Memory Policy: On-Demand (Ceiling 4096 MB) | Display: 30 FPS Smooth");
            termLines.add("Type 'help' or 'hydro-pkg list' below and press RUN.");
            Choreographer.getInstance().postFrameCallback(this);
        }

        public void appendTerminalLine(String line) {
            termLines.add(line);
            while (termLines.size() > 16) termLines.remove(0);
            invalidate();
        }

        public void clearTerminal() {
            termLines.clear();
            invalidate();
        }

        public void onDebResult(String fileName, boolean ok, String detail) {
            activeApp = "DEB";
            host.updateTerminalBarVisibility(false);
            debStatusTitle = (ok ? "[INSTALLED] " : "[FAILED] ") + fileName;
            debStatusDetail = detail;
            invalidate();
        }

        public long getUsedRamMb() {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            return Math.min(Math.max(used, 88L), MAX_RAM_MB);
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            if (lastFrameNs == 0L || (frameTimeNanos - lastFrameNs) >= (FRAME_INTERVAL_NS - 2_000_000L)) {
                if (lastFrameNs > 0L) {
                    float inst = 1_000_000_000f / Math.max(1L, frameTimeNanos - lastFrameNs);
                    smoothFps = smoothFps * 0.85f + Math.min(30.0f, inst) * 0.15f;
                }
                lastFrameNs = frameTimeNanos;
                invalidate();
            }
            Choreographer.getInstance().postFrameCallback(this);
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
                if (!"NONE".equals(activeApp) && closeBtn.contains(x, y)) {
                    activeApp = "NONE";
                    host.updateTerminalBarVisibility(false);
                    invalidate();
                    return true;
                }
                if ("DEB".equals(activeApp) && pickDebBtn.contains(x, y)) {
                    host.openDebFilePicker();
                    return true;
                }
                String[] ids = {"TERMINAL", "FILES", "DEB", "FIREFOX"};
                for (int i = 0; i < 4; i++) {
                    if (dockBtns[i].contains(x, y)) {
                        activeApp = ids[i];
                        host.updateTerminalBarVisibility("TERMINAL".equals(ids[i]));
                        if ("DEB".equals(ids[i])) host.openDebFilePicker();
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

            // Top Bar
            canvas.drawRect(0, 0, w, 62f, glassPaint);
            canvas.drawText("Hydro Linux v0.2.0", 26f, 40f, titlePaint);
            canvas.drawText(String.format(Locale.US, "%.1f FPS | RAM %d / 4096 MB", smoothFps, getUsedRamMb()), w - 490f, 40f, monoPaint);

            // Left App Dock
            String[] labels = {"Terminal", "Files", "Install .deb", "Firefox"};
            for (int i = 0; i < 4; i++) {
                float bx = 28f, by = 82f + i * 96f;
                dockBtns[i].set(bx, by, bx + 195f, by + 78f);
                canvas.drawRoundRect(dockBtns[i], 16f, 16f, i == 2 ? accentBtn : glassPaint);
                canvas.drawRoundRect(dockBtns[i], 16f, 16f, borderPaint);
                canvas.drawText(labels[i], bx + 24f, by + 47f, bodyPaint);
            }

            if (!"NONE".equals(activeApp)) {
                float wl = 245f, wt = 82f, wr = w - 44f, wb = h - 38f;
                RectF win = new RectF(wl, wt, wr, wb);
                canvas.drawRoundRect(win, 20f, 20f, winPaint);
                canvas.drawRoundRect(win, 20f, 20f, borderPaint);

                closeBtn.set(wr - 50f, wt + 12f, wr - 14f, wt + 46f);
                Paint cp = new Paint(Paint.ANTI_ALIAS_FLAG);
                cp.setColor(Color.parseColor("#EF4444"));
                canvas.drawRoundRect(closeBtn, 10f, 10f, cp);
                canvas.drawText("X", wr - 40f, wt + 37f, bodyPaint);

                if ("TERMINAL".equals(activeApp)) {
                    canvas.drawText("Hydro Shell (Live POSIX Sandbox)", wl + 24f, wt + 40f, titlePaint);
                    float y = wt + 82f;
                    for (String line : termLines) {
                        canvas.drawText(line, wl + 24f, y, monoPaint);
                        y += 27f;
                    }
                } else if ("FILES".equals(activeApp)) {
                    canvas.drawText("Hydro RootFS Explorer: " + host.getVirtualPath(host.currentDir), wl + 24f, wt + 40f, titlePaint);
                    float y = wt + 86f;
                    for (String entry : host.listRootfsEntries()) {
                        canvas.drawText(entry, wl + 24f, y, monoPaint);
                        y += 30f;
                        if (y > wb - 30f) break;
                    }
                } else if ("DEB".equals(activeApp)) {
                    canvas.drawText("Hydro .deb Package Installer", wl + 24f, wt + 40f, titlePaint);
                    pickDebBtn.set(wl + 24f, wt + 70f, wl + 380f, wt + 124f);
                    canvas.drawRoundRect(pickDebBtn, 14f, 14f, accentBtn);
                    canvas.drawText("Select .deb File from Device", wl + 46f, wt + 104f, bodyPaint);

                    canvas.drawText(debStatusTitle, wl + 24f, wt + 175f, bodyPaint);
                    canvas.drawText(debStatusDetail, wl + 24f, wt + 215f, monoPaint);
                } else if ("FIREFOX".equals(activeApp)) {
                    canvas.drawText("Firefox Launcher (Bridge to Android Browser)", wl + 24f, wt + 40f, titlePaint);
                    canvas.drawText("RootFS Path: /data/data/com.hydro.linux/files/rootfs", wl + 24f, wt + 95f, monoPaint);
                }
            }
        }
    }
}
