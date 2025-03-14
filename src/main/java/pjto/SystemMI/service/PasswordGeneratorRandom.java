package pjto.SystemMI.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
@Service
public class PasswordGeneratorRandom {
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String ALL_CHARS = LOWERCASE + UPPERCASE + DIGITS;
    private static final SecureRandom random = new SecureRandom();

    public static String generatePassword() {

        int length = 12;

        StringBuilder password = new StringBuilder();

        // Ensure at least one of each required character type
        password.append(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        password.append(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        password.append(DIGITS.charAt(random.nextInt(DIGITS.length())));

        // Fill the rest of the password with random choices
        for (int i = 3; i < length; i++) {
            password.append(ALL_CHARS.charAt(random.nextInt(ALL_CHARS.length())));
        }

        // Shuffle password to avoid predictable patterns
        return shuffleString(password.toString());
    }

    private static String shuffleString(String input) {
        char[] characters = input.toCharArray();
        for (int i = characters.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = characters[i];
            characters[i] = characters[j];
            characters[j] = temp;
        }
        return new String(characters);
    }

        public String generateUsername (String fullName){
            String[] nameParts = fullName.trim().split(" ");
            if (nameParts.length < 2) {
                throw new IllegalArgumentException("Full name must have at least first and last name.");
            }

            String lastName = nameParts[nameParts.length - 1];
            String firstName = nameParts[0];

            StringBuilder initials = new StringBuilder();
            for (int i = 1; i < nameParts.length - 1; i++) {
                initials.append(Character.toUpperCase(nameParts[i].charAt(0)));
            }

            String baseUsername = lastName + initials + Character.toUpperCase(firstName.charAt(0));
            String username = baseUsername;
            int number = 0;


            return username;


        }
    }
