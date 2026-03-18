package com.example.eventmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "eventmanager.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createEventsTable = "CREATE TABLE events (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "poster TEXT, " +
                "event_date TEXT, " +
                "registration_closing_date TEXT, " +
                "max_seats INTEGER)";
        db.execSQL(createEventsTable);

        String createRegistrationsTable = "CREATE TABLE registrations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "event_id INTEGER, " +
                "name TEXT NOT NULL, " +
                "phone TEXT NOT NULL, " +
                "email TEXT, " +
                "age TEXT, " +
                "gender TEXT, " +
                "registration_date TEXT)";
        db.execSQL(createRegistrationsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS events");
        db.execSQL("DROP TABLE IF EXISTS registrations");
        onCreate(db);
    }

    // Events Operations
    public long addEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", event.getTitle());
        values.put("description", event.getDescription());
        values.put("poster", event.getPoster());
        values.put("event_date", event.getEventDate());
        values.put("registration_closing_date", event.getRegistrationClosingDate());
        values.put("max_seats", event.getMaxSeats());
        return db.insert("events", null, values);
    }

    public int updateEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", event.getTitle());
        values.put("description", event.getDescription());
        values.put("poster", event.getPoster());
        values.put("event_date", event.getEventDate());
        values.put("registration_closing_date", event.getRegistrationClosingDate());
        values.put("max_seats", event.getMaxSeats());
        return db.update("events", values, "id = ?", new String[]{String.valueOf(event.getId())});
    }

    public Event getEvent(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM events WHERE id = ?", new String[]{String.valueOf(id)});
        if (cursor != null && cursor.moveToFirst()) {
            Event event = new Event(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("title")),
                cursor.getString(cursor.getColumnIndexOrThrow("description")),
                cursor.getString(cursor.getColumnIndexOrThrow("poster")),
                cursor.getString(cursor.getColumnIndexOrThrow("event_date")),
                cursor.getString(cursor.getColumnIndexOrThrow("registration_closing_date")),
                cursor.getInt(cursor.getColumnIndexOrThrow("max_seats"))
            );
            cursor.close();
            return event;
        }
        return null;
    }

    public List<Event> getAllEvents() {
        List<Event> eventList = new ArrayList<>();
        String selectQuery = "SELECT * FROM events ORDER BY id DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Event event = new Event(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getString(cursor.getColumnIndexOrThrow("poster")),
                    cursor.getString(cursor.getColumnIndexOrThrow("event_date")),
                    cursor.getString(cursor.getColumnIndexOrThrow("registration_closing_date")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("max_seats"))
                );
                eventList.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return eventList;
    }

    public List<Event> getValidEventsForRegistration() {
        List<Event> eventList = new ArrayList<>();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String query = "SELECT * FROM events WHERE registration_closing_date >= ? ORDER BY event_date ASC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{currentDate});
        if (cursor.moveToFirst()) {
            do {
                Event event = new Event(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getString(cursor.getColumnIndexOrThrow("poster")),
                    cursor.getString(cursor.getColumnIndexOrThrow("event_date")),
                    cursor.getString(cursor.getColumnIndexOrThrow("registration_closing_date")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("max_seats"))
                );
                eventList.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return eventList;
    }

    // Registrations Operations
    public long addRegistration(Registration reg) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("event_id", reg.getEventId());
        values.put("name", reg.getName());
        values.put("phone", reg.getPhone());
        values.put("email", reg.getEmail());
        values.put("age", reg.getAge());
        values.put("gender", reg.getGender());
        String regDate = reg.getRegistrationDate();
        if (regDate == null || regDate.trim().isEmpty()) {
            regDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        }
        values.put("registration_date", regDate);
        return db.insert("registrations", null, values);
    }

    public List<Registration> getRegistrationsForEvent(int eventId, String filterQuery) {
        List<Registration> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;
        if (filterQuery != null && !filterQuery.trim().isEmpty()) {
            String q = "%" + filterQuery + "%";
            cursor = db.rawQuery("SELECT * FROM registrations WHERE event_id = ? AND (name LIKE ? OR phone LIKE ?) ORDER BY id DESC", 
                new String[]{String.valueOf(eventId), q, q});
        } else {
            cursor = db.rawQuery("SELECT * FROM registrations WHERE event_id = ? ORDER BY id DESC", 
                new String[]{String.valueOf(eventId)});
        }

        if (cursor.moveToFirst()) {
            do {
                Registration reg = new Registration(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("event_id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                    cursor.getString(cursor.getColumnIndexOrThrow("email")),
                    cursor.getString(cursor.getColumnIndexOrThrow("age")),
                    cursor.getString(cursor.getColumnIndexOrThrow("gender")),
                    cursor.getString(cursor.getColumnIndexOrThrow("registration_date"))
                );
                list.add(reg);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}
