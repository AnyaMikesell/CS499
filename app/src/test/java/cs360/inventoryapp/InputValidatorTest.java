/*
 * FILE: InputValidatorTest.java
 *
 * PURPOSE: This file implements the InputValidatorTest class, which is responsible
 * for testing the functionality of the InputValidator class.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/11/2026
 * LAST REVISED: 12/12/2026
 *
 * RESPONSIBILITIES:
 * - Test the functionality of the input validation mechanisms.
 */

package cs360.inventoryapp;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import cs360.inventoryapp.utils.InputValidator;

@RunWith(JUnit4.class)
public class InputValidatorTest {

    // Verify that valid employee IDs are accepted
    @Test
    public void testValidEmployeeId() {
        // Only alphanumeric characters are accepted
        assertTrue(InputValidator.isValidEmployeeId("abc123"));
        assertTrue(InputValidator.isValidEmployeeId("123AbCd458"));
    }

    // Verify that invalid employee IDs are not accepted
    @Test
    public void testInvalidEmployeeId() {
        // Test against wide variety of invalid characters
        // Only alphanumeric characters are accepted
        assertFalse(InputValidator.isValidEmployeeId("abc@123"));
        assertFalse(InputValidator.isValidEmployeeId("abc123!"));
        assertFalse(InputValidator.isValidEmployeeId("abc123 456"));
        assertFalse(InputValidator.isValidEmployeeId("abc123,"));
        assertFalse(InputValidator.isValidEmployeeId("abc123."));
        assertFalse(InputValidator.isValidEmployeeId("abc123-"));
        assertFalse(InputValidator.isValidEmployeeId("abc123/"));
        assertFalse(InputValidator.isValidEmployeeId("abc123:"));
        assertFalse(InputValidator.isValidEmployeeId("abc123?"));
        assertFalse(InputValidator.isValidEmployeeId("abc123<"));
        assertFalse(InputValidator.isValidEmployeeId("abc123>"));
        assertFalse(InputValidator.isValidEmployeeId("abc123|"));
        assertFalse(InputValidator.isValidEmployeeId("abc123*"));
        assertFalse(InputValidator.isValidEmployeeId(""));
        assertFalse(InputValidator.isValidEmployeeId(" "));
        assertFalse(InputValidator.isValidEmployeeId(null));
    }

    // Verify that valid employee names are accepted
    @Test
    public void testValidEmployeeName() {
        // Allows uni-code characters, spaces, periods, commas, hyphens, and apostrophes
        // And at least one space between words (ensures only full names are accepted)
        assertTrue(InputValidator.isValidEmployeeName("Barry Allen"));
        assertTrue(InputValidator.isValidEmployeeName("Iris West-Allen"));
        assertTrue(InputValidator.isValidEmployeeName("Henry O'Connell"));
        assertTrue(InputValidator.isValidEmployeeName("H.R. Wells"));
        assertTrue(InputValidator.isValidEmployeeName("Cisco B. Ramon"));
        assertTrue(InputValidator.isValidEmployeeName("Harry Wells, Jr."));
    }

    // Verify that invalid employee names are not accepted
    @Test
    public void testInvalidEmployeeName() {
        // Test against wide variety of invalid characters
        // Allows uni-code characters, spaces, periods, commas, hyphens, and apostrophes
        // And at least one space between words (ensures only full names are accepted)
        assertFalse(InputValidator.isValidEmployeeName("Barry Allen!"));
        assertFalse(InputValidator.isValidEmployeeName("Iris West-Allen@"));
        assertFalse(InputValidator.isValidEmployeeName("Cisco Ramon#"));
        assertFalse(InputValidator.isValidEmployeeName("Henry Allen$"));
        assertFalse(InputValidator.isValidEmployeeName("Nora Allen%"));
        assertFalse(InputValidator.isValidEmployeeName("Joe West^"));
        assertFalse(InputValidator.isValidEmployeeName("Caitlin Snow&"));
        assertFalse(InputValidator.isValidEmployeeName("Wally West*"));
        assertFalse(InputValidator.isValidEmployeeName("Barry Allen("));
        assertFalse(InputValidator.isValidEmployeeName("Iris West-Allen)"));
        assertFalse(InputValidator.isValidEmployeeName("Cisco Ramon?"));
        assertFalse(InputValidator.isValidEmployeeName("Henry Allen_"));
        assertFalse(InputValidator.isValidEmployeeName("Nora Allen+"));
        assertFalse(InputValidator.isValidEmployeeName("Joe West]"));
        assertFalse(InputValidator.isValidEmployeeName("Caitlin Snow="));
        assertFalse(InputValidator.isValidEmployeeName("Wally West/"));
        assertFalse(InputValidator.isValidEmployeeName("Barry"));
        assertFalse(InputValidator.isValidEmployeeName("BarryAllen "));
        assertFalse(InputValidator.isValidEmployeeName(" Barry Allen"));
    }

