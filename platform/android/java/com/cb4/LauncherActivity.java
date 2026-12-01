package com.cb4;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Main Android Java Launcher Activity for Cubic Battle 4.
 * Adaptive UI: Navigation Rail in landscape, Bottom Navigation Bar in portrait.
 * Synchronises launch settings with settings.dat and launches GameActivity
 * when the C native library (libcb_game.so) is bundled, or shows a clean
 * UI-preview modal when built in Java-only launcher mode.
 */
public final class LauncherActivity extends Activity {
    private static final String POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";
    private static final int REQUEST_NOTIFICATIONS = 4202;
    private static final String KEY_TAB = "active_tab";

    private LauncherConfig config;
    private boolean nativeReady;
    private int activeTab = 0;
    private FrameLayout pageContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(LauncherUi.BG_NAV);
            getWindow().setNavigationBarColor(LauncherUi.BG_NAV);
        }
        if (savedInstanceState != null) {
            activeTab = savedInstanceState.getInt(KEY_TAB, 0);
        }

        config = LauncherConfig.load(this);
        nativeReady = LauncherConfig.isNativeLibraryInstalled(this);
        config.save(this);

        requestNotificationPermissionIfNeeded();
        if (config.backgroundCalls && nativeReady) {
            try {
                PresenceJobService.schedule(this);
            } catch (RuntimeException ignored) {
            }
        }
        rebuildShell();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (config != null) {
            config = LauncherConfig.load(this);
            nativeReady = LauncherConfig.isNativeLibraryInstalled(this);
            renderActivePage();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, activeTab);
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] { POST_NOTIFICATIONS }, REQUEST_NOTIFICATIONS);
        }
    }

    private boolean isLandscape() {
        return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    private void rebuildShell() {
        boolean landscape = isLandscape();
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        shell.setBackground(LauncherUi.gradientBox(
                LauncherUi.BG_TOP, LauncherUi.BG_DEEP, 0, 0, 0f));

        pageContainer = new FrameLayout(this);

        if (landscape) {
            shell.addView(buildSideRail(), new LinearLayout.LayoutParams(
                    LauncherUi.dp(this, 196), ViewGroup.LayoutParams.MATCH_PARENT));
            shell.addView(pageContainer, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        } else {
            shell.addView(buildTopBar(), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            shell.addView(pageContainer, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            shell.addView(buildBottomNav(), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        setContentView(shell);
        renderActivePage();
    }

    private View buildTopBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(LauncherUi.BG_NAV);
        int px = LauncherUi.dp(this, 16);
        int py = LauncherUi.dp(this, 12);
        bar.setPadding(px, py, px, py);

        int iconSize = LauncherUi.dp(this, 32);
        ImageView icon = new ImageView(this);
        Bitmap bmp = LauncherUi.loadRoundedAsset(this, "icon.png", iconSize, LauncherUi.dp(this, 8));
        if (bmp != null) icon.setImageBitmap(bmp);
        bar.addView(icon, new LinearLayout.LayoutParams(iconSize, iconSize));
        bar.addView(LauncherUi.spacer(this, 10, 0));

        TextView title = LauncherUi.label(this, "CB4 Launcher", 17f, LauncherUi.TEXT_PRIMARY, true);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String nick = (config.savedNick != null && !config.savedNick.isEmpty())
                ? config.savedNick
                : (config.isRussian() ? "\u0413\u043e\u0441\u0442\u044c" : "Guest");
        bar.addView(LauncherUi.pill(this, nick, LauncherUi.CARD_ELEVATED,
                LauncherUi.CARD_STROKE, LauncherUi.ACCENT_GOLD));
        return bar;
    }

    private View buildSideRail() {
        boolean ru = config.isRussian();
        LinearLayout rail = new LinearLayout(this);
        rail.setOrientation(LinearLayout.VERTICAL);
        rail.setBackgroundColor(LauncherUi.BG_NAV);
        int p = LauncherUi.dp(this, 14);
        rail.setPadding(p, p, p, p);

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.HORIZONTAL);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        int iconSize = LauncherUi.dp(this, 34);
        ImageView icon = new ImageView(this);
        Bitmap bmp = LauncherUi.loadRoundedAsset(this, "icon.png", iconSize, LauncherUi.dp(this, 8));
        if (bmp != null) icon.setImageBitmap(bmp);
        brand.addView(icon, new LinearLayout.LayoutParams(iconSize, iconSize));
        brand.addView(LauncherUi.spacer(this, 10, 0));
        brand.addView(LauncherUi.label(this, "CB4 Hub", 16.5f, LauncherUi.TEXT_PRIMARY, true));
        rail.addView(brand);
        rail.addView(LauncherUi.spacer(this, 0, 18));

        String[] tabs = navLabels(ru);
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            boolean selected = activeTab == i;
            TextView item = LauncherUi.label(this, tabs[i], 14f,
                    selected ? 0xFFFFFFFF : LauncherUi.TEXT_SECONDARY, true);
            int ix = LauncherUi.dp(this, 14);
            int iy = LauncherUi.dp(this, 11);
            item.setPadding(ix, iy, ix, iy);
            item.setBackground(LauncherUi.box(
                    selected ? LauncherUi.ACCENT_PURPLE : 0x00000000,
                    selected ? LauncherUi.ACCENT_GOLD : 0x00000000,
                    selected ? LauncherUi.dp(this, 1) : 0,
                    LauncherUi.dp(this, 12)));
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectTab(index);
                }
            });
            rail.addView(item);
            rail.addView(LauncherUi.spacer(this, 0, 6));
        }

        View flex = new View(this);
        rail.addView(flex, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        String status = nativeReady ? "C Core: READY" : "UI PREVIEW";
        rail.addView(LauncherUi.pill(this, status,
                0xFF1A2836,
                nativeReady ? LauncherUi.ACCENT_GREEN : LauncherUi.ACCENT_GOLD,
                nativeReady ? LauncherUi.ACCENT_GREEN : LauncherUi.ACCENT_GOLD));
        return rail;
    }

    private View buildBottomNav() {
        boolean ru = config.isRussian();
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(LauncherUi.BG_NAV);
        int px = LauncherUi.dp(this, 8);
        int py = LauncherUi.dp(this, 8);
        nav.setPadding(px, py, px, py);

        String[] tabs = navLabels(ru);
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            boolean selected = activeTab == i;
            TextView item = LauncherUi.label(this, tabs[i], 12.5f,
                    selected ? 0xFFFFFFFF : LauncherUi.TEXT_SECONDARY, true);
            item.setGravity(Gravity.CENTER);
            int iy = LauncherUi.dp(this, 10);
            item.setPadding(LauncherUi.dp(this, 6), iy, LauncherUi.dp(this, 6), iy);
            item.setBackground(LauncherUi.box(
                    selected ? LauncherUi.ACCENT_PURPLE : 0x00000000,
                    selected ? LauncherUi.ACCENT_GOLD : 0x00000000,
                    selected ? LauncherUi.dp(this, 1) : 0,
                    LauncherUi.dp(this, 12)));
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectTab(index);
                }
            });
            nav.addView(item, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return nav;
    }

    private String[] navLabels(boolean ru) {
        return new String[] {
            LauncherLocale.navHub(ru),
            LauncherLocale.navNews(ru),
            LauncherLocale.navSettings(ru),
            LauncherLocale.navProfile(ru),
        };
    }

    private void selectTab(int index) {
        if (activeTab == index) return;
        activeTab = index;
        rebuildShell();
    }

    private void renderActivePage() {
        if (pageContainer == null) return;
        pageContainer.removeAllViews();
        boolean landscape = isLandscape();
        View content;
        if (activeTab == 1) {
            content = LauncherHubPages.buildNewsPage(this, config.isRussian());
        } else if (activeTab == 2) {
            content = LauncherSettingsPages.buildSettingsPage(this, config,
                    new LauncherSettingsPages.Callbacks() {
                        @Override
                        public void onConfigUpdated(boolean rebuildAll) {
                            if (rebuildAll) rebuildShell();
                        }
                    });
        } else if (activeTab == 3) {
            content = LauncherSettingsPages.buildProfilePage(this, config, landscape,
                    new LauncherSettingsPages.Callbacks() {
                        @Override
                        public void onConfigUpdated(boolean rebuildAll) {
                            rebuildShell();
                        }
                    });
        } else {
            content = LauncherHubPages.buildHubPage(this, config, nativeReady, landscape,
                    new LauncherHubPages.Actions() {
                        @Override
                        public void onPlayClicked() {
                            handleLaunchGame();
                        }
                        @Override
                        public void onChannelSelected(int channel) {
                            config.channel = channel;
                            config.save(LauncherActivity.this);
                            renderActivePage();
                        }
                    });
        }
        pageContainer.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void handleLaunchGame() {
        config.save(this);
        if (nativeReady) {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("cb4_channel", config.channel);
            startActivity(intent);
            return;
        }
        boolean ru = config.isRussian();
        String[] channels = {
            LauncherLocale.channelAlpha(ru),
            LauncherLocale.channelNightly(ru),
            LauncherLocale.channelOffline(ru),
        };
        String ch = channels[Math.max(0, Math.min(channels.length - 1, config.channel))];
        String langName = ru ? "\u0420\u0443\u0441\u0441\u043a\u0438\u0439" : "English";
        new AlertDialog.Builder(this)
                .setTitle(LauncherLocale.stubDialogTitle(ru))
                .setMessage(LauncherLocale.stubDialogBody(
                        ru, ch, LauncherConfig.primaryAbi(), langName, config.musicVol))
                .setPositiveButton(LauncherLocale.closeBtn(ru), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .show();
    }
}
