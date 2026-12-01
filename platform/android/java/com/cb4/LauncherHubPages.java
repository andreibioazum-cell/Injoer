package com.cb4;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Builds the main Cubic Battle 4 game hub page and the Updates/News page.
 */
final class LauncherHubPages {
    interface Actions {
        void onPlayClicked();
        void onChannelSelected(int channel);
    }

    private LauncherHubPages() { }

    static View buildHubPage(final Context ctx, final LauncherConfig cfg,
                             final boolean nativeReady, final boolean landscape,
                             final Actions actions) {
        final boolean ru = cfg.isRussian();
        ScrollView scroll = new ScrollView(ctx);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = LauncherUi.dp(ctx, 18);
        root.setPadding(p, p, p, LauncherUi.dp(ctx, 28));
        scroll.addView(root);

        root.addView(buildHeroCard(ctx, cfg, nativeReady, landscape, actions));
        root.addView(LauncherUi.spacer(ctx, 0, 14));
        root.addView(buildStatusRow(ctx, cfg, nativeReady, landscape));
        root.addView(LauncherUi.spacer(ctx, 0, 18));

        TextView rosterHdr = LauncherUi.label(ctx,
                LauncherLocale.rosterTitle(ru), 17f, LauncherUi.TEXT_PRIMARY, true);
        root.addView(rosterHdr);
        root.addView(LauncherUi.spacer(ctx, 0, 10));
        root.addView(buildFightersStrip(ctx, ru));
        return scroll;
    }

    private static View buildHeroCard(final Context ctx, final LauncherConfig cfg,
                                      final boolean nativeReady, boolean landscape,
                                      final Actions actions) {
        final boolean ru = cfg.isRussian();
        LinearLayout hero = new LinearLayout(ctx);
        hero.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        int pad = LauncherUi.dp(ctx, 20);
        hero.setPadding(pad, pad, pad, pad);
        hero.setBackground(LauncherUi.gradientBox(
                0xFF281749, 0xFF17162E, 0xFF5D3A9B, LauncherUi.dp(ctx, 1.5f), LauncherUi.dp(ctx, 22)));

        int iconPx = LauncherUi.dp(ctx, landscape ? 116 : 92);
        ImageView cover = new ImageView(ctx);
        Bitmap bmp = LauncherUi.loadRoundedAsset(ctx, "icon.png", iconPx, LauncherUi.dp(ctx, 22));
        if (bmp != null) {
            cover.setImageBitmap(bmp);
        }
        LinearLayout.LayoutParams coverLp = new LinearLayout.LayoutParams(iconPx, iconPx);
        if (landscape) {
            coverLp.rightMargin = LauncherUi.dp(ctx, 20);
        } else {
            coverLp.bottomMargin = LauncherUi.dp(ctx, 14);
        }
        hero.addView(cover, coverLp);

        LinearLayout info = new LinearLayout(ctx);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                landscape ? 0 : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                landscape ? 1f : 0f);
        hero.addView(info, infoLp);

        LinearLayout badges = new LinearLayout(ctx);
        badges.setOrientation(LinearLayout.HORIZONTAL);
        badges.setGravity(Gravity.CENTER_VERTICAL);
        badges.addView(LauncherUi.pill(ctx, LauncherLocale.launcherBadge(ru),
                0xFF341E61, 0xFF6B3FA0, 0xFFE0AAFF));
        badges.addView(LauncherUi.spacer(ctx, 8, 0));
        badges.addView(LauncherUi.pill(ctx, "C99 + VULKAN",
                0xFF16323B, 0xFF2EC4B6, LauncherUi.ACCENT_GREEN));
        info.addView(badges);

        info.addView(LauncherUi.spacer(ctx, 0, 8));
        info.addView(LauncherUi.label(ctx, "Cubic Battle 4", 26f, LauncherUi.TEXT_PRIMARY, true));
        info.addView(LauncherUi.spacer(ctx, 0, 4));
        info.addView(LauncherUi.label(ctx,
                LauncherLocale.heroSubtitle(ru), 13.5f, LauncherUi.TEXT_SECONDARY, false));
        info.addView(LauncherUi.spacer(ctx, 0, 14));
        info.addView(buildChannelRow(ctx, cfg, actions));
        info.addView(LauncherUi.spacer(ctx, 0, 16));

