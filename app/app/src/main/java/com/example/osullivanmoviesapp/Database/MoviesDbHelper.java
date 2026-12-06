package com.example.osullivanmoviesapp.Database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MoviesDbHelper extends SQLiteOpenHelper {
    public MoviesDbHelper(Context context) {
        super(context, "movies.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        String sql =
                "CREATE TABLE users (\n"
                        + "  id INTEGER PRIMARY KEY,\n"
                        + "  nom_utilisateur TEXT NOT NULL UNIQUE,\n"
                        + "  password_hash TEXT NOT NULL)\n";
        sqLiteDatabase.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {}
}
