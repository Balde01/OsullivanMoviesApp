package com.example.osullivanmoviesapp.Util;

import org.mindrot.jbcrypt.BCrypt;

public class BcryptPasswordHasher {

    public static String hash(String rawPassword) {
        rawPassword = BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
        return rawPassword;
    }

    public static boolean matches(String rawPassword, String hashedPassword) {
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }
}
