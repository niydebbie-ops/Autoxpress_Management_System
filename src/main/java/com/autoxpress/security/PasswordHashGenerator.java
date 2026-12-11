
package com.autoxpress.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Scanner;

public class PasswordHashGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter your new AutoXpress admin password: ");
        String password = scanner.nextLine();

        String hashedPassword = encoder.encode(password);

        System.out.println("\nYour BCrypt password hash is:");
        System.out.println(hashedPassword);

        scanner.close();
    }
}
