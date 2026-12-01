package com.cb4;

import java.util.Locale;

/**
 * Bilingual RU / EN string table for the Android Java launcher of Cubic Battle 4.
 */
final class LauncherLocale {
    private LauncherLocale() { }

    static boolean defaultRussian() {
        String lang = Locale.getDefault().getLanguage();
        return "ru".equalsIgnoreCase(lang) || "uk".equalsIgnoreCase(lang) || "be".equalsIgnoreCase(lang);
    }

    static String navHub(boolean ru) {
        return ru ? "\u0418\u0433\u0440\u0430" : "Game";
    }

    static String navNews(boolean ru) {
        return ru ? "\u041d\u043e\u0432\u043e\u0441\u0442\u0438" : "News";
    }

    static String navSettings(boolean ru) {
        return ru ? "\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438" : "Settings";
    }

    static String navProfile(boolean ru) {
        return ru ? "\u041f\u0440\u043e\u0444\u0438\u043b\u044c" : "Profile";
    }

    static String launcherBadge(boolean ru) {
        return ru ? "CB4 LAUNCHER \u2022 ANDROID" : "CB4 LAUNCHER \u2022 ANDROID";
    }

    static String heroSubtitle(boolean ru) {
        return ru
                ? "\u041e\u0444\u0438\u0446\u0438\u0430\u043b\u044c\u043d\u044b\u0439 Java-\u043b\u0430\u0443\u043d\u0447\u0435\u0440 \u0434\u043b\u044f C/Vulkan-\u043a\u043b\u0438\u0435\u043d\u0442\u0430 Cubic Battle 4"
                : "Official Java launcher for the Cubic Battle 4 C/Vulkan client";
    }

    static String playBtn(boolean ru, boolean nativeReady) {
        if (nativeReady) {
            return ru ? "\u0418\u0413\u0420\u0410\u0422\u042c" : "PLAY NOW";
        }
        return ru ? "\u0417\u0410\u041f\u0423\u0421\u0422\u0418\u0422\u042c CB4" : "LAUNCH CB4";
    }

    static String channelLabel(boolean ru) {
        return ru ? "\u041a\u0430\u043d\u0430\u043b \u0441\u0431\u043e\u0440\u043a\u0438" : "Build channel";
    }

    static String channelAlpha(boolean ru) {
        return ru ? "Alpha 1.0 (C99)" : "Alpha 1.0 (C99)";
    }

    static String channelNightly(boolean ru) {
        return ru ? "Nightly Vulkan" : "Nightly Vulkan";
    }

    static String channelOffline(boolean ru) {
        return ru ? "\u0421\u043e\u043b\u043e-\u0442\u0435\u0441\u0442" : "Solo Test";
    }

    static String engineStatusTitle(boolean ru) {
        return ru ? "\u0421\u0442\u0430\u0442\u0443\u0441 C-\u044f\u0434\u0440\u0430 (libcb_game.so)" : "C Core Status (libcb_game.so)";
    }

    static String engineStatusReady(boolean ru, String abi) {
        return ru
                ? "\u0413\u043e\u0442\u043e\u0432 \u043a \u0437\u0430\u043f\u0443\u0441\u043a\u0443 \u2022 JNI \u043c\u043e\u0441\u0442 \u0430\u043a\u0442\u0438\u0432\u0435\u043d (" + abi + ")"
                : "Ready to launch \u2022 JNI bridge active (" + abi + ")";
    }

    static String engineStatusStub(boolean ru, String abi) {
        return ru
                ? "\u0420\u0435\u0436\u0438\u043c \u0438\u043d\u0442\u0435\u0440\u0444\u0435\u0439\u0441\u0430 \u2022 \u043e\u0436\u0438\u0434\u0430\u0435\u0442\u0441\u044f C-\u043c\u043e\u0434\u0443\u043b\u044c libcb_game.so (" + abi + ")"
                : "UI preview mode \u2022 awaiting C module libcb_game.so (" + abi + ")";
    }

    static String rosterTitle(boolean ru) {
        return ru ? "\u0411\u043e\u0439\u0446\u044b Cubic Battle 4" : "Cubic Battle 4 Fighters";
    }

    static String quickStatsTitle(boolean ru) {
        return ru ? "\u0421\u0432\u043e\u0434\u043a\u0430 \u043a\u043b\u0438\u0435\u043d\u0442\u0430" : "Client Summary";
    }

