package server.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class InputValidator {

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidContact(String contact) {
        if (isBlank(contact)) return false;
        String c = contact.trim();
        if (!c.matches("\\d+")) return false;
        return c.length() >= 9 && c.length() <= 10;
    }

    public static LocalDate parseDate(String text) {
        if (isBlank(text)) return null;
        try {
            return LocalDate.parse(text.trim()); // YYYY-MM-DD
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}