    // Verify that valid passwords are accepted
    @Test
    public void testValidPassword() {
        // Must have one lowercase letter, one uppercase letter, one digit, and one special character
        // Must be at least 8 chars long
        // allowed special characters : ".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*"
        assertTrue(InputValidator.validatePassword("Password123!@#$").isSuccess());
        assertTrue(InputValidator.validatePassword("Password123%^&*").isSuccess());
        assertTrue(InputValidator.validatePassword("Password123()_+").isSuccess());
        assertTrue(InputValidator.validatePassword("Password123\\-=[]").isSuccess());
        assertTrue(InputValidator.validatePassword("Password123{};'").isSuccess());
        assertTrue(InputValidator.validatePassword("Password123,.<>/").isSuccess());
        assertTrue(InputValidator.validatePassword("Password123:?|").isSuccess());
        // Edge case: test exactly 8 characters with exactly one symbol, one digit, and one uppercase letter
        assertTrue(InputValidator.validatePassword("p@sSw0rd").isSuccess());
        // Edge case: upper length limit at 85 characters long (17*5 = 85)
        assertTrue(InputValidator.validatePassword("aB!3c".repeat(17)).isSuccess());
    }

    // Verify that invalid passwords are not accepted
    @Test
    public void testInvalidPassword() {
        // Must have one lowercase letter, one uppercase letter, one digit, and one special character
        // Must be at least 8 chars long
        // allowed special characters : ".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*"
        // No uppercase letters, no digits, no symbols
        assertFalse(InputValidator.validatePassword("password").isSuccess());
        // No symbols, no digits, no lowercase letters
        assertFalse(InputValidator.validatePassword("PASSWORD").isSuccess());
        // No symbols
        assertFalse(InputValidator.validatePassword("Password123").isSuccess());
        // No digits
        assertFalse(InputValidator.validatePassword("Password!@#$").isSuccess());
        // No lowercase letters
        assertFalse(InputValidator.validatePassword("P@SSWORD123").isSuccess());
        // Too few characters
        assertFalse(InputValidator.validatePassword("paSs4$").isSuccess());
        assertFalse(InputValidator.validatePassword("pA3*").isSuccess());
        // Too long
        assertFalse(InputValidator.validatePassword("aB!3c".repeat(18)).isSuccess());
        // Exactly 1 char too long
        String tooLongPassword = "aB!3c".repeat(17) + "l";
        assertFalse(InputValidator.validatePassword(tooLongPassword).isSuccess());
        // Null password
        assertFalse(InputValidator.validatePassword(null).isSuccess());
        // Empty password
        assertFalse(InputValidator.validatePassword("").isSuccess());
    }

    // Verify that valid titles are accepted
    @Test
    public void testValidTitle() {
        // Allow only alphanumeric characters, spaces, periods, commas, hyphens, and hashtags
        assertTrue(InputValidator.isValidTitle("Charmin Ultra Strong 12 ct."));
        assertTrue(InputValidator.isValidTitle("Charmin Ultra Strong, 18 ct."));
        assertTrue(InputValidator.isValidTitle("Ground Beef 2#"));
        assertTrue(InputValidator.isValidTitle("Choice 12-oz Paper Cups 200 ct"));
        assertTrue(InputValidator.isValidTitle("Candy, Assortment. 3-4#"));
    }

