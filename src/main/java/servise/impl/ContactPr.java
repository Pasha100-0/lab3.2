package servise.impl;

import exception.InvalidEmailException;

public final class ContactPr {
    private ContactPr() {
    }

    public static void validateEmail(String email) {
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$")) {
            throw new InvalidEmailException("Некорректный email: " + email);
        }
    }
    public static void validatePhone(String phone) {
        if (phone == null || !phone.matches("^(\\+7|8)\\d{10}$")) {
            throw new InvalidEmailException("Некорректный телефон: " + phone);
        }
    }
    public static boolean valEmail(String email) {
        try {
            validateEmail(email);
            return true;
        } catch (InvalidEmailException exception) {
            return false;
        }
    }

    public static boolean valPhone(String phone) {
        return phone != null && phone.matches("^(\\+7|8)\\d{10}$");
    }

    public static String normalizePhone(String phone) {
        return phone == null ? null : phone.replaceAll("[\\s\\-()]", "");
    }
}
