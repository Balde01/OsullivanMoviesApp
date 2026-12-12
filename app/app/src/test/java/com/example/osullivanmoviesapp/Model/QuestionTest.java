package com.example.osullivanmoviesapp.Model;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class QuestionTest {

    private static final String ENONCE = "Qui a réalisé Titanic ?";

    private static final List<String> CHOIX =
            List.of("Steven Spielberg", "James Cameron", "Christopher Nolan", "Ridley Scott");

    private static final int INDEX_BONNE_REPONSE = 1;

    private Question question;

    @Before
    public void setUp() {
        question = new Question(ENONCE, new ArrayList<>(CHOIX), INDEX_BONNE_REPONSE);
    }

    @Test
    public void accepteQuestionValide() {
        assertEquals(ENONCE, question.enonce());
        assertEquals(CHOIX, question.choix());
        assertEquals(INDEX_BONNE_REPONSE, question.indexBonneReponse());
    }

    @Test
    public void refuseChoixNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Question(ENONCE, null, INDEX_BONNE_REPONSE));
    }

    @Test
    public void refuseMoinsDeQuatreChoix() {
        List<String> invalideChoix =
                List.of("Steven Spielberg", "James Cameron", "Christopher Nolan");
        assertThrows(
                IllegalArgumentException.class,
                () -> new Question(ENONCE, invalideChoix, INDEX_BONNE_REPONSE));
    }

    @Test
    public void refusePlusDeQuatreChoix() {
        List<String> invalideChoix =
                List.of(
                        "Steven Spielberg",
                        "James Cameron",
                        "Christopher Nolan",
                        "Ridley Scott",
                        "Balde");
        assertThrows(
                IllegalArgumentException.class,
                () -> new Question(ENONCE, invalideChoix, INDEX_BONNE_REPONSE));
    }

    @Test
    public void refuseIndexBonneReponseNegatif() {
        int invalideIndexReponse = -1;
        assertThrows(
                IllegalArgumentException.class,
                () -> new Question(ENONCE, CHOIX, invalideIndexReponse));
    }

    @Test
    public void refuseIndexBonneReponseSuperieurATrois() {
        int invalideIndexReponse = 4;
        assertThrows(
                IllegalArgumentException.class,
                () -> new Question(ENONCE, CHOIX, invalideIndexReponse));
    }

    @Test
    public void accepteBonneReponse() {
        int bonIndexReponse = 1;
        assertTrue(question.estCorrecte(bonIndexReponse));
    }

    @Test
    public void refuseMauvaiseReponse() {
        int mauvaisIndexReponse = 2;
        assertFalse(question.estCorrecte(mauvaisIndexReponse));
    }

    @Test
    public void empecheModificationDesChoix() {
        assertThrows(
                UnsupportedOperationException.class, () -> question.choix().add("Nouveau choix"));
    }

    @Test
    public void protegeChoixContreModificationExterne() {
        // Arrange
        List<String> choixModifiables = new ArrayList<>(CHOIX);

        Question nouvelleQuestion = new Question(ENONCE, choixModifiables, INDEX_BONNE_REPONSE);

        // Act
        int indexModifie = 0;
        choixModifiables.set(indexModifie, "Nouvelle réponse");

        // Assert
        assertEquals(CHOIX, nouvelleQuestion.choix());
    }
}
