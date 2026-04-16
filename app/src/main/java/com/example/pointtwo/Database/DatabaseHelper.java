package com.example.pointtwo.Database;

import android.content.Context;
import android.content.ContentValues;

import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteDatabase;
import android.database.Cursor;

import com.example.pointtwo.Models.User;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class DatabaseHelper extends SQLiteOpenHelper {


    public static final String DB_NAME = "PointTwo.db";
    public static final String TABLE_USERS = "users";
    public static final String TABLE_TASK = "task";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, 1);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys = ON;");
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_TABLE_USERS = String.format(
                """
                                    CREATE TABLE IF NOT EXISTS %s(
                                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                                        first_name TEXT NOT NULL,
                                        middle_name TEXT NULL,
                                        last_name TEXT NOT NULL,
                                        email TEXT UNIQUE NOT NULL,
                                        password TEXT NOT NULL,
                                        role TEXT DEFAULT 'Customer' NOT NULL,
                                        is_active INTEGER DEFAULT 1 NOT NULL,
                                        created_at TEXT DEFAULT (datetime('now', 'localtime')),
                                        updated_at TEXT DEFAULT (datetime('now', 'localtime')),
                                        CONSTRAINT CHK_ROLE CHECK (role IN ("Customer", "Employee", "Admin"))
                                        )
                        """, TABLE_USERS);


        String CREATE_TABLE_TASKS = String.format(

                """
                                    CREATE TABLE IF NOT EXISTS %s(
                                       id INTEGER PRIMARY KEY AUTOINCREMENT,
                                       user_id INTEGER NOT NULL,
                                       title TEXT NOT NULL,
                                       status TEXT DEFAULT 'Pending',
                                       priority TEXT DEFAULT 'Medium',
                                       created_at TEXT DEFAULT (datetime('now', 'localtime')),
                                       updated_at TEXT DEFAULT (datetime('now', 'localtime')),
                                       CONSTRAINT CHK_STATUS CHECK (status IN ('Pending', 'In Progress', 'Completed', 'Cancelled')),
                                       CONSTRAINT CHK_PRIORITY CHECK (priority IN ('Low', 'Medium', 'High')),
                                       CONSTRAINT FK_Tasks_Users FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
                                    )
                        """, TABLE_TASK);

        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_TASKS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return password;
    }

    public boolean checkUser(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE email = ?", new String[]{email});

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public User authenticateAndGetUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashedPassword = hashPassword(password);

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE email = ? AND password = ?", new String[]{email, hashedPassword});

        User loggedInUser = null;

        if (cursor.moveToFirst()) {
            String firstName = cursor.getString(cursor.getColumnIndexOrThrow("first_name"));
            String middleName = cursor.getString(cursor.getColumnIndexOrThrow("middle_name"));
            String lastName = cursor.getString(cursor.getColumnIndexOrThrow("last_name"));
            String dbEmail = cursor.getString(cursor.getColumnIndexOrThrow("email"));
            String dbPassword = cursor.getString(cursor.getColumnIndexOrThrow("password"));
            String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));

            loggedInUser = new User(firstName, middleName, lastName, dbEmail, dbPassword, role);
        }

        cursor.close();
        return loggedInUser;
    }

    public boolean addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("first_name", user.getFirstName());
        values.put("middle_name", user.getMiddleName());
        values.put("last_name", user.getLastName());
        values.put("email", user.getEmail());

        values.put("password", hashPassword(user.getPassword()));

        values.put("role", user.getRole());

        long result = db.insert(TABLE_USERS, null, values);

        return result != -1;
    }


}
