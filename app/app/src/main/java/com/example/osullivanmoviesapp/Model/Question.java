package com.example.osullivanmoviesapp.Model;

import java.util.List;

import java.util.ArrayList;

import java.util.Collections;

public record Question(
        String enonce,
        List<String> choix,
        int indexBonneReponse
) {

    public Question {
        if (choix == null || choix.size() != 4) {
            throw new IllegalArgumentException(
                    "Une question doit avoir 4 choix"
            );
        }

        if (indexBonneReponse < 0 || indexBonneReponse > 3) {
            throw new IllegalArgumentException(
                    "L'index doit être compris entre 0 et 3"
            );
        }
        choix = Collections.unmodifiableList(new ArrayList<>(choix));
    }

    public boolean estCorrecte(int index) {
        return index == indexBonneReponse;
    }

}
