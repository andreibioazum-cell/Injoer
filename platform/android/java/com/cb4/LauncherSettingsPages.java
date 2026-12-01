package com.cb4;

import android.content.Context;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Builds the Game Launch Settings page and the Player Profile page.
 */
final class LauncherSettingsPages {
    interface Callbacks {
        void onConfigUpdated(boolean rebuildAll);
    }

    private LauncherSettingsPages() { }

    static View buildSettingsPage(final Context ctx, final LauncherConfig cfg,
                                  final Callbacks callbacks) {
        final boolean ru = cfg.isRussian();
        ScrollView scroll = new ScrollView(ctx);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = LauncherUi.dp(ctx, 18);
        root.setPadding(p, p, p, LauncherUi.dp(ctx, 28));
        scroll.addView(root);

        root.addView(LauncherUi.label(ctx,
                LauncherLocale.settingsHeader(ru), 21f, LauncherUi.TEXT_PRIMARY, true));
        root.addView(LauncherUi.spacer(ctx, 0, 4));
        root.addView(LauncherUi.label(ctx,
                LauncherLocale.settingsHint(ru), 13f, LauncherUi.TEXT_SECONDARY, false));
        root.addView(LauncherUi.spacer(ctx, 0, 14));

        LinearLayout langCard = LauncherUi.card(ctx, 16);
        langCard.addView(LauncherUi.label(ctx,
                LauncherLocale.optLang(ru), 14.5f, LauncherUi.TEXT_PRIMARY, true));
        langCard.addView(LauncherUi.spacer(ctx, 0, 10));
        LinearLayout langRow = new LinearLayout(ctx);
        langRow.setOrientation(LinearLayout.HORIZONTAL);
        langRow.addView(langBtn(ctx, "English", cfg.language == 0, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (cfg.language != 0) {
                    cfg.language = 0;
                    cfg.save(ctx);
                    callbacks.onConfigUpdated(true);
                }
            }
        }), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        langRow.addView(LauncherUi.spacer(ctx, 10, 0));
        langRow.addView(langBtn(ctx, "\u0420\u0443\u0441\u0441\u043a\u0438\u0439", cfg.language == 1, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (cfg.language != 1) {
                    cfg.language = 1;
                    cfg.save(ctx);
                    callbacks.onConfigUpdated(true);
                }
            }
        }), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        langCard.addView(langRow);
        root.addView(langCard);
        root.addView(LauncherUi.spacer(ctx, 0, 12));

        LinearLayout volCard = LauncherUi.card(ctx, 16);
        final TextView volLabel = LauncherUi.label(ctx,
                LauncherLocale.optMusic(ru, cfg.musicVol), 14.5f, LauncherUi.TEXT_PRIMARY, true);
        volCard.addView(volLabel);
        volCard.addView(LauncherUi.spacer(ctx, 0, 8));
        SeekBar seek = new SeekBar(ctx);
        seek.setMax(100);
        seek.setProgress(cfg.musicVol);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                cfg.musicVol = progress;
                volLabel.setText(LauncherLocale.optMusic(ru, progress));
            }
            @Override
            public void onStartTrackingTouch(SeekBar bar) { }
            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                cfg.save(ctx);
                callbacks.onConfigUpdated(false);
            }
        });
        volCard.addView(seek);
        root.addView(volCard);
        root.addView(LauncherUi.spacer(ctx, 0, 12));

        LinearLayout toggles = LauncherUi.card(ctx, 16);
        toggles.addView(toggleRow(ctx, LauncherLocale.optHitboxes(ru), cfg.hitboxes,
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton b, boolean checked) {
                        cfg.hitboxes = checked;
                        cfg.save(ctx);
                        callbacks.onConfigUpdated(false);
                    }
                }));
        toggles.addView(LauncherUi.spacer(ctx, 0, 12));
        toggles.addView(toggleRow(ctx, LauncherLocale.optWinter(ru), cfg.winter,
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton b, boolean checked) {
                        cfg.winter = checked;
                        cfg.save(ctx);
                        callbacks.onConfigUpdated(false);
                    }
                }));
        toggles.addView(LauncherUi.spacer(ctx, 0, 12));
        toggles.addView(toggleRow(ctx, LauncherLocale.optFps(ru), cfg.showFps,
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton b, boolean checked) {
                        cfg.showFps = checked;
                        cfg.save(ctx);
                        callbacks.onConfigUpdated(false);
                    }
                }));
        toggles.addView(LauncherUi.spacer(ctx, 0, 12));
        toggles.addView(toggleRow(ctx, LauncherLocale.optNotif(ru), cfg.backgroundCalls,
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton b, boolean checked) {
                        cfg.backgroundCalls = checked;
                        cfg.save(ctx);
                        callbacks.onConfigUpdated(false);
                    }
                }));
        root.addView(toggles);
        return scroll;
    }

    private static View langBtn(Context ctx, String text, boolean active, View.OnClickListener listener) {
        TextView tv = LauncherUi.label(ctx, text, 14f, active ? 0xFFFFFFFF : LauncherUi.TEXT_SECONDARY, true);
        tv.setGravity(Gravity.CENTER);
        int py = LauncherUi.dp(ctx, 11);
        tv.setPadding(py, py, py, py);
        tv.setBackground(LauncherUi.box(
                active ? LauncherUi.ACCENT_PURPLE : LauncherUi.CARD_ELEVATED,
                active ? LauncherUi.ACCENT_GOLD : LauncherUi.CARD_STROKE,
                LauncherUi.dp(ctx, 1.5f), LauncherUi.dp(ctx, 12)));
        tv.setOnClickListener(listener);
        return tv;
    }

    private static View toggleRow(Context ctx, String label, boolean checked,
                                  CompoundButton.OnCheckedChangeListener listener) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView tv = LauncherUi.label(ctx, label, 14f, LauncherUi.TEXT_PRIMARY, false);
        row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(ctx);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener(listener);
        row.addView(sw);
        return row;
    }

    static View buildProfilePage(final Context ctx, final LauncherConfig cfg,
                                 final boolean landscape, final Callbacks callbacks) {
        final boolean ru = cfg.isRussian();
        ScrollView scroll = new ScrollView(ctx);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = LauncherUi.dp(ctx, 18);
        root.setPadding(p, p, p, LauncherUi.dp(ctx, 28));
        scroll.addView(root);

        root.addView(LauncherUi.label(ctx,
                LauncherLocale.profileHeader(ru), 21f, LauncherUi.TEXT_PRIMARY, true));
        root.addView(LauncherUi.spacer(ctx, 0, 14));

        LinearLayout nickCard = LauncherUi.card(ctx, 16);
        nickCard.addView(LauncherUi.label(ctx,
                LauncherLocale.nickLabel(ru), 14.5f, LauncherUi.TEXT_PRIMARY, true));
        nickCard.addView(LauncherUi.spacer(ctx, 0, 8));

        final EditText input = new EditText(ctx);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(16) });
        input.setText(cfg.savedNick);
        input.setHint(LauncherLocale.nickHint(ru));
        input.setTextColor(LauncherUi.TEXT_PRIMARY);
        input.setHintTextColor(LauncherUi.TEXT_MUTED);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        int pad = LauncherUi.dp(ctx, 12);
        input.setPadding(pad, pad, pad, pad);
        input.setBackground(LauncherUi.box(LauncherUi.BG_DEEP, LauncherUi.CARD_STROKE,
                LauncherUi.dp(ctx, 1), LauncherUi.dp(ctx, 12)));
        nickCard.addView(input);
        nickCard.addView(LauncherUi.spacer(ctx, 0, 12));

        TextView saveBtn = LauncherUi.label(ctx, LauncherLocale.saveNickBtn(ru), 14.5f, 0xFFFFFFFF, true);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setPadding(pad, pad, pad, pad);
        saveBtn.setBackground(LauncherUi.buttonBackground(
                LauncherUi.ACCENT_PURPLE_BRIGHT, LauncherUi.ACCENT_PURPLE,
                LauncherUi.CARD_STROKE, LauncherUi.dp(ctx, 1), LauncherUi.dp(ctx, 12)));
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfg.savedNick = input.getText().toString().trim();
                cfg.save(ctx);
                Toast.makeText(ctx, LauncherLocale.nickSavedToast(ru), Toast.LENGTH_SHORT).show();
                callbacks.onConfigUpdated(false);
            }
        });
        nickCard.addView(saveBtn);
        root.addView(nickCard);
        root.addView(LauncherUi.spacer(ctx, 0, 14));

        LinearLayout statsGrid = new LinearLayout(ctx);
        statsGrid.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        LinearLayout row1 = new LinearLayout(ctx);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.addView(statBox(ctx, LauncherLocale.cupsTitle(ru), String.valueOf(cfg.cups), LauncherUi.ACCENT_GOLD),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row1.addView(LauncherUi.spacer(ctx, 10, 0));
        row1.addView(statBox(ctx, LauncherLocale.candiesTitle(ru), String.valueOf(cfg.candies), 0xFFFF6B9D),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout row2 = new LinearLayout(ctx);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.addView(statBox(ctx, LauncherLocale.selectedClassTitle(ru), cfg.selectedClassName(), 0xFFE0AAFF),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row2.addView(LauncherUi.spacer(ctx, 10, 0));
        row2.addView(statBox(ctx, LauncherLocale.unlockedTitle(ru), cfg.unlockedCount + " / 5", LauncherUi.ACCENT_GREEN),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (landscape) {
            statsGrid.addView(row1, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            statsGrid.addView(LauncherUi.spacer(ctx, 10, 0));
            statsGrid.addView(row2, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        } else {
            statsGrid.addView(row1);
            statsGrid.addView(LauncherUi.spacer(ctx, 0, 10));
            statsGrid.addView(row2);
        }
        root.addView(statsGrid);
        return scroll;
    }

    private static View statBox(Context ctx, String title, String value, int valueColor) {
        LinearLayout box = LauncherUi.card(ctx, 14);
        box.addView(LauncherUi.label(ctx, title, 12f, LauncherUi.TEXT_SECONDARY, false));
        box.addView(LauncherUi.spacer(ctx, 0, 4));
        box.addView(LauncherUi.label(ctx, value, 19f, valueColor, true));
        return box;
    }
}
