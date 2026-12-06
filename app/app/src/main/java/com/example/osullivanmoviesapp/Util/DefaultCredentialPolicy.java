package com.example.osullivanmoviesapp.Util;

import java.util.regex.Pattern;

public class DefaultCredentialPolicy {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Z][A-Za-z0-9.-]{3,19}$");

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&]).{8,}$");

    public static boolean hasMinimumLength(String password) {
        return password != null && password.matches(".{8,}");
    }

    public static boolean hasLetter(String password) {
        return password != null && password.matches(".*[A-Za-z].*");
    }

    public static boolean hasDigit(String password) {
        return password != null && password.matches(".*\\d.*");
    }

    public static boolean hasSpecialCharacter(String password) {
        return password != null && password.matches(".*[@$!%*#?&].*");
    }

    public static boolean isUserNameAllowed(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    public static boolean isPasswordStrong(String password) {
        return hasMinimumLength(password)
                && hasLetter(password)
                && hasDigit(password)
                && hasSpecialCharacter(password);
    }
}
