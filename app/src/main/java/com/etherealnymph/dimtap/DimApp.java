package com.etherealnymph.dimtap;

import android.app.Application;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;

/** Store a local diagnostic only after a crash. Normal launches never parse preferences. */
public final class DimApp extends Application {
    private File report;
    private boolean checked;

    @Override
    public void onCreate() {
        super.onCreate();
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try (PrintWriter out = new PrintWriter(openFileOutput("last-crash", MODE_PRIVATE))) {
                error.printStackTrace(out);
            } catch (IOException | RuntimeException ignored) {
                // Let Android handle the original exception.
            } finally {
                if (previous != null) previous.uncaughtException(thread, error);
            }
        });
    }

    boolean hasCrashReport() {
        if (checked) return false;
        checked = true;
        report = getFileStreamPath("last-crash");
        return report.isFile();
    }

    String readReport() {
        if (report == null) report = getFileStreamPath("last-crash");
        try {
            return new String(Files.readAllBytes(report.toPath()), java.nio.charset.StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            return "";
        } finally {
            report.delete();
        }
    }
}
