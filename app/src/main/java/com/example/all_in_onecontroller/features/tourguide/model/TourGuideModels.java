package com.example.all_in_onecontroller.features.tourguide.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Clean Java data models for Somalia Travel Guide backed by local SQLite storage.
 */
public final class TourGuideModels {

    private TourGuideModels() {}

    public static class Destination implements Serializable {
        public final int id;
        public final String name;
        public final String category;
        public final String city;
        public final String region;
        public final String description;
        public final String historicalBackground;
        public final String culturalInfo;
        public final String bestTimeToVisit;
        public final String travelRecommendations;
        public final double latitude;
        public final double longitude;
        public final String coverImageUrl;
        public final List<String> galleryUrls;
        public final String imageAttribution;
        public final boolean isFeatured;
        public final boolean isPopular;
        public final boolean isRecent;

        public Destination(int id, String name, String category, String city, String region,
                           String description, String historicalBackground, String culturalInfo,
                           String bestTimeToVisit, String travelRecommendations,
                           double latitude, double longitude, String coverImageUrl,
                           String galleryPipeSeparated, String imageAttribution,
                           boolean isFeatured, boolean isPopular, boolean isRecent) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.city = city;
            this.region = region;
            this.description = description;
            this.historicalBackground = historicalBackground;
            this.culturalInfo = culturalInfo;
            this.bestTimeToVisit = bestTimeToVisit;
            this.travelRecommendations = travelRecommendations;
            this.latitude = latitude;
            this.longitude = longitude;
            this.coverImageUrl = coverImageUrl;
            this.imageAttribution = imageAttribution;
            this.isFeatured = isFeatured;
            this.isPopular = isPopular;
            this.isRecent = isRecent;

            this.galleryUrls = new ArrayList<>();
            if (coverImageUrl != null && !coverImageUrl.trim().isEmpty()) {
                this.galleryUrls.add(coverImageUrl.trim());
            }
            if (galleryPipeSeparated != null && !galleryPipeSeparated.trim().isEmpty()) {
                for (String u : Arrays.asList(galleryPipeSeparated.split("\\|"))) {
                    String trimmed = u.trim();
                    if (!trimmed.isEmpty() && !this.galleryUrls.contains(trimmed)) {
                        this.galleryUrls.add(trimmed);
                    }
                }
            }
        }

        public String getLocationLabel() {
            return city + ", " + region;
        }
    }

    public static class TravelTip implements Serializable {
        public final int id;
        public final String category;
        public final String title;
        public final String content;

        public TravelTip(int id, String category, String title, String content) {
            this.id = id;
            this.category = category;
            this.title = title;
            this.content = content;
        }
    }

    public static class CulturalTopic implements Serializable {
        public final int id;
        public final String title;
        public final String subtitle;
        public final String content;
        public final String imageUrl;
        public final String attribution;

        public CulturalTopic(int id, String title, String subtitle, String content,
                             String imageUrl, String attribution) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
            this.content = content;
            this.imageUrl = imageUrl;
            this.attribution = attribution;
        }
    }
}
