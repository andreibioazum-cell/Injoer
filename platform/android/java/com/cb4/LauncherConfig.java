package com.cb4;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Reads and writes the launcher preferences and synchronises with the C game's
 * plain-text data files (settings.dat, progress.dat, auth.dat) inside getFilesDir().
 */
final class LauncherConfig {
    private static final String PREFS = "cb4_launcher";
    private static final String SETTINGS_FILE = "settings.dat";
    private static final String PROGRESS_FILE = "progress.dat";
    private static final String AUTH_FILE = "auth.dat";

    int language;
    boolean hitboxes = true;
    int musicVol = 70;
    boolean winter = true;
    boolean showFps = false;
    int legal = 0;

    int channel = 0;
    boolean backgroundCalls = true;
    String savedNick = "";

    int cups = 0;
    int candies = 0;
    int selectedClass = 0;
    int unlockedCount = 1;

    static LauncherConfig load(Context context) {
        LauncherConfig cfg = new LauncherConfig();
        cfg.language = LauncherLocale.defaultRussian() ? 1 : 0;

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        cfg.channel = prefs.getInt("channel", 0);
        cfg.backgroundCalls = prefs.getBoolean("bg_calls", true);
        cfg.savedNick = prefs.getString("nick", "");

        File filesDir = context.getFilesDir();
        cfg.readSettingsFile(new File(filesDir, SETTINGS_FILE));
        cfg.readProgressFile(new File(filesDir, PROGRESS_FILE));
        cfg.readAuthFile(new File(filesDir, AUTH_FILE));
        return cfg;
    }

    private void readSettingsFile(File file) {
        if (!file.isFile()) return;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length != 2) continue;
                int val = Integer.parseInt(parts[1]);
                switch (parts[0]) {
                    case "lang":
                        language = val != 0 ? 1 : 0;
                        break;
                    case "hitboxes":
                        hitboxes = val != 0;
                        break;
                    case "musicvol":
                        musicVol = Math.max(0, Math.min(100, val));
                        break;
                    case "winter":
                        winter = val != 0;
                        break;
                    case "showfps":
                        showFps = val != 0;
                        break;
                    case "legal":
                        legal = val;
                        break;
                    default:
                        break;
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void readProgressFile(File file) {
        if (!file.isFile()) return;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            if (line == null) return;
            String[] p = line.trim().split("\\s+");
            if (p.length >= 5) {
                cups = Math.max(0, Integer.parseInt(p[0]));
                selectedClass = Math.max(0, Math.min(5, Integer.parseInt(p[1])));
                int azum = Integer.parseInt(p[2]) != 0 ? 1 : 0;
                int santa = Integer.parseInt(p[3]) != 0 ? 1 : 0;
                candies = Math.max(0, Integer.parseInt(p[4]));
                int ebuc = p.length >= 16 && Integer.parseInt(p[15]) != 0 ? 1 : 0;
                int astra = p.length >= 19 && Integer.parseInt(p[18]) != 0 ? 1 : 0;
                unlockedCount = 1 + azum + santa + ebuc + astra;
            }
        } catch (Exception ignored) {
        }
    }

    private void readAuthFile(File file) {
        if (!file.isFile()) return;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            if (line != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length >= 1 && !parts[0].isEmpty()) {
                    savedNick = parts[0];
                }
            }
        } catch (Exception ignored) {
        }
    }

    void save(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putInt("channel", channel)
                .putBoolean("bg_calls", backgroundCalls)
                .putString("nick", savedNick == null ? "" : savedNick.trim())
                .apply();

        File dir = context.getFilesDir();
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File target = new File(dir, SETTINGS_FILE);
        File tmp = new File(dir, SETTINGS_FILE + ".tmp");
        String body = "lang " + (language != 0 ? 1 : 0) + "\n"
                + "hitboxes " + (hitboxes ? 1 : 0) + "\n"
                + "musicvol " + Math.max(0, Math.min(100, musicVol)) + "\n"
                + "winter " + (winter ? 1 : 0) + "\n"
                + "showfps " + (showFps ? 1 : 0) + "\n"
                + "legal " + legal + "\n";
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(body.getBytes(StandardCharsets.UTF_8));
            out.flush();
            //noinspection ResultOfMethodCallIgnored
            tmp.renameTo(target);
        } catch (Exception ignored) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    boolean isRussian() {
        return language != 0;
    }

    String selectedClassName() {
        boolean ru = isRussian();
        switch (selectedClass) {
            case 1: return ru ? "\u0410\u0437\u0443\u043c" : "Azum";
            case 2: return ru ? "\u0414\u0435\u0434 \u041c\u043e\u0440\u043e\u0437" : "Santa";
            case 3: return "ebuC";
            case 4:
            case 5: return ru ? "\u0410\u0441\u0442\u0440\u0430" : "Astra";
            default: return ru ? "\u041e\u0431\u044b\u0447\u043d\u044b\u0439" : "Ordinary";
        }
    }

    static String primaryAbi() {
        String[] abis = Build.SUPPORTED_ABIS;
        return (abis != null && abis.length > 0) ? abis[0] : "arm64-v8a";
    }

    static boolean isNativeLibraryInstalled(Context context) {
        try {
            String libDir = context.getApplicationInfo().nativeLibraryDir;
            if (libDir != null && new File(libDir, "libcb_game.so").isFile()) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            System.loadLibrary("cb_game");
            return true;
        } catch (UnsatisfiedLinkError ignored) {
            return false;
        }
    }
}
