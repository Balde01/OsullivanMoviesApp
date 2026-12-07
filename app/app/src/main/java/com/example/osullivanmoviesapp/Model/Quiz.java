package com.example.osullivanmoviesapp.Model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Quiz {
    private final List<Question> questions;
    private int indexCourant;
    private int score;

    public Quiz(List<Question> questions) {
        if (questions == null
                || questions.size() != 5
                || questions.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Un quiz doit avoir 5 questions valides");
        }
        this.questions = Collections.unmodifiableList(new ArrayList<>(questions));
        this.indexCourant = 0;
        this.score = 0;
    }

    public boolean estTermine() {
        return indexCourant >= questions.size();
    }

    public boolean repondre(int indexChoisi) {

        if (estTermine()) {
            throw new IllegalStateException("Quiz terminé");
        }

        if (indexChoisi < 0 || indexChoisi > 3) {
            throw new IllegalArgumentException("Index invalide");
        }

        boolean correcte = questions.get(indexCourant).estCorrecte(indexChoisi);

        if (correcte) {
            score++;
        }

        indexCourant++;

        return correcte;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public int getIndexCourant() {
        return indexCourant;
    }

    public int getScore() {
        return score;
    }
}
