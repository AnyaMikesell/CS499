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
 * LAST REVISED: 12/03/2026
 *
 * RESPONSIBILITIES:
 * - Validate user input.
 * - Define what constitutes valid input based on business rules.
 */

package cs360.inventoryapp.utils;

public class InputValidator {
    private InputValidator() {}

    public static boolean isValidTitle(String title) {
        // Allow only alphanumeric characters, spaces, periods, commas, hyphens, and hashtags
        return title != null && title.matches("^[a-zA-Z0-9\\s\\-#.,]+$");
    }

    public static boolean isValidSku(String sku) {
        // Allow only alphanumeric uni-code characters
        return sku == null || sku.matches("^[\\p{L}0-9]+$");
    }

    public static boolean isValidDescription(String description) {
        // Allow uni-code characters, digits, spaces, periods, commas, hyphens, and hashtags
        return description != null && description.matches("^[\\p{L}0-9\\s\\-#.,]+$");
    }

    public static boolean isValidLocation(String location) {
        return location != null && !location.isBlank();
    }

    public static boolean isValidQuantity(int quantity) {
        return quantity >= 0;
    }

    public static boolean isValidEmployeeId(String employeeId) {
        // Allow only alphanumeric characters
        return employeeId != null && employeeId.matches("^[a-zA-Z0-9]+$");
    }

    public static boolean isValidEmployeeName(String employeeName) {
        // Allow uni-code characters, spaces, periods, commas, hyphens, and apostrophes
        return employeeName != null && employeeName.matches("^[\\p{L}\\s\\-.,']+$");
    }
}