    static String statEngine(boolean ru) {
        return ru ? "\u0414\u0432\u0438\u0436\u043e\u043a: Pure C99 + Vulkan 1.0" : "Engine: Pure C99 + Vulkan 1.0";
    }

    static String statLauncher(boolean ru) {
        return ru ? "\u041e\u0431\u043e\u043b\u043e\u0447\u043a\u0430: Android Java SDK" : "Frontend: Android Java SDK";
    }

    static String newsHeader(boolean ru) {
        return ru ? "\u041e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u044f \u0438 \u043f\u0430\u0442\u0447\u043d\u043e\u0443\u0442\u044b" : "Updates & Patch Notes";
    }

    static String settingsHeader(boolean ru) {
        return ru ? "\u041f\u0430\u0440\u0430\u043c\u0435\u0442\u0440\u044b \u0437\u0430\u043f\u0443\u0441\u043a\u0430 \u0438\u0433\u0440\u044b" : "Game Launch Settings";
    }

    static String settingsHint(boolean ru) {
        return ru
                ? "\u0421\u043e\u0445\u0440\u0430\u043d\u044f\u044e\u0442\u0441\u044f \u043d\u0430\u043f\u0440\u044f\u043c\u0443\u044e \u0432 settings.dat \u2014 C-\u0434\u0432\u0438\u0436\u043e\u043a \u043f\u043e\u0434\u0445\u0432\u0430\u0442\u0438\u0442 \u0438\u0445 \u043f\u0440\u0438 \u0441\u0442\u0430\u0440\u0442\u0435."
                : "Saved directly to settings.dat \u2014 the C engine reads them at startup.";
    }

    static String optLang(boolean ru) {
        return ru ? "\u042f\u0437\u044b\u043a \u0438\u043d\u0442\u0435\u0440\u0444\u0435\u0439\u0441\u0430 \u0438 \u0438\u0433\u0440\u044b" : "Launcher & Game Language";
    }

    static String optMusic(boolean ru, int vol) {
        return (ru ? "\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c \u043c\u0443\u0437\u044b\u043a\u0438: " : "Music Volume: ") + vol + "%";
    }

    static String optHitboxes(boolean ru) {
        return ru ? "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u0445\u0438\u0442\u0431\u043e\u043a\u0441\u044b \u0432 \u0431\u043e\u044e" : "Show Combat Hitboxes";
    }

    static String optWinter(boolean ru) {
        return ru ? "\u0417\u0438\u043c\u043d\u044f\u044f \u0442\u0435\u043c\u0430 \u0430\u0440\u0435\u043d\u044b" : "Winter Arena Theme";
    }

    static String optFps(boolean ru) {
        return ru ? "\u0421\u0447\u0451\u0442\u0447\u0438\u043a FPS (Vulkan)" : "FPS Counter (Vulkan)";
    }

    static String optNotif(boolean ru) {
        return ru ? "\u0424\u043e\u043d\u043e\u0432\u044b\u0439 \u043f\u0440\u0438\u0437\u044b\u0432 \u0432 \u043e\u043d\u043b\u0430\u0439\u043d" : "Background Online Call";
    }

    static String profileHeader(boolean ru) {
        return ru ? "\u041f\u0440\u043e\u0444\u0438\u043b\u044c \u0438 \u043b\u043e\u043a\u0430\u043b\u044c\u043d\u044b\u0435 \u0434\u0430\u043d\u043d\u044b\u0435" : "Player Profile & Local Data";
    }

    static String nickLabel(boolean ru) {
        return ru ? "\u0418\u0433\u0440\u043e\u0432\u043e\u0439 \u043d\u0438\u043a\u043d\u0435\u0439\u043c" : "Player Nickname";
    }

    static String nickHint(boolean ru) {
        return ru ? "\u0412\u0432\u0435\u0434\u0438\u0442\u0435 \u043d\u0438\u043a (A-Z, 0-9, _)" : "Enter nickname (A-Z, 0-9, _)";
    }

    static String saveNickBtn(boolean ru) {
        return ru ? "\u0421\u043e\u0445\u0440\u0430\u043d\u0438\u0442\u044c \u043d\u0438\u043a" : "Save Nickname";
    }

