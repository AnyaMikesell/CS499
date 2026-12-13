/*
 * FILE: InputValidator.java
 *
 * PURPOSE: This file implements the InputValidator class, which is responsible
 * for validating user input.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/03/2026
 * LAST REVISED: 12/12/2026
 *
 * RESPONSIBILITIES:
 * - Validate user input.
 * - Define what constitutes valid input based on business rules.
 */

package cs360.inventoryapp.utils;

import cs360.inventoryapp.common.AuthResult;

public class InputValidator {
    private InputValidator() {}

    public static boolean isValidTitle(String title) {
        // Allow only alphanumeric characters, spaces, periods, commas, hyphens, and hashtags
        return title != null && !title.isEmpty() && title.matches("^[a-zA-Z0-9\\s\\-#.,]+$");
    }

    public static boolean isValidSku(String sku) {
        // Allow only alphanumeric uni-code characters
        return sku == null || sku.matches("^[\\p{L}0-9]+$");
    }

    public static boolean isValidDescription(String description) {
        // Allow uni-code characters, digits, spaces, periods, commas, hyphens, and hashtags
        return description != null && !description.isEmpty() && description.matches("^[\\p{L}0-9\\s\\-#.,]+$");
    }

    public static boolean isValidLocation(String location) {
        return location != null && !location.isBlank();
    }

    public static boolean isValidQuantity(int quantity) {
        return quantity >= 0 && quantity <= 10000;
    }

    public static boolean isValidEmployeeId(String employeeId) {
        // Allow only alphanumeric characters
        return employeeId != null && !employeeId.isEmpty() && employeeId.matches("^[a-zA-Z0-9]+$");
    }

    public static boolean isValidEmployeeName(String employeeName) {
        // Allow uni-code characters, spaces, periods, commas, hyphens, and apostrophes
        // Require at least one space between words (ensures only full names are accepted)
        return employeeName != null && employeeName.matches("^[\\p{L}\\-.,']+(?:\\s+[\\p{L}\\-.,']+)+$");
    }

    public static AuthResult validatePassword(String password) {
        // Verify that password is neither null nor empty
        if (password == null || password.isEmpty()) {
            return AuthResult.failure("Password cannot be empty");
        }
        // Password must be at least 8 characters long
        if (password.length() < 8) {
            return AuthResult.failure("Password must be at least 8 characters long");
        }
        // Password must not exceed 85 characters
        if (password.length() > 85) {
            return AuthResult.failure("Password must not exceed 85 characters");
        }
        // Password must contain at least one uppercase letter
        if (!password.matches(".*[A-Z].*")) {
            return AuthResult.failure("Password must contain at least one uppercase letter");
        }
        // Password must contain at least one lowercase letter
        if (!password.matches(".*[a-z].*")) {
            return AuthResult.failure("Password must contain at least one lowercase letter");
        }
        // Password must contain at least one digit
        if (!password.matches(".*\\d.*")) {
            return AuthResult.failure("Password must contain at least one digit");
        }
        // Password must contain at least one special character
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            return AuthResult.failure("Password must contain at least one special character");
        }
        return AuthResult.success(null);
    }
}
