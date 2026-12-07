package com.example.osullivanmoviesapp.Service;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import com.example.osullivanmoviesapp.Model.Question;
import com.example.osullivanmoviesapp.Model.Quiz;
import com.example.osullivanmoviesapp.R;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class QuizService {

    private static final int NOMBRE_QUESTIONS = 5;

    private final Resources resources;

    public QuizService(Context context) {
        this.resources = context.getResources();
    }

    public Quiz creerQuiz() {

        List<Question> questions = chargerQuestions();

        Collections.shuffle(questions);

        List<Question> questionsSelectionnees = new ArrayList<>();

        for (int i = 0; i < NOMBRE_QUESTIONS; i++) {

            Question question = melangerReponses(questions.get(i));

            questionsSelectionnees.add(question);
        }

        return new Quiz(questionsSelectionnees);
    }

    private List<Question> chargerQuestions() {

        String[] enonces = resources.getStringArray(R.array.quiz_questions);

        int[] bonnesReponses = resources.getIntArray(R.array.quiz_correct_answers);

        TypedArray choix = resources.obtainTypedArray(R.array.quiz_answers);

        List<Question> questions = new ArrayList<>();

        try {

            if (enonces.length < NOMBRE_QUESTIONS
                    || enonces.length != bonnesReponses.length
                    || enonces.length != choix.length()) {

                throw new IllegalStateException("Les ressources du quiz sont invalides");
            }

            for (int i = 0; i < enonces.length; i++) {

                int resourceId = choix.getResourceId(i, 0);

                String[] reponses = resources.getStringArray(resourceId);

                Question question =
                        new Question(enonces[i], Arrays.asList(reponses), bonnesReponses[i]);

                questions.add(question);
            }

        } finally {

            choix.recycle();
        }

        return questions;
    }

    private Question melangerReponses(Question question) {

        List<Integer> indexes = new ArrayList<>(Arrays.asList(0, 1, 2, 3));

        Collections.shuffle(indexes);

        List<String> choixMelanges = new ArrayList<>();

        for (int index : indexes) {

            choixMelanges.add(question.choix().get(index));
        }

        int nouvelIndex = indexes.indexOf(question.indexBonneReponse());

        return new Question(question.enonce(), choixMelanges, nouvelIndex);
    }
}
