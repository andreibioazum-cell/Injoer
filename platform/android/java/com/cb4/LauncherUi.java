package com.cb4;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Programmatic theme, rounded asset decoder, and reusable UI widgets for the
 * Cubic Battle 4 Android launcher (no R.java or AndroidX required).
 */
final class LauncherUi {
    static final int BG_DEEP = 0xFF0E0D1B;
    static final int BG_TOP = 0xFF1A1533;
    static final int BG_NAV = 0xFF141326;
    static final int CARD_BG = 0xFF1D1C33;
    static final int CARD_ELEVATED = 0xFF252442;
    static final int CARD_STROKE = 0xFF3A3763;
    static final int ACCENT_PURPLE = 0xFF7B2CBF;
    static final int ACCENT_PURPLE_BRIGHT = 0xFF9D4EDD;
    static final int ACCENT_GOLD = 0xFFF7C948;
    static final int ACCENT_GREEN = 0xFF2EC4B6;
    static final int TEXT_PRIMARY = 0xFFF4F3FF;
    static final int TEXT_SECONDARY = 0xFFA5A2C8;
    static final int TEXT_MUTED = 0xFF6E6B94;

    private static final Map<String, Bitmap> BITMAP_CACHE = new HashMap<>();
    private static Typeface gameFont;

    private LauncherUi() { }

    static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    static Typeface font(Context context) {
        if (gameFont != null) return gameFont;
        try {
            gameFont = Typeface.createFromAsset(context.getAssets(), "fonts/ComicRelief-Regular.ttf");
        } catch (Throwable ignored) {
            gameFont = Typeface.DEFAULT_BOLD;
        }
        return gameFont;
    }

    static GradientDrawable box(int fillColor, int strokeColor, int strokePx, float radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fillColor);
        d.setCornerRadius(radiusPx);
        if (strokePx > 0) {
            d.setStroke(strokePx, strokeColor);
        }
        return d;
    }

    static GradientDrawable gradientBox(int startColor, int endColor, int strokeColor,
                                        int strokePx, float radiusPx) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[] { startColor, endColor });
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(radiusPx);
        if (strokePx > 0) {
            d.setStroke(strokePx, strokeColor);
        }
        return d;
    }

    static RippleDrawable buttonBackground(int startColor, int endColor, int strokeColor,
                                           int strokePx, float radiusPx) {
        GradientDrawable content = gradientBox(startColor, endColor, strokeColor, strokePx, radiusPx);
        GradientDrawable mask = box(0xFFFFFFFF, 0, 0, radiusPx);
        return new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), content, mask);
    }

    static Bitmap loadRoundedAsset(Context context, String assetName, int targetPx, float radiusPx) {
        String key = assetName + "@" + targetPx + ":" + (int) radiusPx;
        Bitmap cached = BITMAP_CACHE.get(key);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }
        try (InputStream in = context.getAssets().open(assetName)) {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(in, null, bounds);
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= targetPx
                    && bounds.outHeight / (sample * 2) >= targetPx) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            try (InputStream in2 = context.getAssets().open(assetName)) {
                Bitmap raw = BitmapFactory.decodeStream(in2, null, opts);
                if (raw == null) return null;
                Bitmap scaled = Bitmap.createScaledBitmap(raw, targetPx, targetPx, true);
                if (scaled != raw) raw.recycle();
                Bitmap rounded = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(rounded);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setShader(new BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(new RectF(0, 0, targetPx, targetPx), radiusPx, radiusPx, paint);
                scaled.recycle();
                BITMAP_CACHE.put(key, rounded);
                return rounded;
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    static TextView label(Context context, String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(font(context), Typeface.BOLD);
        }
        return tv;
    }

    static LinearLayout card(Context context, int padDp) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(context, padDp);
        box.setPadding(pad, pad, pad, pad);
        box.setBackground(box(CARD_BG, CARD_STROKE, dp(context, 1), dp(context, 18)));
        return box;
    }

    static TextView pill(Context context, String text, int bgColor, int strokeColor, int textColor) {
        TextView tv = label(context, text, 11.5f, textColor, true);
        int px = dp(context, 10);
        int py = dp(context, 4);
        tv.setPadding(px, py, px, py);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(box(bgColor, strokeColor, dp(context, 1), dp(context, 999)));
        return tv;
    }

    static View spacer(Context context, int widthDp, int heightDp) {
        View v = new View(context);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                widthDp > 0 ? dp(context, widthDp) : 0,
                heightDp > 0 ? dp(context, heightDp) : 0));
        return v;
    }
}
