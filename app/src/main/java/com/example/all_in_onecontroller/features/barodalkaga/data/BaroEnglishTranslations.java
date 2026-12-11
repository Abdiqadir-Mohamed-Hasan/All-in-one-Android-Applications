package com.example.all_in_onecontroller.features.barodalkaga.data;

import android.content.Context;

import androidx.annotation.Nullable;

import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.StorySection;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads structured offline English translations for Baro Dalkaga history stages,
 * national heroes, presidents, and culture categories from assets/somalia_history_en.json.
 */
public final class BaroEnglishTranslations {

    public static class EnglishArticle {
        public final String badge;
        public final String title;
        public final String summary;
        public final List<String> highlights;
        public final List<StorySection> sections;

        public EnglishArticle(String badge, String title, String summary,
                              List<String> highlights, List<StorySection> sections) {
            this.badge = badge;
            this.title = title;
            this.summary = summary;
            this.highlights = highlights;
            this.sections = sections;
        }
    }

    private static JSONObject cachedRoot;

    private BaroEnglishTranslations() {}

    @Nullable
    private static synchronized JSONObject getRoot(Context context) {
        if (cachedRoot != null) return cachedRoot;
        try (InputStream is = context.getApplicationContext().getAssets().open("somalia_history_en.json");
             BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            cachedRoot = new JSONObject(sb.toString());
        } catch (Exception ignored) {
            cachedRoot = null;
        }
        return cachedRoot;
    }

    @Nullable
    public static EnglishArticle getArticle(Context context, String groupKey, int number) {
        JSONObject root = getRoot(context);
        if (root == null) return null;
        JSONObject group = root.optJSONObject(groupKey);
        if (group == null) return null;
        JSONObject item = group.optJSONObject(String.valueOf(number));
        if (item == null) return null;

        List<String> highlights = new ArrayList<>();
        JSONArray hArr = item.optJSONArray("highlights");
        if (hArr != null) {
            for (int i = 0; i < hArr.length(); i++) {
                String s = hArr.optString(i);
                if (!s.isEmpty()) highlights.add(s);
            }
        }

        List<StorySection> sections = new ArrayList<>();
        JSONArray sArr = item.optJSONArray("sections");
        if (sArr != null) {
            for (int i = 0; i < sArr.length(); i++) {
                JSONObject so = sArr.optJSONObject(i);
                if (so != null) {
                    sections.add(new StorySection(so.optString("heading"), so.optString("body")));
                }
            }
        }

        return new EnglishArticle(
                item.optString("badge"),
                item.optString("title"),
                item.optString("summary"),
                highlights,
                sections
        );
    }
}
