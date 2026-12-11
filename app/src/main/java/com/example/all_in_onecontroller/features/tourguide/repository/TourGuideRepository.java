package com.example.all_in_onecontroller.features.tourguide.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.all_in_onecontroller.features.tourguide.database.TourGuideDbHelper;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.CulturalTopic;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.Destination;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.TravelTip;

import java.util.ArrayList;
import java.util.List;

/**
 * Clean Repository layer encapsulating all SQLite queries for Somalia Travel Guide.
 */
public class TourGuideRepository {

    private static TourGuideRepository instance;
    private final TourGuideDbHelper dbHelper;

    private TourGuideRepository(Context context) {
        this.dbHelper = new TourGuideDbHelper(context.getApplicationContext());
    }

    public static synchronized TourGuideRepository getInstance(Context context) {
        if (instance == null) {
            instance = new TourGuideRepository(context);
        }
        return instance;
    }

    public List<Destination> getAllDestinations() {
        return queryDestinations(null, null, "id ASC");
    }

    public List<Destination> getFeaturedDestinations() {
        return queryDestinations("is_featured = 1", null, "id ASC");
    }

    public List<Destination> getPopularDestinations() {
        return queryDestinations("is_popular = 1", null, "id ASC");
    }

    public List<Destination> getRecentDestinations() {
        return queryDestinations("is_recent = 1", null, "id DESC");
    }

    public Destination getDestinationById(int id) {
        List<Destination> list = queryDestinations("id = ?", new String[]{String.valueOf(id)}, null);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Destination> searchAndFilter(String query, String category, String region) {
        StringBuilder where = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();

        if (category != null && !category.isEmpty() && !"All".equalsIgnoreCase(category)) {
            where.append(" AND category = ?");
            args.add(category);
        }
        if (region != null && !region.isEmpty() && !"All Regions".equalsIgnoreCase(region)) {
            where.append(" AND region = ?");
            args.add(region);
        }
        if (query != null && !query.trim().isEmpty()) {
            String like = "%" + query.trim() + "%";
            where.append(" AND (name LIKE ? OR city LIKE ? OR region LIKE ? OR category LIKE ?)");
            args.add(like);
            args.add(like);
            args.add(like);
            args.add(like);
        }

        return queryDestinations(where.toString(), args.toArray(new String[0]), "is_featured DESC, name ASC");
    }

    public List<Destination> getNearbyDestinations(Destination current) {
        if (current == null) return new ArrayList<>();
        List<Destination> sameRegion = queryDestinations(
                "region = ? AND id != ?",
                new String[]{current.region, String.valueOf(current.id)},
                "is_popular DESC");
        if (sameRegion.size() < 3) {
            List<Destination> others = queryDestinations(
                    "region != ? AND id != ?",
                    new String[]{current.region, String.valueOf(current.id)},
                    "is_featured DESC LIMIT 3");
            for (Destination d : others) {
                if (sameRegion.size() < 4) sameRegion.add(d);
            }
        }
        return sameRegion;
    }

    public boolean isFavorite(int destinationId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(TourGuideDbHelper.TABLE_FAVORITES,
                new String[]{"destination_id"},
                "destination_id = ?",
                new String[]{String.valueOf(destinationId)},
                null, null, null)) {
            return c.moveToFirst();
        }
    }

    public boolean toggleFavorite(int destinationId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (isFavorite(destinationId)) {
            db.delete(TourGuideDbHelper.TABLE_FAVORITES, "destination_id = ?",
                    new String[]{String.valueOf(destinationId)});
            return false;
        } else {
            ContentValues cv = new ContentValues();
            cv.put("destination_id", destinationId);
            cv.put("saved_at", System.currentTimeMillis());
            db.insertWithOnConflict(TourGuideDbHelper.TABLE_FAVORITES, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            return true;
        }
    }

    public void setFavorite(int destinationId, boolean favorite) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (favorite) {
            ContentValues cv = new ContentValues();
            cv.put("destination_id", destinationId);
            cv.put("saved_at", System.currentTimeMillis());
            db.insertWithOnConflict(TourGuideDbHelper.TABLE_FAVORITES, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        } else {
            db.delete(TourGuideDbHelper.TABLE_FAVORITES, "destination_id = ?",
                    new String[]{String.valueOf(destinationId)});
        }
    }

    public List<Destination> getFavoriteDestinations() {
        List<Destination> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT d.* FROM " + TourGuideDbHelper.TABLE_DESTINATIONS + " d "
                + "INNER JOIN " + TourGuideDbHelper.TABLE_FAVORITES + " f ON d.id = f.destination_id "
                + "ORDER BY f.saved_at DESC";
        try (Cursor c = db.rawQuery(sql, null)) {
            while (c.moveToNext()) {
                list.add(readDestination(c));
            }
        }
        return list;
    }

    public List<TravelTip> getAllTravelTips() {
        List<TravelTip> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(TourGuideDbHelper.TABLE_TRAVEL_TIPS, null, null, null, null, null, "id ASC")) {
            while (c.moveToNext()) {
                list.add(new TravelTip(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("category")),
                        c.getString(c.getColumnIndexOrThrow("title")),
                        c.getString(c.getColumnIndexOrThrow("content"))
                ));
            }
        }
        return list;
    }

    public List<CulturalTopic> getAllCulturalTopics() {
        List<CulturalTopic> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(TourGuideDbHelper.TABLE_CULTURE, null, null, null, null, null, "id ASC")) {
            while (c.moveToNext()) {
                list.add(new CulturalTopic(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("title")),
                        c.getString(c.getColumnIndexOrThrow("subtitle")),
                        c.getString(c.getColumnIndexOrThrow("content")),
                        c.getString(c.getColumnIndexOrThrow("image_url")),
                        c.getString(c.getColumnIndexOrThrow("attribution"))
                ));
            }
        }
        return list;
    }

    private List<Destination> queryDestinations(String selection, String[] selectionArgs, String orderBy) {
        List<Destination> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(TourGuideDbHelper.TABLE_DESTINATIONS, null,
                selection, selectionArgs, null, null, orderBy)) {
            while (c.moveToNext()) {
                list.add(readDestination(c));
            }
        }
        return list;
    }

    private Destination readDestination(Cursor c) {
        return new Destination(
                c.getInt(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("name")),
                c.getString(c.getColumnIndexOrThrow("category")),
                c.getString(c.getColumnIndexOrThrow("city")),
                c.getString(c.getColumnIndexOrThrow("region")),
                c.getString(c.getColumnIndexOrThrow("description")),
                c.getString(c.getColumnIndexOrThrow("historical_background")),
                c.getString(c.getColumnIndexOrThrow("cultural_info")),
                c.getString(c.getColumnIndexOrThrow("best_time_to_visit")),
                c.getString(c.getColumnIndexOrThrow("travel_recommendations")),
                c.getDouble(c.getColumnIndexOrThrow("latitude")),
                c.getDouble(c.getColumnIndexOrThrow("longitude")),
                c.getString(c.getColumnIndexOrThrow("cover_image_url")),
                c.getString(c.getColumnIndexOrThrow("gallery_urls")),
                c.getString(c.getColumnIndexOrThrow("image_attribution")),
                c.getInt(c.getColumnIndexOrThrow("is_featured")) == 1,
                c.getInt(c.getColumnIndexOrThrow("is_popular")) == 1,
                c.getInt(c.getColumnIndexOrThrow("is_recent")) == 1
        );
    }
}
