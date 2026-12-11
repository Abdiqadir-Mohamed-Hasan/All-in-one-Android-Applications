package com.example.all_in_onecontroller.features.barodalkaga.model;

import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Typed Java models parsed from assets/somalia_data.json with verified Wikimedia Commons photo URLs.
 */
public final class SomaliaContentModels {

    private SomaliaContentModels() {}

    public static class StorySection implements Serializable {
        public final String heading;
        public final String body;

        public StorySection(String heading, String body) {
            this.heading = heading;
            this.body = body;
        }
    }

    public static class HistoryStage implements Serializable {
        public final int stageNumber;
        public final String period;
        public final String title;
        public final String content;
        @Nullable public final String imageUrl;
        public final List<String> highlights;
        public final List<StorySection> sections;

        public HistoryStage(int stageNumber, String period, String title, String content,
                            @Nullable String imageUrl, List<String> highlights, List<StorySection> sections) {
            this.stageNumber = stageNumber;
            this.period = period;
            this.title = title;
            this.content = content;
            this.imageUrl = imageUrl;
            this.highlights = highlights != null ? highlights : new ArrayList<>();
            this.sections = sections != null ? sections : new ArrayList<>();
        }
    }

    public static class SomaliHero implements Serializable {
        public final int order;
        public final String name;
        public final String era;
        public final String biography;
        @Nullable public final String imageUrl;
        public final List<String> highlights;
        public final List<StorySection> sections;

        public SomaliHero(int order, String name, String era, String biography, @Nullable String imageUrl,
                          List<String> highlights, List<StorySection> sections) {
            this.order = order;
            this.name = name;
            this.era = era;
            this.biography = biography;
            this.imageUrl = imageUrl;
            this.highlights = highlights != null ? highlights : new ArrayList<>();
            this.sections = sections != null ? sections : new ArrayList<>();
        }
    }

    public static class SomaliPresident implements Serializable {
        public final int order;
        public final String name;
        public final String term;
        public final String biography;
        @Nullable public final String imageUrl;
        public final List<String> highlights;
        public final List<StorySection> sections;

        public SomaliPresident(int order, String name, String term, String biography, @Nullable String imageUrl,
                               List<String> highlights, List<StorySection> sections) {
            this.order = order;
            this.name = name;
            this.term = term;
            this.biography = biography;
            this.imageUrl = imageUrl;
            this.highlights = highlights != null ? highlights : new ArrayList<>();
            this.sections = sections != null ? sections : new ArrayList<>();
        }
    }

    public static class CultureCategory implements Serializable {
        public final int categoryNumber;
        public final String category;
        public final String content;
        @Nullable public final String imageUrl;
        public final List<String> highlights;
        public final List<StorySection> sections;

        public CultureCategory(int categoryNumber, String category, String content, @Nullable String imageUrl,
                               List<String> highlights, List<StorySection> sections) {
            this.categoryNumber = categoryNumber;
            this.category = category;
            this.content = content;
            this.imageUrl = imageUrl;
            this.highlights = highlights != null ? highlights : new ArrayList<>();
            this.sections = sections != null ? sections : new ArrayList<>();
        }
    }

    public static class JsonRegion implements Serializable {
        public final String region;
        public final String capital;
        public final String description;
        public final String location;
        public final int districtCount;
        public final List<String> districts;
        public final String strengths;
        public final String zone;
        @Nullable public final String imageUrl;
        public final int flagResId;

        public JsonRegion(String region, String capital, String description, String location,
                          int districtCount, List<String> districts, String strengths,
                          String zone, @Nullable String imageUrl, int flagResId) {
            this.region = region;
            this.capital = capital;
            this.description = description;
            this.location = location;
            this.districtCount = districtCount;
            this.districts = districts != null ? districts : new ArrayList<>();
            this.strengths = strengths;
            this.zone = zone;
            this.imageUrl = imageUrl;
            this.flagResId = flagResId;
        }
    }

    public static class SomaliPhrase implements Serializable {
        public final String category;
        public final String english;
        public final String somali;
        public final String phonetic;
        public final String usageNote;

        public SomaliPhrase(String category, String english, String somali, String phonetic, String usageNote) {
            this.category = category;
            this.english = english;
            this.somali = somali;
            this.phonetic = phonetic;
            this.usageNote = usageNote;
        }
    }
}
