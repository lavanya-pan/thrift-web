package thrift;

import java.math.BigDecimal;

/**
 * INPUT VALIDATION. Used by every page that has a form.
 * Each method returns an error message in plain English, or null when the value is fine.
 * The database has its own rules too (CHECK, NOT NULL, UNIQUE), so there are two layers:
 * these checks give a clear message first, and MySQL still protects the data if one is missed.
 *
 * Example:  String error = Check.firstError(Check.name(r.get("name"), "Name"), Check.phone(r.get("phone")));
 *           if (error != null) { r.redirectErr("/buyers", error); return; }
 */
public class Check {

    /** A person's or a city's name: letters, spaces, dots, hyphens, apostrophes. */
    public static String name(String v, String label) {
        if (v == null || v.isBlank()) {
            return label + " cannot be empty.";
        }
        if (v.length() > 60) {
            return label + " is too long (60 characters at most).";
        }
        if (!v.matches("[\\p{L} .'-]+")) {
            return label + " can contain only letters and spaces.";
        }
        return null;
    }

    /** Text such as an item title: not empty, not longer than max. */
    public static String text(String v, String label, int max) {
        if (v == null || v.isBlank()) {
            return label + " cannot be empty.";
        }
        if (v.length() > max) {
            return label + " is too long (" + max + " characters at most).";
        }
        return null;
    }

    public static String email(String v) {
        if (v == null || v.isBlank()) {
            return "Email cannot be empty.";
        }
        if (v.length() > 80) {
            return "Email is too long (80 characters at most).";
        }
        if (!v.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return "Enter a valid email, like name@example.com.";
        }
        return null;
    }

    /** Exactly 10 digits. */
    public static String phone(String v) {
        if (v == null || !v.matches("\\d{10}")) {
            return "Phone must be exactly 10 digits (numbers only).";
        }
        return null;
    }

    /** A price: a number above 0, at most 2 decimals, below 10 lakh (the column is NUMERIC(8,2)). */
    public static String price(BigDecimal p) {
        if (p == null) {
            return "Enter a valid number for the price.";
        }
        if (p.signum() <= 0) {
            return "Price must be more than 0.";
        }
        if (p.scale() > 2) {
            return "Price can have at most 2 decimal places.";
        }
        if (p.compareTo(new BigDecimal("999999.99")) > 0) {
            return "Price is too large.";
        }
        return null;
    }

    /** The value must be one of the allowed words (for dropdowns and radio buttons). */
    public static String oneOf(String v, String label, String... allowed) {
        for (String a : allowed) {
            if (a.equals(v)) {
                return null;
            }
        }
        return "Choose a valid " + label + ".";
    }

    /** The first message that is not null, or null if everything is fine. */
    public static String firstError(String... errors) {
        for (String e : errors) {
            if (e != null) {
                return e;
            }
        }
        return null;
    }
}
