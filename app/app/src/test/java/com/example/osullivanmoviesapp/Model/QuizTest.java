package com.example.osullivanmoviesapp.Model;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class QuizTest {

    private static final List<String> CHOIX = List.of("A", "B", "C", "D");

    private static final List<Question> QUESTIONS =
            List.of(
                    new Question("Question 1", CHOIX, 0),
                    new Question("Question 2", CHOIX, 1),
                    new Question("Question 3", CHOIX, 2),
                    new Question("Question 4", CHOIX, 3),
                    new Question("Question 5", CHOIX, 0));

    private Quiz quiz;

    @Before
    public void setUp() {
        quiz = new Quiz(new ArrayList<>(QUESTIONS));
    }

    @Test
    public void initialiseCorrectementQuiz() {
        assertEquals(QUESTIONS, quiz.getQuestions());
        assertEquals(0, quiz.getIndexCourant());
        assertEquals(0, quiz.getScore());
        assertFalse(quiz.estTermine());
    }

    @Test
    public void refuseListeQuestionsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Quiz(null));
    }

    @Test
    public void refuseMoinsDeCinqQuestions() {
        List<Question> questions =
                List.of(
                        new Question("Question 1", CHOIX, 0),
                        new Question("Question 2", CHOIX, 1),
                        new Question("Question 3", CHOIX, 2),
                        new Question("Question 4", CHOIX, 3));
        assertThrows(IllegalArgumentException.class, () -> new Quiz(questions));
    }

    @Test
    public void refusePlusDeCinqQuestions() {
        List<Question> questions =
                List.of(
                        new Question("Question 1", CHOIX, 0),
                        new Question("Question 2", CHOIX, 1),
                        new Question("Question 3", CHOIX, 2),
                        new Question("Question 4", CHOIX, 3),
                        new Question("Question 5", CHOIX, 2),
                        new Question("Question 6", CHOIX, 1));
        assertThrows(IllegalArgumentException.class, () -> new Quiz(questions));
    }

    @Test
    public void refuseListeContenantQuestionNull() {
        List<Question> questions = new ArrayList<>(QUESTIONS);
        questions.set(2, null);
        assertThrows(IllegalArgumentException.class, () -> new Quiz(questions));
    }

    @Test
    public void incrementeScoreSiBonneReponse() {
        int indexBonneReponseQ1 = 0;
        boolean resultat = quiz.repondre(indexBonneReponseQ1);

        assertTrue(resultat);
        assertEquals(1, quiz.getScore());
    }

    @Test
    public void conserveScoreSiMauvaiseReponse() {
        int indexBonneReponseQ1 = 0;
        boolean resultat = quiz.repondre(indexBonneReponseQ1);
        assertTrue(resultat);
        assertEquals(1, quiz.getScore());
        assertEquals(1, quiz.getIndexCourant());

        int indexMauvaiseReponseQ2 = 2;
        boolean resultat2 = quiz.repondre(indexMauvaiseReponseQ2);
        assertFalse(resultat2);

        assertEquals(1, quiz.getScore());
        assertEquals(2, quiz.getIndexCourant());
    }

    @Test
    public void avanceIndexApresReponse() {
        int indexReponseQ1 = 0;
        quiz.repondre(indexReponseQ1);
        assertEquals(1, quiz.getIndexCourant());
    }

    @Test
    public void refuseIndexReponseNegatif() {
        int invalidIndex = -1;
        assertThrows(IllegalArgumentException.class, () -> quiz.repondre(invalidIndex));
        assertEquals(0, quiz.getScore());
        assertEquals(0, quiz.getIndexCourant());
    }

    @Test
    public void refuseIndexReponseSuperieurATrois() {
        int invalidIndex = 4;
        assertThrows(IllegalArgumentException.class, () -> quiz.repondre(invalidIndex));
        assertEquals(0, quiz.getScore());
        assertEquals(0, quiz.getIndexCourant());
    }

    @Test
    public void calculeScoreApresPlusieursReponses() {
        List<Integer> bonneReponses = List.of(0, 1, 2, 3, 0);
        for (int reponse : bonneReponses) {
            quiz.repondre(reponse);
        }
        assertEquals(5, quiz.getScore());
    }

    @Test
    public void termineQuizApresCinqReponses() {
        List<Integer> bonneReponses = List.of(0, 1, 2, 3, 0);
        for (int reponse : bonneReponses) {
            quiz.repondre(reponse);
        }
        assertTrue(quiz.estTermine());
    }

    @Test
    public void refuseReponseApresFinQuiz() {
        List<Integer> bonneReponses = List.of(0, 1, 2, 3, 0);
        for (int reponse : bonneReponses) {
            quiz.repondre(reponse);
        }
        assertEquals(5, quiz.getIndexCourant());

        assertThrows(IllegalStateException.class, () -> quiz.repondre(bonneReponses.get(0)));
        assertEquals(5, quiz.getIndexCourant());
        assertEquals(5, quiz.getScore());
        assertTrue(quiz.estTermine());
    }

    @Test
    public void empecheModificationDesQuestions() {
        Question newQuestion = new Question("Nouvelle Question", CHOIX, 0);

        assertThrows(
                UnsupportedOperationException.class, () -> quiz.getQuestions().set(0, newQuestion));
    }

    @Test
    public void protegeQuestionsContreModificationExterne() {
        // Arrange
        List<Question> questionsModifiables = new ArrayList<>(QUESTIONS);

        Quiz nouveauQuiz = new Quiz(questionsModifiables);

        // Act
        questionsModifiables.add(new Question("Nouvelle Question", CHOIX, 0));

        // Assert
        assertEquals(QUESTIONS, nouveauQuiz.getQuestions());
    }
}
