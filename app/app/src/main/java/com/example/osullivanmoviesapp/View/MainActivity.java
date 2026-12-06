package com.example.osullivanmoviesapp.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.osullivanmoviesapp.R;
import com.example.osullivanmoviesapp.Util.ProfileHeader;

public class MainActivity extends AppCompatActivity {

    private Button btnQuizActivity;
    private Button btnFilmsActivity;
    private Button btnContactActivity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ProfileHeader.bind(this);
        btnQuizActivity = findViewById(R.id.btnQuiz);
        btnFilmsActivity = findViewById(R.id.btnFilms);
        btnContactActivity = findViewById(R.id.btnContact);

        btnQuizActivity.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(MainActivity.this, QuizActivity.class);
                        startActivity(intent);
                    }
                });

        btnFilmsActivity.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(MainActivity.this, FilmsActivity.class);
                        startActivity(intent);
                    }
                });

        btnContactActivity.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(MainActivity.this, ContactActivity.class);
                        startActivity(intent);
                    }
                });
    }
}
