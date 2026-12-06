package com.example.osullivanmoviesapp.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import com.example.osullivanmoviesapp.Model.Utilisateur;

public class UtilisateurRepository {
    private final MoviesDbHelper dbHelper;

    public UtilisateurRepository(Context context) {
        dbHelper = new MoviesDbHelper(context.getApplicationContext());
    }

    public long enregistrer(Utilisateur utilisateur) {
        if (utilisateur.getId() != null) {
            throw new IllegalStateException("L'utilisateur a déjà été enregistré");
        }

        SQLiteDatabase sqLiteDatabase = dbHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues(2);
        contentValues.put("nom_utilisateur", utilisateur.getNomUtilisateur());
        contentValues.put("password_hash", utilisateur.getMotDePasseHash());
        long id = sqLiteDatabase.insert("users", null, contentValues);
        if (id > 0) {
            utilisateur.setId(id);
        } else {
            throw new SQLiteException("Echec de l'insertion");
        }
        return id;
    }

    public Utilisateur rechercherParNomUtilisateur(String nomUtilisateur) {
        SQLiteDatabase sqLiteDatabase = dbHelper.getReadableDatabase();
        String[] columns = {"id", "nom_utilisateur", "password_hash"};
        String[] args = {nomUtilisateur};
        try (Cursor cursor =
                sqLiteDatabase.query(
                        "users", columns, "nom_utilisateur = ?", args, null, null, null)) {
            if (!cursor.moveToFirst()) return null;
            int usernameCursorColumnIndexOrThrow = cursor.getColumnIndexOrThrow("nom_utilisateur");
            int passwordHashCursorColumnIndexOrThrow =
                    cursor.getColumnIndexOrThrow("password_hash");
            int idCursorColumnIndexOrThrow = cursor.getColumnIndexOrThrow("id");
            Utilisateur utilisateur =
                    new Utilisateur(
                            cursor.getString(usernameCursorColumnIndexOrThrow),
                            cursor.getString(passwordHashCursorColumnIndexOrThrow));
            utilisateur.setId(cursor.getLong(idCursorColumnIndexOrThrow));
            return utilisateur;
        }
    }
}
