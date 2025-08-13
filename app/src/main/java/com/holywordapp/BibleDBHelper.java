package com.holywordapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class BibleDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "bsi_te.db";
    private static final int DB_VERSION = 1;
    private final String DB_PATH;
    private final Context context;

    public BibleDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
        this.DB_PATH = context.getDatabasePath(DB_NAME).getPath();
        copyDatabase();
    }

    private void copyDatabase() {
        try {
            if (!new File(DB_PATH).exists()) {
                this.getReadableDatabase();
                InputStream is = context.getAssets().open(DB_NAME);
                OutputStream os = new FileOutputStream(DB_PATH);

                byte[] buffer = new byte[1024];
                int length;
                while ((length = is.read(buffer)) > 0) os.write(buffer, 0, length);

                os.flush(); os.close(); is.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override public void onCreate(SQLiteDatabase db) {}
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}

    public List<Integer> getChapters(String book) {
        List<Integer> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT DISTINCT c FROM verse WHERE b = ? ORDER BY c", new String[]{book});
        while (c.moveToNext()) list.add(c.getInt(0));
        c.close();
        return list;
    }

    public List<BibleVerse> getVerses(String book, int chapter) {
        List<BibleVerse> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT v, t FROM verse WHERE b = ? AND c = ? ORDER BY v", new String[]{book, String.valueOf(chapter)});
        while (c.moveToNext()) list.add(new BibleVerse(c.getInt(0), c.getString(1)));
        c.close();
        return list;
    }
}
