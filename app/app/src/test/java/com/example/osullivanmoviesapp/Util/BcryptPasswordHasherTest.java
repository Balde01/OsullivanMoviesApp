package com.example.osullivanmoviesapp.Util;

import static org.junit.Assert.*;

import org.junit.Test;

public class BcryptPasswordHasherTest {

    private static final String PASSWORD = "Cinema@123";
    private static final String WRONG_PASSWORD = "Cinema@456";

    @Test
    public void genereHashNonNull() {
        String hashedPassword = BcryptPasswordHasher.hash(PASSWORD);
        assertNotNull(hashedPassword);
    }

    @Test
    public void genereHashDifferentDuMotDePasse() {
        String hashedPassword = BcryptPasswordHasher.hash(PASSWORD);
        assertNotEquals(PASSWORD, hashedPassword);
    }

    @Test
    public void accepteMotDePasseCorrect() {
        String hashedPassword = BcryptPasswordHasher.hash(PASSWORD);
        assertTrue(BcryptPasswordHasher.matches(PASSWORD, hashedPassword));
    }

    @Test
    public void refuseMotDePasseIncorrect() {
        String hashedPassword = BcryptPasswordHasher.hash(PASSWORD);
        assertFalse(BcryptPasswordHasher.matches(WRONG_PASSWORD, hashedPassword));
    }

    @Test
    public void genereDeuxHashesDifferents() {
        String hashedPassword = BcryptPasswordHasher.hash(PASSWORD);
        String hashedPassword2 = BcryptPasswordHasher.hash(PASSWORD);
        assertNotEquals(hashedPassword, hashedPassword2);
    }

    @Test
    public void accepteMemeMotDePassePourDeuxHashesDifferents() {
        String hashedPassword = BcryptPasswordHasher.hash(PASSWORD);
        String hashedPassword2 = BcryptPasswordHasher.hash(PASSWORD);
        assertTrue(BcryptPasswordHasher.matches(PASSWORD, hashedPassword));
        assertTrue(BcryptPasswordHasher.matches(PASSWORD, hashedPassword2));
    }
}
