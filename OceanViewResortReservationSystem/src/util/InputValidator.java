package util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class InputValidator {

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidContact(String contact) {
        if (isBlank(contact)) return false;
        String c = contact.trim();

        // Allow Sri Lanka style: 9-10 digits (simple rule)
        if (!c.matches("\\d+")) return false;
        return c.length() >= 9 && c.length() <= 10;
    }

    public static LocalDate parseDate(String text) {
        if (isBlank(text)) return null;
        try {
            return LocalDate.parse(text.trim()); // expects YYYY-MM-DD
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}