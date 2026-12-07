package com.example.osullivanmoviesapp.Util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE);
    }

    public void saveUsername(String username) {
        preferences.edit().putString("username", username).apply();
    }

    public String getUsername() {
        return preferences.getString("username", null);
    }

    public void saveLastUsername(String username) {
        preferences.edit().putString("last_username", username).apply();
    }

    public String getLastUsername() {
        return preferences.getString("last_username", "");
    }

    public void logout() {
        preferences.edit().clear().apply();
    }
}
