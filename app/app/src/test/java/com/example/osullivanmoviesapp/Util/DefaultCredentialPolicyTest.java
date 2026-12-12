package com.example.osullivanmoviesapp.Util;

import static org.junit.Assert.*;

import org.junit.Test;

public class DefaultCredentialPolicyTest {

    @Test
    public void accepteMotDePasseFort() {
        assertTrue(DefaultCredentialPolicy.isPasswordStrong("Cinema@123"));
    }

    @Test
    public void refuseMotDePasseTropCourt() {
        assertFalse(DefaultCredentialPolicy.isPasswordStrong("Ab@1234"));
    }

    @Test
    public void accepteMotDePasseLongueurMinimale() {
        assertTrue(DefaultCredentialPolicy.isPasswordStrong("Ab@12345"));
    }

    @Test
    public void refuseMotDePasseSansChiffre() {
        assertFalse(DefaultCredentialPolicy.isPasswordStrong("Cinema@abc"));
    }

    @Test
    public void refuseMotDePasseSansCaractereSpecial() {
        assertFalse(DefaultCredentialPolicy.isPasswordStrong("Cinema123"));
    }

    @Test
    public void refuseMotDePasseSansLettre() {
        assertFalse(DefaultCredentialPolicy.isPasswordStrong("12345678@"));
    }

    @Test
    public void refuseMotDePasseNull() {
        assertFalse(DefaultCredentialPolicy.isPasswordStrong(null));
    }

    @Test
    public void accepteUsernameValide() {
        assertTrue(DefaultCredentialPolicy.isUserNameAllowed("Cinema01"));
    }

    @Test
    public void refuseUsernameCommencantParMinuscule() {
        assertFalse(DefaultCredentialPolicy.isUserNameAllowed("cinema01"));
    }

    @Test
    public void refuseUsernameCommencantParChiffre() {
        assertFalse(DefaultCredentialPolicy.isUserNameAllowed("1cinema01"));
    }

    @Test
    public void refuseUsernameTropCourt() {
        assertFalse(DefaultCredentialPolicy.isUserNameAllowed("Abc"));
    }

    @Test
    public void refuseUsernameTropLong() {
        assertFalse(DefaultCredentialPolicy.isUserNameAllowed("Abcdefghijklmnopqrstu"));
    }

    @Test
    public void accepteUsernameLongueurMinimale() {
        assertTrue(DefaultCredentialPolicy.isUserNameAllowed("Abcd"));
    }

    @Test
    public void accepteUsernameLongueurMaximale() {
        assertTrue(DefaultCredentialPolicy.isUserNameAllowed("Abcdefghijklmnopqrst"));
    }

    @Test
    public void refuseUsernameAvecEspace() {
        assertFalse(DefaultCredentialPolicy.isUserNameAllowed("Abc "));
    }

    @Test
    public void accepteUsernameAvecPoint() {
        assertTrue(DefaultCredentialPolicy.isUserNameAllowed("Cinema01."));
    }

    @Test
    public void accepteUsernameAvecTiret() {
        assertTrue(DefaultCredentialPolicy.isUserNameAllowed("Cinema01-"));
    }

    @Test
    public void refuseUsernameAvecCaractereNonAutorise() {
        assertFalse(DefaultCredentialPolicy.isUserNameAllowed("Cinema01>"));
    }

    @Test
    public void refuseUsernameNull() {
        assertFalse(DefaultCredentialPolicy.isUserNameAllowed(null));
    }
}
