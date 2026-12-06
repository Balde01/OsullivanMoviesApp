package com.example.osullivanmoviesapp.Util;

import android.app.Activity;
import android.widget.TextView;
import com.example.osullivanmoviesapp.R;

public final class ProfileHeader {

    private ProfileHeader() {}

    public static void bind(Activity activity) {

        SessionManager session = new SessionManager(activity);

        TextView txtUsername = activity.findViewById(R.id.txtUsername);

        txtUsername.setText(session.getUsername());
    }
}
