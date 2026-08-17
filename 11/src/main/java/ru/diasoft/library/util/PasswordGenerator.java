package ru.diasoft.library.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String[] passwords = {"admin123", "librarian123", "editor123", "viewer123"};

        for (String password : passwords) {
            String encoded = encoder.encode(password);
            System.out.println("Password: " + password);
            System.out.println("Encoded: " + encoded);
            System.out.println("Verify: " + encoder.matches(password, encoded));
            System.out.println();
        }
    }
}