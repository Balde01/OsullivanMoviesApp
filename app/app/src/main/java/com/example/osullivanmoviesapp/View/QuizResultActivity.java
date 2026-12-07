package com.example.osullivanmoviesapp.View;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.osullivanmoviesapp.R;
import com.example.osullivanmoviesapp.Util.ProfileHeader;

public class QuizResultActivity extends AppCompatActivity {

    private TextView tvFinalScore;
    private TextView tvResultMessage;
    private TextView tvResultAdvice;

    private ProgressBar progressResult;

    private int score;
    private int total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_result);

        ProfileHeader.bind(this);

        initialiserComposants();

        score = getIntent().getIntExtra("score", -1);

        total = getIntent().getIntExtra("total", 5);

        if (total <= 0 || score < 0 || score > total) {

            finish();

            return;
        }

        afficherResultat();

        initialiserEvenements();
    }

    private void initialiserComposants() {

        tvFinalScore = findViewById(R.id.tvFinalScore);

        tvResultMessage = findViewById(R.id.tvResultMessage);

        tvResultAdvice = findViewById(R.id.tvResultAdvice);

        progressResult = findViewById(R.id.progressResult);
    }

    private void afficherResultat() {

        tvFinalScore.setText(getString(R.string.quiz_score_format, score, total));

        progressResult.setMax(total);

        progressResult.setProgress(score);

        int percentage = score * 100 / total;

        if (percentage == 100) {

            tvResultMessage.setText(R.string.quiz_excellent);

            tvResultAdvice.setText(R.string.quiz_excellent_advice);

        } else if (percentage >= 60) {

            tvResultMessage.setText(R.string.quiz_good);

            tvResultAdvice.setText(R.string.quiz_good_advice);

        } else {

            tvResultMessage.setText(R.string.quiz_bad);

            tvResultAdvice.setText(R.string.quiz_bad_advice);
        }
    }

    private void initialiserEvenements() {

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnReplay).setOnClickListener(v -> rejouer());
    }

    private void rejouer() {

        Intent intent = new Intent(this, QuizActivity.class);

        startActivity(intent);

        finish();
    }
}
