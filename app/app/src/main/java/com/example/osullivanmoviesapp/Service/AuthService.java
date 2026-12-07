package com.example.osullivanmoviesapp.Service;

import com.example.osullivanmoviesapp.Database.UtilisateurRepository;
import com.example.osullivanmoviesapp.Model.Utilisateur;
import com.example.osullivanmoviesapp.Util.AuthenticationException;
import com.example.osullivanmoviesapp.Util.BcryptPasswordHasher;
import com.example.osullivanmoviesapp.Util.DefaultCredentialPolicy;
import java.util.Objects;

public class AuthService {
    private final UtilisateurRepository utilisateurRepository;

    public AuthService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = Objects.requireNonNull(utilisateurRepository);
    }

    public long inscrire(String nomUtilisateur, String motDePasse) {
        if (nomUtilisateur == null || motDePasse == null)
            throw new IllegalArgumentException(
                    "Le nom d'utilisateur et le mot de passe doivent avoir une valeur non null");
        if (!DefaultCredentialPolicy.isUserNameAllowed(nomUtilisateur))
            throw new IllegalArgumentException("Nom d'utilisateur faible");

        if (!DefaultCredentialPolicy.isPasswordStrong(motDePasse))
            throw new IllegalArgumentException("Mot de passe faible");

        Utilisateur estExistantUtilisateur =
                utilisateurRepository.rechercherParNomUtilisateur(nomUtilisateur);
        if (estExistantUtilisateur != null)
            throw new AuthenticationException("Nom d'utilisateur existant");
        String motDePasseHash = BcryptPasswordHasher.hash(motDePasse);
        Utilisateur utilisateur = new Utilisateur(nomUtilisateur, motDePasseHash);

        return utilisateurRepository.enregistrer(utilisateur);
    }

    public String connecter(String nomUtilisateur, String motDePasse) {
        if (nomUtilisateur == null || motDePasse == null)
            throw new IllegalArgumentException(
                    "Le nom d'utilisateur et le mot de passe doivent avoir une valeur non null");
        Utilisateur utilisateur = utilisateurRepository.rechercherParNomUtilisateur(nomUtilisateur);
        if (utilisateur == null)
            throw new AuthenticationException("Nom d'utilisateur ou mot de passe incorrect");

        boolean isPasswordCorrect =
                BcryptPasswordHasher.matches(motDePasse, utilisateur.getMotDePasseHash());
        if (!isPasswordCorrect)
            throw new AuthenticationException("Nom d'utilisateur ou mot de passe incorrect");

        return utilisateur.getNomUtilisateur();
    }
}
