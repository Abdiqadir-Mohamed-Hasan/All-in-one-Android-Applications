package com.example.all_in_onecontroller.features.shared;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.provider.Settings;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.all_in_onecontroller.R;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;

/**
 * Shared UI/UX utilities for Learn Somalia & Somali Tour Guide:
 * - Edge-to-Edge system bar configuration (light & dark aware)
 * - Glide offline image caching (DiskCacheStrategy.ALL)
 * - Micro-interactions (bouncy scale + haptic feedback)
 * - Offline bookmark persistence
 */
public final class SomaliaUiUtils {

    private static final String PREF_BOOKMARKS = "dalxiis_bookmarks";

    private SomaliaUiUtils() {}

    public static void enableAdaptiveEdgeToEdge(ComponentActivity activity) {
        int nightModeFlags = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isNight = nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
        if (isNight) {
            EdgeToEdge.enable(
                    activity,
                    SystemBarStyle.dark(Color.TRANSPARENT),
                    SystemBarStyle.dark(Color.TRANSPARENT)
            );
        } else {
            EdgeToEdge.enable(
                    activity,
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            );
        }
    }

    public static void enableHeroEdgeToEdge(ComponentActivity activity) {
        int nightModeFlags = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isNight = nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
        EdgeToEdge.enable(
                activity,
                SystemBarStyle.dark(Color.TRANSPARENT),
                isNight ? SystemBarStyle.dark(Color.TRANSPARENT)
                        : SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        );
    }

    public static void loadImageOfflineCached(ImageView imageView, @DrawableRes int resId) {
        int targetRes = resId != 0 ? resId : R.drawable.liido_beach;
        Glide.with(imageView.getContext())
                .load(targetRes)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .centerCrop()
                .transition(DrawableTransitionOptions.withCrossFade(220))
                .placeholder(R.drawable.bg_region_hero_default)
                .error(R.drawable.liido_beach)
                .into(imageView);
    }

    /**
     * Loads a verified real photograph URL (e.g. Wikimedia Commons) with offline disk caching.
     * If url is null/empty or fails to load offline, cleanly reveals fallbackView instead of AI placeholders.
     */
    public static void loadRealPhotoOrFallback(ImageView imageView, @Nullable String url, @Nullable View fallbackView) {
        if (url == null || url.trim().isEmpty()) {
            imageView.setImageDrawable(null);
            imageView.setVisibility(View.GONE);
            if (fallbackView != null) fallbackView.setVisibility(View.VISIBLE);
            return;
        }

        imageView.setVisibility(View.VISIBLE);
        if (fallbackView != null) fallbackView.setVisibility(View.VISIBLE);

        GlideUrl glideUrl = new GlideUrl(url, new LazyHeaders.Builder()
                .addHeader("User-Agent", "BaroDalkagaAndroid/1.0 (https://github.com/barodalkaga; edu@barodalkaga.org)")
                .addHeader("Accept", "image/webp,image/jpeg,image/png,*/*")
                .build());

        Glide.with(imageView.getContext())
                .load(glideUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .override(800, 800)
                .centerCrop()
                .transition(DrawableTransitionOptions.withCrossFade(220))
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                Target<Drawable> target, boolean isFirstResource) {
                        imageView.setVisibility(View.GONE);
                        if (fallbackView != null) fallbackView.setVisibility(View.VISIBLE);
                        return true;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model,
                                                   Target<Drawable> target, DataSource dataSource,
                                                   boolean isFirstResource) {
                        imageView.setVisibility(View.VISIBLE);
                        if (fallbackView != null) fallbackView.setVisibility(View.GONE);
                        return false;
                    }
                })
                .into(imageView);
    }

    public static void performHapticClick(View view) {
        if (view != null) {
            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        }
    }

    public static boolean isReducedMotion(Context context) {
        if (context == null) return false;
        try {
            float scale = Settings.Global.getFloat(
                    context.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
            return scale == 0f;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Dynamically tints a CollapsingToolbarLayout navigation icon so the back arrow stays
     * high-contrast (white over expanded hero scrim, somalia_on_surface when collapsed in Light/Dark mode).
     */
    public static void bindCollapsingToolbarIconTint(AppBarLayout appBar, MaterialToolbar toolbar) {
        if (appBar == null || toolbar == null) return;
        final int expandedColor = Color.WHITE;
        final int collapsedColor = ContextCompat.getColor(toolbar.getContext(), R.color.somalia_on_surface);
        appBar.addOnOffsetChangedListener((bar, verticalOffset) -> {
            int range = bar.getTotalScrollRange();
            if (range == 0) return;
            boolean isCollapsed = Math.abs(verticalOffset) >= range * 0.78f;
            toolbar.setNavigationIconTint(isCollapsed ? collapsedColor : expandedColor);
        });
    }

    /**
     * Bouncy scale micro-interaction for bookmark/favorite and audio action buttons.
     * Honors system Remove Animations / Reduce Motion setting.
     */
    public static void animatePop(View view) {
        if (view == null) return;
        performHapticClick(view);
        if (isReducedMotion(view.getContext())) return;
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 1.24f, 0.94f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 1.24f, 0.94f, 1f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.setDuration(280);
        set.setInterpolator(new OvershootInterpolator(1.6f));
        set.start();
    }

    public static boolean isBookmarked(Context context, String key) {
        if (context == null || key == null) return false;
        SharedPreferences prefs = context.getSharedPreferences(PREF_BOOKMARKS, Context.MODE_PRIVATE);
        return prefs.getBoolean(key, false);
    }

    public static boolean toggleBookmark(Context context, String key) {
        if (context == null || key == null) return false;
        SharedPreferences prefs = context.getSharedPreferences(PREF_BOOKMARKS, Context.MODE_PRIVATE);
        boolean next = !prefs.getBoolean(key, false);
        prefs.edit().putBoolean(key, next).apply();
        return next;
    }
}
