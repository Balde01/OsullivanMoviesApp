package com.example.osullivanmoviesapp.View;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.osullivanmoviesapp.R;
import com.example.osullivanmoviesapp.Util.InterstitialAdManager;
import com.example.osullivanmoviesapp.Util.ProfileHeader;

public class MainActivity extends AppCompatActivity {

    private Button btnQuizActivity;
    private Button btnFilmsActivity;
    private Button btnContactActivity;

    private InterstitialAdManager adManager;

    private boolean retourDepuisSection = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        adManager = new InterstitialAdManager(this);
        adManager.initialiser();
        ProfileHeader.bind(this);
        btnQuizActivity = findViewById(R.id.btnQuiz);
        btnFilmsActivity = findViewById(R.id.btnFilms);
        btnContactActivity = findViewById(R.id.btnContact);

        btnFilmsActivity.setOnClickListener(v -> ouvrirSection(FilmsActivity.class));

        btnQuizActivity.setOnClickListener(v -> ouvrirSection(QuizActivity.class));

        btnContactActivity.setOnClickListener(v -> ouvrirSection(ContactActivity.class));
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (retourDepuisSection) {

            retourDepuisSection = false;

            getWindow()
                    .getDecorView()
                    .post(
                            () -> {
                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                adManager.afficherPublicite(() -> adManager.chargerPublicite());
                            });
        }
    }

    private void ouvrirSection(Class<?> activityClass) {

        retourDepuisSection = true;

        adManager.chargerPublicite();

        Intent intent = new Intent(this, activityClass);

        startActivity(intent);
    }
}
