package com.example.osullivanmoviesapp.View;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.osullivanmoviesapp.Model.Question;
import com.example.osullivanmoviesapp.Model.Quiz;
import com.example.osullivanmoviesapp.R;
import com.example.osullivanmoviesapp.Service.QuizService;
import com.example.osullivanmoviesapp.Util.ProfileHeader;
import com.google.android.material.button.MaterialButton;

public class QuizActivity extends AppCompatActivity {

    private Quiz quiz;

    private TextView tvQuizQuestion;
    private TextView tvQuizProgress;
    private TextView tvQuizPercentage;

    private ProgressBar progressQuiz;

    private MaterialButton[] btnAnswers;
    private MaterialButton btnNextQuestion;

    private ScrollView scrollQuiz;

    private int selectedAnswer = -1;
    private boolean questionValidee = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        ProfileHeader.bind(this);

        QuizService quizService = new QuizService(this);
        quiz = quizService.creerQuiz();

        initialiserComposants();
        initialiserEvenements();
        afficherQuestion();
    }

    private void initialiserComposants() {

        tvQuizQuestion = findViewById(R.id.tvQuizQuestion);

        tvQuizProgress = findViewById(R.id.tvQuizProgress);

        tvQuizPercentage = findViewById(R.id.tvQuizPercentage);

        progressQuiz = findViewById(R.id.progressQuiz);

        btnNextQuestion = findViewById(R.id.btnNextQuestion);

        btnAnswers =
                new MaterialButton[] {
                    findViewById(R.id.btnAnswer1),
                    findViewById(R.id.btnAnswer2),
                    findViewById(R.id.btnAnswer3),
                    findViewById(R.id.btnAnswer4)
                };

        scrollQuiz = findViewById(R.id.scrollQuiz);
    }

    private void initialiserEvenements() {

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        for (int i = 0; i < btnAnswers.length; i++) {

            final int index = i;

            btnAnswers[i].setOnClickListener(v -> selectionnerReponse(index));
        }

        btnNextQuestion.setOnClickListener(
                v -> {
                    if (questionValidee) {
                        passerQuestionSuivante();
                    } else {
                        validerReponse();
                    }
                });
    }

    private void afficherQuestion() {

        Question question = quiz.getQuestions().get(quiz.getIndexCourant());

        selectedAnswer = -1;
        questionValidee = false;

        tvQuizQuestion.setText(question.enonce());

        for (int i = 0; i < btnAnswers.length; i++) {

            btnAnswers[i].setEnabled(true);

            btnAnswers[i].setText(question.choix().get(i));
        }

        btnNextQuestion.setText(R.string.quiz_validate_answer);

        btnNextQuestion.setEnabled(false);

        actualiserCouleurs();
        actualiserProgression();
        scrollQuiz.post(() -> scrollQuiz.scrollTo(0, 0));
    }

    private void selectionnerReponse(int index) {

        if (questionValidee) {
            return;
        }

        selectedAnswer = index;

        actualiserCouleurs();

        btnNextQuestion.setEnabled(true);
    }

    private void actualiserCouleurs() {

        for (int i = 0; i < btnAnswers.length; i++) {

            boolean selected = i == selectedAnswer;

            appliquerCouleurs(
                    btnAnswers[i],
                    selected ? R.color.accent : R.color.secondary,
                    selected ? R.color.primary : R.color.text_primary,
                    selected ? R.color.accent : R.color.text_secondary);
        }
    }

    private void appliquerCouleurs(
            MaterialButton button, int backgroundColor, int textColor, int strokeColor) {

        button.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(this, backgroundColor)));

        button.setTextColor(ContextCompat.getColor(this, textColor));

        button.setStrokeColor(ColorStateList.valueOf(ContextCompat.getColor(this, strokeColor)));
    }

    private void validerReponse() {

        if (selectedAnswer == -1 || questionValidee || quiz.estTermine()) {
            return;
        }

        Question question = quiz.getQuestions().get(quiz.getIndexCourant());

        int indexBonneReponse = question.indexBonneReponse();

        boolean correcte = quiz.repondre(selectedAnswer);

        questionValidee = true;

        afficherCorrection(indexBonneReponse);

        Toast.makeText(
                        this,
                        correcte ? R.string.quiz_correct_message : R.string.quiz_incorrect_message,
                        Toast.LENGTH_SHORT)
                .show();

        btnNextQuestion.setText(quiz.estTermine() ? R.string.quiz_result : R.string.next_question);
    }

    private void afficherCorrection(int indexBonneReponse) {

        for (int i = 0; i < btnAnswers.length; i++) {

            MaterialButton button = btnAnswers[i];

            button.setEnabled(false);

            if (i == indexBonneReponse) {

                appliquerCouleurs(
                        button, R.color.quiz_correct, R.color.text_primary, R.color.quiz_correct);

            } else if (i == selectedAnswer) {

                appliquerCouleurs(
                        button,
                        R.color.quiz_incorrect,
                        R.color.text_primary,
                        R.color.quiz_incorrect);

            } else {

                appliquerCouleurs(
                        button, R.color.secondary, R.color.text_primary, R.color.text_secondary);
            }
        }
    }

    private void passerQuestionSuivante() {

        if (quiz.estTermine()) {
            afficherResultat();
        } else {
            afficherQuestion();
        }
    }

    private void actualiserProgression() {

        int current = quiz.getIndexCourant() + 1;

        int total = quiz.getQuestions().size();

        int percentage = current * 100 / total;

        tvQuizProgress.setText(getString(R.string.quiz_progress_format, current, total));

        tvQuizPercentage.setText(getString(R.string.quiz_percentage_format, percentage));

        progressQuiz.setMax(total);
        progressQuiz.setProgress(current);
    }

    private void afficherResultat() {

        Intent intent = new Intent(this, QuizResultActivity.class);

        intent.putExtra("score", quiz.getScore());

        intent.putExtra("total", quiz.getQuestions().size());

        startActivity(intent);

        finish();
    }
}
