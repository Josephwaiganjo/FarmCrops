package com.muranga.farmcrop;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "farmcrop.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_CROPS = "crops";
    public static final String COL_CROP_ID = "id";
    public static final String COL_CROP_NAME = "crop_name";
    public static final String COL_PLOT_NAME = "plot_name";
    public static final String COL_PLANTING_DATE = "planting_date";
    public static final String COL_HARVEST_DATE = "harvest_date";
    public static final String COL_AREA = "area_planted";

    public static final String TABLE_ACTIVITIES = "activities";
    public static final String COL_ACT_ID = "id";
    public static final String COL_ACT_CROP_ID = "crop_id";
    public static final String COL_ACT_TYPE = "activity_type";
    public static final String COL_ACT_DATE = "activity_date";
    public static final String COL_ACT_NOTES = "notes";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_CROPS + " (" +
                COL_CROP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CROP_NAME + " TEXT NOT NULL, " +
                COL_PLOT_NAME + " TEXT NOT NULL, " +
                COL_PLANTING_DATE + " TEXT NOT NULL, " +
                COL_HARVEST_DATE + " TEXT NOT NULL, " +
                COL_AREA + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_ACTIVITIES + " (" +
                COL_ACT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ACT_CROP_ID + " INTEGER NOT NULL, " +
                COL_ACT_TYPE + " TEXT NOT NULL, " +
                COL_ACT_DATE + " TEXT NOT NULL, " +
                COL_ACT_NOTES + " TEXT, " +
                "FOREIGN KEY(" + COL_ACT_CROP_ID + ") REFERENCES " + TABLE_CROPS + "(" + COL_CROP_ID + "))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ACTIVITIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CROPS);
        onCreate(db);
    }

    // ---------- CROP CRUD ----------

    public long addCrop(Crop crop) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CROP_NAME, crop.getName());
        cv.put(COL_PLOT_NAME, crop.getPlotName());
        cv.put(COL_PLANTING_DATE, crop.getPlantingDate());
        cv.put(COL_HARVEST_DATE, crop.getHarvestDate());
        cv.put(COL_AREA, crop.getArea());
        long id = db.insert(TABLE_CROPS, null, cv);
        db.close();
        return id;
    }

    public void updateCrop(Crop crop) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CROP_NAME, crop.getName());
        cv.put(COL_PLOT_NAME, crop.getPlotName());
        cv.put(COL_PLANTING_DATE, crop.getPlantingDate());
        cv.put(COL_HARVEST_DATE, crop.getHarvestDate());
        cv.put(COL_AREA, crop.getArea());
        db.update(TABLE_CROPS, cv, COL_CROP_ID + "=?", new String[]{String.valueOf(crop.getId())});
        db.close();
    }

    public void deleteCrop(long cropId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_ACTIVITIES, COL_ACT_CROP_ID + "=?", new String[]{String.valueOf(cropId)});
        db.delete(TABLE_CROPS, COL_CROP_ID + "=?", new String[]{String.valueOf(cropId)});
        db.close();
    }

    public Crop getCrop(long cropId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_CROPS, null, COL_CROP_ID + "=?",
                new String[]{String.valueOf(cropId)}, null, null, null);
        Crop crop = null;
        if (c.moveToFirst()) crop = cropFromCursor(c);
        c.close();
        db.close();
        return crop;
    }

    public List<Crop> getAllCrops() {
        List<Crop> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_CROPS, null, null, null, null, null, COL_CROP_NAME + " ASC");
        while (c.moveToNext()) list.add(cropFromCursor(c));
        c.close();
        db.close();
        return list;
    }

    public List<Crop> searchCrops(String query) {
        List<Crop> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String like = "%" + query + "%";
        Cursor c = db.query(TABLE_CROPS, null,
                COL_CROP_NAME + " LIKE ? OR " + COL_PLOT_NAME + " LIKE ?",
                new String[]{like, like}, null, null, COL_CROP_NAME + " ASC");
        while (c.moveToNext()) list.add(cropFromCursor(c));
        c.close();
        db.close();
        return list;
    }

    private Crop cropFromCursor(Cursor c) {
        Crop crop = new Crop();
        crop.setId(c.getLong(c.getColumnIndexOrThrow(COL_CROP_ID)));
        crop.setName(c.getString(c.getColumnIndexOrThrow(COL_CROP_NAME)));
        crop.setPlotName(c.getString(c.getColumnIndexOrThrow(COL_PLOT_NAME)));
        crop.setPlantingDate(c.getString(c.getColumnIndexOrThrow(COL_PLANTING_DATE)));
        crop.setHarvestDate(c.getString(c.getColumnIndexOrThrow(COL_HARVEST_DATE)));
        crop.setArea(c.getString(c.getColumnIndexOrThrow(COL_AREA)));
        return crop;
    }

    // ---------- ACTIVITY CRUD ----------

    public long addActivity(FarmActivityLog log) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_ACT_CROP_ID, log.getCropId());
        cv.put(COL_ACT_TYPE, log.getActivityType());
        cv.put(COL_ACT_DATE, log.getDate());
        cv.put(COL_ACT_NOTES, log.getNotes());
        long id = db.insert(TABLE_ACTIVITIES, null, cv);
        db.close();
        return id;
    }

    public List<FarmActivityLog> getActivitiesForCrop(long cropId) {
        List<FarmActivityLog> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_ACTIVITIES, null, COL_ACT_CROP_ID + "=?",
                new String[]{String.valueOf(cropId)}, null, null, COL_ACT_DATE + " DESC");
        while (c.moveToNext()) {
            FarmActivityLog log = new FarmActivityLog();
            log.setId(c.getLong(c.getColumnIndexOrThrow(COL_ACT_ID)));
            log.setCropId(c.getLong(c.getColumnIndexOrThrow(COL_ACT_CROP_ID)));
            log.setActivityType(c.getString(c.getColumnIndexOrThrow(COL_ACT_TYPE)));
            log.setDate(c.getString(c.getColumnIndexOrThrow(COL_ACT_DATE)));
            log.setNotes(c.getString(c.getColumnIndexOrThrow(COL_ACT_NOTES)));
            list.add(log);
        }
        c.close();
        db.close();
        return list;
    }

    public int getTotalCrops() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CROPS, null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        db.close();
        return count;
    }

    public int getUpcomingHarvestsCount(int withinDays) {
        List<Crop> all = getAllCrops();
        int count = 0;
        for (Crop crop : all) {
            long days = crop.getDaysToHarvest();
            if (days >= 0 && days <= withinDays) count++;
        }
        return count;
    }
}