    static String nickSavedToast(boolean ru) {
        return ru ? "\u041f\u0440\u043e\u0444\u0438\u043b\u044c \u043b\u0430\u0443\u043d\u0447\u0435\u0440\u0430 \u0441\u043e\u0445\u0440\u0430\u043d\u0451\u043d" : "Launcher profile saved";
    }

    static String cupsTitle(boolean ru) {
        return ru ? "\u041a\u0443\u0431\u043a\u0438" : "Cups";
    }

    static String candiesTitle(boolean ru) {
        return ru ? "\u041b\u0435\u0434\u0435\u043d\u0446\u044b" : "Candies";
    }

    static String selectedClassTitle(boolean ru) {
        return ru ? "\u0410\u043a\u0442\u0438\u0432\u043d\u044b\u0439 \u043a\u043b\u0430\u0441\u0441" : "Selected Class";
    }

    static String unlockedTitle(boolean ru) {
        return ru ? "\u041e\u0442\u043a\u0440\u044b\u0442\u043e \u0431\u043e\u0439\u0446\u043e\u0432" : "Fighters Unlocked";
    }

    static String stubDialogTitle(boolean ru) {
        return ru ? "\u0417\u0430\u043f\u0443\u0441\u043a Cubic Battle 4 (C Engine)" : "Launch Cubic Battle 4 (C Engine)";
    }

    static String stubDialogBody(boolean ru, String channel, String abi, String langName, int vol) {
        if (ru) {
            return "\u041b\u0430\u0443\u043d\u0447\u0435\u0440 \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u0432 \u0440\u0435\u0436\u0438\u043c\u0435 \u0438\u043d\u0442\u0435\u0440\u0444\u0435\u0439\u0441\u0430 (UI-only APK).\n\n"
                    + "\u041d\u0430\u0442\u0438\u0432\u043d\u0430\u044f \u0431\u0438\u0431\u043b\u0438\u043e\u0442\u0435\u043a\u0430 libcb_game.so \u043d\u0430 \u0421\u0438 \u0432 \u044d\u0442\u0443 \u0441\u0431\u043e\u0440\u043a\u0443 \u043f\u043e\u043a\u0430 \u043d\u0435 \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u0430, "
                    + "\u043d\u043e \u043a\u043e\u043d\u0444\u0438\u0433\u0443\u0440\u0430\u0446\u0438\u044f \u0443\u0436\u0435 \u0437\u0430\u043f\u0438\u0441\u0430\u043d\u0430 \u0432 settings.dat \u0438 \u0433\u043e\u0442\u043e\u0432\u0430 \u0434\u043b\u044f GameActivity:\n\n"
                    + "\u2022 \u041a\u0430\u043d\u0430\u043b: " + channel + "\n"
                    + "\u2022 \u0410\u0440\u0445\u0438\u0442\u0435\u043a\u0442\u0443\u0440\u0430: " + abi + "\n"
                    + "\u2022 \u042f\u0437\u044b\u043a: " + langName + " \u2022 \u041c\u0443\u0437\u044b\u043a\u0430: " + vol + "%\n\n"
                    + "\u041a\u0430\u043a \u0442\u043e\u043b\u044c\u043a\u043e libcb_game.so \u0441\u043e\u0431\u0438\u0440\u0430\u0435\u0442\u0441\u044f \u0447\u0435\u0440\u0435\u0437 Android NDK, \u044d\u0442\u0430 \u043a\u043d\u043e\u043f\u043a\u0430 \u0430\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u043e\u0442\u043a\u0440\u044b\u0432\u0430\u0435\u0442 Vulkan-\u0438\u0433\u0440\u0443.";
        }
        return "The launcher is currently running in UI-only APK mode.\n\n"
                + "The native C library (libcb_game.so) is not bundled in this build yet, "
                + "but your launch parameters are already written to settings.dat for GameActivity:\n\n"
                + "\u2022 Channel: " + channel + "\n"
                + "\u2022 Device ABI: " + abi + "\n"
                + "\u2022 Language: " + langName + " \u2022 Music: " + vol + "%\n\n"
                + "Once libcb_game.so is compiled with the Android NDK, this button automatically starts the C/Vulkan game.";
    }

    static String closeBtn(boolean ru) {
        return ru ? "\u041f\u043e\u043d\u044f\u0442\u043d\u043e" : "Got it";
    }
}
