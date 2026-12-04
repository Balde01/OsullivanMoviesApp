package com.example.osullivanmoviesapp.Model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Quiz {
    private final List<Question>questions;
    private int indexCourant;
    private int score;

    public Quiz(List<Question> questions) {
        if (questions == null || questions.size() != 5 || questions.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException(
                    "Un quiz doit avoir 5 questions valides"
            );
        }
        this.questions = Collections.unmodifiableList(
                new ArrayList<>(questions)
        );
        this.indexCourant = 0;
        this.score = 0;
    }

    public boolean estTermine(){
        return indexCourant >= questions.size();
    }
    public void repondre(int indexChoisi){
        if (indexCourant >= questions.size()) {
            return;
        }
        if (indexChoisi < 0 || indexChoisi > 3) {
            throw new IllegalArgumentException(
                    "L'index doit être compris entre 0 et 3"
            );
        }
        if (questions.get(indexCourant).estCorrecte(indexChoisi))
            score +=1;
        indexCourant += 1;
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