    // Verify that invalid titles are not accepted
    @Test
    public void testInvalidTitle() {
        // Test against wide variety of invalid characters
        // Allow only alphanumeric characters, spaces, periods, commas, hyphens, and hashtags
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong!"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong@"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong$"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong%"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong^"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong&"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong*"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong("));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong)"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong?"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong<"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong>"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong|"));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong="));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong["));
        assertFalse(InputValidator.isValidTitle("Charmin Ultra Strong]"));
    }

    // Verify that valid SKUs are accepted
    @Test
    public void testValidSku() {
        // Allow only alphanumeric uni-code characters but can be null
        assertTrue(InputValidator.isValidSku("abc123"));
        assertTrue(InputValidator.isValidSku("def456"));
        assertTrue(InputValidator.isValidSku("ghi789"));
        assertTrue(InputValidator.isValidSku("jkl012"));
        assertTrue(InputValidator.isValidSku("mno345"));
        assertTrue(InputValidator.isValidSku(null));
    }

    // Verify that invalid SKUs are not accepted
    @Test
    public void testInvalidSku() {
        // Test against wide variety of invalid characters
        // Allow only alphanumeric uni-code characters but can be null
        assertFalse(InputValidator.isValidSku("abc@123"));
        assertFalse(InputValidator.isValidSku("abc123!"));
        assertFalse(InputValidator.isValidSku("abc123 456"));
        assertFalse(InputValidator.isValidSku("abc123,"));
        assertFalse(InputValidator.isValidSku("abc123."));
        assertFalse(InputValidator.isValidSku("abc123-"));
        assertFalse(InputValidator.isValidSku("abc123/"));
        assertFalse(InputValidator.isValidSku("abc123:"));
        assertFalse(InputValidator.isValidSku("abc123?"));
        assertFalse(InputValidator.isValidSku("abc123<"));
        assertFalse(InputValidator.isValidSku("abc123>"));
        assertFalse(InputValidator.isValidSku("abc123|"));
        assertFalse(InputValidator.isValidSku("abc123*"));
        assertFalse(InputValidator.isValidSku(" "));
    }

    // Verify that valid descriptions are accepted
    @Test
    public void testValidDescription() {
        // Allow uni-code characters, digits, spaces, periods, commas, hyphens, and hashtags
        assertTrue(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper - 12 jumbo rolls"));
        assertTrue(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper 24 jumbo rolls."));
        assertTrue(InputValidator.isValidDescription("Kroger Everyday 9in Paper Plates - 300 ct."));
        assertTrue(InputValidator.isValidDescription("Ground Beef 2#"));
        assertTrue(InputValidator.isValidDescription("Choice 12-oz Paper Cups 200 ct"));
        assertTrue(InputValidator.isValidDescription("Candy, Assortment. 3-4#"));
    }

    // Verify that invalid descriptions are not accepted
    @Test
    public void testInvalidDescription() {
        // Test against wide variety of invalid characters
        // Allow uni-code characters, digits, spaces, periods, commas, hyphens, and hashtags
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper!"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper@"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper$"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper%"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper^"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper&"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper*"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper("));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper)"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper?"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper<"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper>"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper|"));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper="));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper["));
        assertFalse(InputValidator.isValidDescription("Charmin Ultra Strong toilet paper]"));
        assertFalse(InputValidator.isValidDescription(""));
        assertFalse(InputValidator.isValidDescription(null));
    }

    // Verify that valid locations are accepted
    @Test
    public void testValidLocation() {
        // Just can't be empty/null
        assertTrue(InputValidator.isValidLocation("Shelf 5, Row 2"));
        assertTrue(InputValidator.isValidLocation("Shelf 5: Row 1"));
        assertTrue(InputValidator.isValidLocation("Shelf 2. Row: 3"));
        assertTrue(InputValidator.isValidLocation("Shelf: 2, Row: 1. Slot A"));
        assertTrue(InputValidator.isValidLocation("#QRZ352"));
    }

    // Verify that invalid locations are not accepted
    @Test
    public void testInvalidLocation() {
        // Just can't be empty/null
        assertFalse(InputValidator.isValidLocation(""));
        assertFalse(InputValidator.isValidLocation(null));
    }

    // Verify that valid quantities are accepted
    @Test
    public void testValidQuantity() {
        assertTrue(InputValidator.isValidQuantity(24));
        assertTrue(InputValidator.isValidQuantity(0));
        assertTrue(InputValidator.isValidQuantity(1));
        assertTrue(InputValidator.isValidQuantity(1000));
        assertTrue(InputValidator.isValidQuantity(9999));
        assertTrue(InputValidator.isValidQuantity(10000));
    }

    // Verify that invalid quantities are not accepted
    @Test
    public void testInvalidQuantity() {
        assertFalse(InputValidator.isValidQuantity(-10));
        assertFalse(InputValidator.isValidQuantity(-1));
        assertFalse(InputValidator.isValidQuantity(10001));
        assertFalse(InputValidator.isValidQuantity(100000));
    }
}
