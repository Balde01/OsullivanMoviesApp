package com.example.osullivanmoviesapp.Service;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.example.osullivanmoviesapp.Database.UtilisateurRepository;
import com.example.osullivanmoviesapp.Model.Utilisateur;
import com.example.osullivanmoviesapp.Util.AuthenticationException;
import com.example.osullivanmoviesapp.Util.BcryptPasswordHasher;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

public class AuthServiceTest {

    private UtilisateurRepository utilisateurRepository;
    private AuthService authService;

    private static final String USERNAME = "Cinema01";

    private static final String INVALID_USERNAME = "cinema 1";
    private static final String PASSWORD = "Cinema@123";

    private static final String INVALID_PASSWORD = "cinema1>";
    private static final String WRONG_PASSWORD = "Cinema@456";

    @Before
    public void setUp() {
        utilisateurRepository = mock(UtilisateurRepository.class);
        authService = new AuthService(utilisateurRepository);
    }

    @Test
    public void refuseInscriptionUsernameNull() {
        assertThrows(IllegalArgumentException.class, () -> authService.inscrire(null, PASSWORD));
        verifyNoInteractions(utilisateurRepository);
    }

    @Test
    public void refuseInscriptionPasswordNull() {
        assertThrows(IllegalArgumentException.class, () -> authService.inscrire(USERNAME, null));
        verifyNoInteractions(utilisateurRepository);
    }

    @Test
    public void refuseInscriptionUsernameInvalide() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.inscrire(INVALID_USERNAME, PASSWORD));
        verifyNoInteractions(utilisateurRepository);
    }

    @Test
    public void refuseInscriptionPasswordFaible() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.inscrire(USERNAME, INVALID_PASSWORD));
        verifyNoInteractions(utilisateurRepository);
    }

    @Test
    public void refuseInscriptionUtilisateurExistant() {
        String hashedPassword = BcryptPasswordHasher.hash(PASSWORD);
        when(utilisateurRepository.rechercherParNomUtilisateur(USERNAME))
                .thenReturn((new Utilisateur(USERNAME, hashedPassword)));

        assertThrows(AuthenticationException.class, () -> authService.inscrire(USERNAME, PASSWORD));
        verify(utilisateurRepository, never()).enregistrer(any());
    }

    @Test
    public void accepteInscriptionUtilisateurValide() {
        when(utilisateurRepository.enregistrer(any(Utilisateur.class))).thenReturn(1L);

        long result = authService.inscrire(USERNAME, PASSWORD);

        assertEquals(1L, result);

        InOrder order = inOrder(utilisateurRepository);

        ArgumentCaptor<Utilisateur> captor = ArgumentCaptor.forClass(Utilisateur.class);

        order.verify(utilisateurRepository).rechercherParNomUtilisateur(USERNAME);

        order.verify(utilisateurRepository).enregistrer(captor.capture());

        Utilisateur utilisateur = captor.getValue();

        assertEquals(USERNAME, utilisateur.getNomUtilisateur());

        assertTrue(BcryptPasswordHasher.matches(PASSWORD, utilisateur.getMotDePasseHash()));

        assertNotEquals(PASSWORD, utilisateur.getMotDePasseHash());
    }

    @Test
    public void accepteConnexionIdentifiantsCorrects() {
        String hashedPassword = BcryptPasswordHasher.hash(PASSWORD);
        Utilisateur utilisateur = new Utilisateur(USERNAME, hashedPassword);
        when(utilisateurRepository.rechercherParNomUtilisateur(USERNAME)).thenReturn(utilisateur);
        String resultUsername = authService.connecter(USERNAME, PASSWORD);
        assertNotNull(resultUsername);
        assertEquals(USERNAME, resultUsername);

        verify(utilisateurRepository).rechercherParNomUtilisateur(USERNAME);
    }

    @Test
    public void refuseConnexionUtilisateurInexistant() {
        assertThrows(
                AuthenticationException.class,
                () -> authService.connecter(USERNAME, WRONG_PASSWORD));
        verify(utilisateurRepository).rechercherParNomUtilisateur(USERNAME);
    }

    @Test
    public void refuseConnexionMotDePasseIncorrect() {
        String hashedPassword = BcryptPasswordHasher.hash(PASSWORD);
        Utilisateur utilisateur = new Utilisateur(USERNAME, hashedPassword);
        when(utilisateurRepository.rechercherParNomUtilisateur(USERNAME)).thenReturn(utilisateur);
        assertThrows(
                AuthenticationException.class,
                () -> authService.connecter(USERNAME, WRONG_PASSWORD));
    }

    @Test
    public void refuseConnexionUsernameNull() {
        assertThrows(IllegalArgumentException.class, () -> authService.connecter(null, PASSWORD));

        verifyNoInteractions(utilisateurRepository);
    }

    @Test
    public void refuseConnexionPasswordNull() {
        assertThrows(IllegalArgumentException.class, () -> authService.connecter(USERNAME, null));

        verifyNoInteractions(utilisateurRepository);
    }
}
