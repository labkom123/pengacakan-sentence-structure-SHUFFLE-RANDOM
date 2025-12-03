package com.example.sentencestructure;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.*;

import java.util.ArrayList;
import java.util.List;

public class SiswaDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "siswa_db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_SISWA = "siswa";
    public static final String COL_ID = "id";
    public static final String COL_NIS = "nis";
    public static final String COL_USERNAME = "username";
    public static final String COL_KELAS = "kelas";

    public SiswaDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_SISWA + "("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NIS + " TEXT UNIQUE, "
                + COL_USERNAME + " TEXT, "
                + COL_KELAS + " TEXT)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SISWA);
        onCreate(db);
    }

    // Menambah data siswa
    public boolean tambahSiswa(Siswa siswa) {
        if (getSiswaByNis(siswa.getNis()) != null) {
            return false; // NIS sudah ada
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NIS, siswa.getNis());
        values.put(COL_USERNAME, siswa.getUsername());
        values.put(COL_KELAS, siswa.getKelas());

        long result = db.insert(TABLE_SISWA, null, values);
        db.close();
        return result != -1;
    }

    // Mengambil semua siswa
    public List<Siswa> getAllSiswa() {
        List<Siswa> siswaList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.query(TABLE_SISWA, null, null, null, null, null, COL_ID + " DESC")) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Siswa siswa = new Siswa();
                    siswa.setId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))));
                    siswa.setNis(cursor.getString(cursor.getColumnIndexOrThrow(COL_NIS)));
                    siswa.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COL_USERNAME)));
                    siswa.setKelas(cursor.getString(cursor.getColumnIndexOrThrow(COL_KELAS)));
                    siswaList.add(siswa);
                } while (cursor.moveToNext());
            }
        }

        db.close();
        return siswaList;
    }

    // Update data siswa
    public boolean updateSiswa(Siswa siswa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NIS, siswa.getNis());
        values.put(COL_USERNAME, siswa.getUsername());
        values.put(COL_KELAS, siswa.getKelas());

        int rows = db.update(TABLE_SISWA, values, COL_ID + "=?", new String[]{siswa.getId()});
        db.close();
        return rows > 0;
    }

    // Hapus siswa berdasarkan ID
    public boolean hapusSiswa(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_SISWA, COL_ID + "=?", new String[]{id});
        db.close();
        return rows > 0;
    }

    // Cek apakah NIS sudah digunakan
    public Siswa getSiswaByNis(String nis) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SISWA, null, COL_NIS + "=?", new String[]{nis}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Siswa siswa = new Siswa();
            siswa.setId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))));
            siswa.setNis(cursor.getString(cursor.getColumnIndexOrThrow(COL_NIS)));
            siswa.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COL_USERNAME)));
            siswa.setKelas(cursor.getString(cursor.getColumnIndexOrThrow(COL_KELAS)));
            cursor.close();
            db.close();
            return siswa;
        }

        if (cursor != null) cursor.close();
        db.close();
        return null;
    }
}
