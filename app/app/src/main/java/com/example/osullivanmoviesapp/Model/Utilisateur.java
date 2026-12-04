package com.example.osullivanmoviesapp.Model;

import java.util.Objects;

public class Utilisateur {
    private Integer id;
    private final String nomUtilisateur;
    private final String motDePasseHash;

    public Utilisateur(String nomUtilisateur, String motDePasseHash) {
        this.nomUtilisateur = Objects.requireNonNull(nomUtilisateur);
        this.motDePasseHash = Objects.requireNonNull(motDePasseHash);
    }

    public Integer getId() {
        return id;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public void setId(int id) {
        if (this.id != null)
            throw new IllegalStateException("L'utilisateur a déjà un ID");
        if (id<=0)
            throw new IllegalArgumentException("ID invalide");
        this.id = id;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }


}
