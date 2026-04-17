package com.example.project53.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.project53.model.Student;

import java.util.ArrayList;
import java.util.List;

public class SQLiteHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "students_db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_STUDENT = "students";
    public static final String COL_ID = "id";
    public static final String COL_HOTEN = "hoTen";
    public static final String COL_GIOITINH = "gioiTinh";
    public static final String COL_NGAYSINH = "ngaySinh";
    public static final String COL_CHIEUCAO = "chieuCao";
    public static final String COL_CANNANG = "canNang";
    public static final String COL_SYNCED = "synced";

    public SQLiteHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_STUDENT + " (" +
                COL_ID + " TEXT PRIMARY KEY, " +
                COL_HOTEN + " TEXT, " +
                COL_GIOITINH + " INTEGER, " +
                COL_NGAYSINH + " TEXT, " +
                COL_CHIEUCAO + " INTEGER, " +
                COL_CANNANG + " REAL, " +
                COL_SYNCED + " INTEGER)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENT);
        onCreate(db);
    }

    public long insertStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ID, student.getId());
        values.put(COL_HOTEN, student.getHoTen());
        values.put(COL_GIOITINH, student.isGioiTinh() ? 1 : 0);
        values.put(COL_NGAYSINH, student.getNgaySinh());
        values.put(COL_CHIEUCAO, student.getChieuCao());
        values.put(COL_CANNANG, student.getCanNang());
        values.put(COL_SYNCED, student.getSynced());

        return db.insertWithOnConflict(TABLE_STUDENT, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_STUDENT, null);
        if (cursor.moveToFirst()) {
            do {
                Student s = new Student();
                s.setId(cursor.getString(cursor.getColumnIndexOrThrow(COL_ID)));
                s.setHoTen(cursor.getString(cursor.getColumnIndexOrThrow(COL_HOTEN)));
                s.setGioiTinh(cursor.getInt(cursor.getColumnIndexOrThrow(COL_GIOITINH)) == 1);
                s.setNgaySinh(cursor.getString(cursor.getColumnIndexOrThrow(COL_NGAYSINH)));
                s.setChieuCao(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CHIEUCAO)));
                s.setCanNang(cursor.getFloat(cursor.getColumnIndexOrThrow(COL_CANNANG)));
                s.setSynced(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SYNCED)));
                list.add(s);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Student> getUnsyncedStudents() {
        List<Student> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_STUDENT + " WHERE " + COL_SYNCED + " = 0", null);
        if (cursor.moveToFirst()) {
            do {
                Student s = new Student();
                s.setId(cursor.getString(cursor.getColumnIndexOrThrow(COL_ID)));
                s.setHoTen(cursor.getString(cursor.getColumnIndexOrThrow(COL_HOTEN)));
                s.setGioiTinh(cursor.getInt(cursor.getColumnIndexOrThrow(COL_GIOITINH)) == 1);
                s.setNgaySinh(cursor.getString(cursor.getColumnIndexOrThrow(COL_NGAYSINH)));
                s.setChieuCao(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CHIEUCAO)));
                s.setCanNang(cursor.getFloat(cursor.getColumnIndexOrThrow(COL_CANNANG)));
                s.setSynced(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SYNCED)));
                list.add(s);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int countUnsyncedStudents() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_STUDENT + " WHERE " + COL_SYNCED + " = 0", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public void markAsSynced(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SYNCED, 1);
        db.update(TABLE_STUDENT, values, COL_ID + "=?", new String[]{id});
    }

    public void deleteStudent(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_STUDENT, COL_ID + "=?", new String[]{id});
    }

    public void deleteAllStudents() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_STUDENT, null, null);
    }
}