package com.example.osullivanmoviesapp.View;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.osullivanmoviesapp.R;
import com.example.osullivanmoviesapp.Util.ProfileHeader;

public class ContactActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);
        ProfileHeader.bind(this);
    }
}