        TextView playBtn = LauncherUi.label(ctx,
                LauncherLocale.playBtn(ru, nativeReady), 16.5f, 0xFFFFFFFF, true);
        playBtn.setGravity(Gravity.CENTER);
        int btnPy = LauncherUi.dp(ctx, 14);
        playBtn.setPadding(LauncherUi.dp(ctx, 28), btnPy, LauncherUi.dp(ctx, 28), btnPy);
        playBtn.setBackground(LauncherUi.buttonBackground(
                LauncherUi.ACCENT_PURPLE_BRIGHT, 0xFF5A189A,
                LauncherUi.ACCENT_GOLD, LauncherUi.dp(ctx, 1.5f), LauncherUi.dp(ctx, 16)));
        playBtn.setClickable(true);
        playBtn.setFocusable(true);
        playBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actions.onPlayClicked();
            }
        });
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(
                landscape ? ViewGroup.LayoutParams.WRAP_CONTENT : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        info.addView(playBtn, playLp);
        return hero;
    }

    private static View buildChannelRow(final Context ctx, final LauncherConfig cfg,
                                        final Actions actions) {
        final boolean ru = cfg.isRussian();
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(LauncherUi.label(ctx,
                LauncherLocale.channelLabel(ru), 12f, LauncherUi.TEXT_MUTED, true));
        wrap.addView(LauncherUi.spacer(ctx, 0, 6));

        HorizontalScrollView hs = new HorizontalScrollView(ctx);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        String[] labels = {
            LauncherLocale.channelAlpha(ru),
            LauncherLocale.channelNightly(ru),
            LauncherLocale.channelOffline(ru),
        };
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            boolean active = cfg.channel == i;
            TextView chip = LauncherUi.pill(ctx, labels[i],
                    active ? LauncherUi.ACCENT_PURPLE : LauncherUi.CARD_ELEVATED,
                    active ? LauncherUi.ACCENT_GOLD : LauncherUi.CARD_STROKE,
                    active ? 0xFFFFFFFF : LauncherUi.TEXT_SECONDARY);
            int px = LauncherUi.dp(ctx, 13);
            int py = LauncherUi.dp(ctx, 7);
            chip.setPadding(px, py, px, py);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    actions.onChannelSelected(index);
                }
            });
            row.addView(chip);
            if (i + 1 < labels.length) {
                row.addView(LauncherUi.spacer(ctx, 8, 0));
            }
        }
        hs.addView(row);
        wrap.addView(hs);
        return wrap;
    }

    private static View buildStatusRow(Context ctx, LauncherConfig cfg,
                                       boolean nativeReady, boolean landscape) {
        boolean ru = cfg.isRussian();
        String abi = LauncherConfig.primaryAbi();
        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);

        LinearLayout coreCard = LauncherUi.card(ctx, 15);
        coreCard.addView(LauncherUi.label(ctx,
                LauncherLocale.engineStatusTitle(ru), 13.5f, LauncherUi.TEXT_PRIMARY, true));
        coreCard.addView(LauncherUi.spacer(ctx, 0, 6));
        coreCard.addView(LauncherUi.label(ctx,
                nativeReady
                        ? LauncherLocale.engineStatusReady(ru, abi)
                        : LauncherLocale.engineStatusStub(ru, abi),
                12.5f,
                nativeReady ? LauncherUi.ACCENT_GREEN : LauncherUi.ACCENT_GOLD,
                false));

        LinearLayout summaryCard = LauncherUi.card(ctx, 15);
        summaryCard.addView(LauncherUi.label(ctx,
                LauncherLocale.quickStatsTitle(ru), 13.5f, LauncherUi.TEXT_PRIMARY, true));
        summaryCard.addView(LauncherUi.spacer(ctx, 0, 6));
        summaryCard.addView(LauncherUi.label(ctx,
                LauncherLocale.statLauncher(ru) + "  \u2022  " + LauncherLocale.statEngine(ru),
                12.5f, LauncherUi.TEXT_SECONDARY, false));

        if (landscape) {
            container.addView(coreCard, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            container.addView(LauncherUi.spacer(ctx, 12, 0));
            container.addView(summaryCard, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        } else {
            container.addView(coreCard);
            container.addView(LauncherUi.spacer(ctx, 0, 10));
            container.addView(summaryCard);
        }
        return container;
    }

    private static View buildFightersStrip(Context ctx, boolean ru) {
        HorizontalScrollView hs = new HorizontalScrollView(ctx);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);

        String[][] fighters = {
            { "ordinary_card.png", ru ? "\u041e\u0431\u044b\u0447\u043d\u044b\u0439" : "Ordinary", "I was the first", "\u2605\u2605" },
            { "azum_card.png", ru ? "\u0410\u0437\u0443\u043c" : "Azum", "Lived once, buried twice...", "\u2605\u2605\u2605\u2605" },
            { "santa_card.png", ru ? "\u0414\u0435\u0434 \u041c\u043e\u0440\u043e\u0437" : "Santa", "It's 12:00 AM!", "\u2605\u2605\u2605" },
            { "ebuc_card.png", "ebuC", "Tr4pp3d", "\u2605\u2605\u2605\u2605" },
            { "astra_card.png", ru ? "\u0410\u0441\u0442\u0440\u0430" : "Astra", "I love you, Azum...", "\u2605\u2605\u2605\u2605\u2605" },
        };

        int cardW = LauncherUi.dp(ctx, 146);
        int artPx = LauncherUi.dp(ctx, 118);
        for (int i = 0; i < fighters.length; i++) {
            LinearLayout card = LauncherUi.card(ctx, 12);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            ImageView img = new ImageView(ctx);
            Bitmap art = LauncherUi.loadRoundedAsset(ctx, fighters[i][0], artPx, LauncherUi.dp(ctx, 14));
            if (art != null) {
                img.setImageBitmap(art);
            }
            card.addView(img, new LinearLayout.LayoutParams(artPx, artPx));
            card.addView(LauncherUi.spacer(ctx, 0, 8));
            card.addView(LauncherUi.label(ctx, fighters[i][1], 14f, LauncherUi.TEXT_PRIMARY, true));
            card.addView(LauncherUi.label(ctx, fighters[i][3], 12f, LauncherUi.ACCENT_GOLD, true));
            TextView quote = LauncherUi.label(ctx, fighters[i][2], 11f, LauncherUi.TEXT_SECONDARY, false);
            quote.setGravity(Gravity.CENTER);
            card.addView(quote);

            row.addView(card, new LinearLayout.LayoutParams(cardW, ViewGroup.LayoutParams.WRAP_CONTENT));
            if (i + 1 < fighters.length) {
                row.addView(LauncherUi.spacer(ctx, 12, 0));
            }
        }
        hs.addView(row);
        return hs;
    }

    static View buildNewsPage(Context ctx, boolean ru) {
        ScrollView scroll = new ScrollView(ctx);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = LauncherUi.dp(ctx, 18);
        root.setPadding(p, p, p, LauncherUi.dp(ctx, 28));
        scroll.addView(root);

        root.addView(LauncherUi.label(ctx,
                LauncherLocale.newsHeader(ru), 21f, LauncherUi.TEXT_PRIMARY, true));
        root.addView(LauncherUi.spacer(ctx, 0, 14));

        String[][] posts = {
            {
                "LAUNCHER 1.0",
                ru ? "\u041d\u043e\u0432\u044b\u0439 Android-\u043b\u0430\u0443\u043d\u0447\u0435\u0440 \u043d\u0430 Java + \u044f\u0434\u0440\u043e \u043d\u0430 \u0421\u0438"
                   : "New Android Java Launcher + Pure C Core",
                ru ? "\u041e\u0431\u043e\u043b\u043e\u0447\u043a\u0430 Cubic Battle 4 \u0432\u044b\u043d\u0435\u0441\u0435\u043d\u0430 \u0432 \u043e\u0442\u0434\u0435\u043b\u044c\u043d\u044b\u0439 Java-\u043b\u0430\u0443\u043d\u0447\u0435\u0440. \u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438, \u043a\u0430\u043d\u0430\u043b \u0441\u0431\u043e\u0440\u043a\u0438 \u0438 \u043f\u0440\u043e\u0444\u0438\u043b\u044c \u0433\u043e\u0442\u043e\u0432\u044f\u0442\u0441\u044f \u0434\u043e \u0441\u0442\u0430\u0440\u0442\u0430 Vulkan-\u0434\u0432\u0438\u0436\u043a\u0430."
                   : "Cubic Battle 4 now boots into a dedicated Android Java launcher that configures settings.dat before handing off to the C99/Vulkan NativeActivity."
            },
            {
                "ASTRA UPDATE",
                ru ? "\u041a\u043b\u0430\u0441\u0441 \u00ab\u0410\u0441\u0442\u0440\u0430\u00bb \u0438 \u0437\u0430\u0445\u0432\u0430\u0442 \u0432 \u043e\u043d\u043b\u0430\u0439\u043d\u0435"
                   : "Fighter Class 'Astra' & Online Grab Sync",
                ru ? "\u0414\u043e\u0431\u0430\u0432\u043b\u0435\u043d\u0430 \u0441\u0438\u043d\u0445\u0440\u043e\u043d\u0438\u0437\u0430\u0446\u0438\u044f \u0437\u0430\u0445\u0432\u0430\u0442\u0430 \u0438 \u0441\u0443\u043f\u0435\u0440-\u0432\u0441\u0435\u043b\u0435\u043d\u043d\u043e\u0439 \u0410\u0441\u0442\u0440\u044b, \u0430 \u0442\u0430\u043a\u0436\u0435 \u043c\u0443\u0437\u044b\u043a\u0430\u043b\u044c\u043d\u0430\u044f \u0442\u0435\u043c\u0430 Astra vs Azum Showdown."
                   : "Added full room-slot sync for Astra's grab and universe ultimate, plus the custom Astra vs Azum Showdown soundtrack."
            },
            {
                "VULKAN ENGINE",
                ru ? "\u0427\u0438\u0441\u0442\u044b\u0439 C99-\u0440\u0435\u043d\u0434\u0435\u0440 \u0431\u0435\u0437 \u0441\u043a\u0440\u0438\u043f\u0442\u043e\u0432\u043e\u0439 VM"
                   : "Pure C99 Vulkan Renderer",
                ru ? "\u0412\u0441\u044f \u0431\u043e\u0435\u0432\u0430\u044f \u043b\u043e\u0433\u0438\u043a\u0430, UI-\u0430\u0442\u043b\u0430\u0441\u044b \u0448\u0440\u0438\u0444\u0442\u043e\u0432 \u0438 \u0441\u0435\u0442\u0435\u0432\u043e\u0439 \u043a\u043b\u0438\u0435\u043d\u0442 \u0440\u0430\u0431\u043e\u0442\u0430\u044e\u0442 \u043d\u0430\u0442\u0438\u0432\u043d\u043e \u043d\u0430 Android 8\u201315."
                   : "All combat physics, font atlases, audio mixing, and Firebase realtime sync run natively in C99 on Android 8\u201315."
            },
        };

        for (int i = 0; i < posts.length; i++) {
            LinearLayout card = LauncherUi.card(ctx, 16);
            LinearLayout top = new LinearLayout(ctx);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.addView(LauncherUi.pill(ctx, posts[i][0],
                    0xFF2E1C52, 0xFF7B2CBF, 0xFFE0AAFF));
            card.addView(top);
            card.addView(LauncherUi.spacer(ctx, 0, 8));
            card.addView(LauncherUi.label(ctx, posts[i][1], 16f, LauncherUi.TEXT_PRIMARY, true));
            card.addView(LauncherUi.spacer(ctx, 0, 6));
            card.addView(LauncherUi.label(ctx, posts[i][2], 13.5f, LauncherUi.TEXT_SECONDARY, false));
            root.addView(card);
            if (i + 1 < posts.length) {
                root.addView(LauncherUi.spacer(ctx, 0, 12));
            }
        }
        return scroll;
    }
}
