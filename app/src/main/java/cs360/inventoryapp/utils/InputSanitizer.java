/*
 * FILE: InputSanitizer.java
 *
 * PURPOSE: This file implements the InputSanitizer class, which is responsible for
 * sanitizing user input.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/03/2026
 * LAST REVISED: 12/03/2026
 *
 * RESPONSIBILITIES:
 * - Sanitize user input.
 */

package cs360.inventoryapp.utils;

public class InputSanitizer {
    private InputSanitizer() {}

    // This application does not require extensive input sanitization
    // as the Room database utilizes parameterized queries to prevent SQL injection.
    // Therefore, at this point in time, the only applicable santization is
    // normalization.
    public static String sanitize(String input) {
        if (input == null) {
            return "";
        }
        return input.trim();
    }
}
