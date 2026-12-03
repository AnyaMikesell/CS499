/*
 * FILE: DateConverters.java
 *
 * PURPOSE: This file implements the DateConverters class, which is responsible
 * for converting between Java Instant object and Long for SQLite storage.
 * This allows Android Room to automatically convert Java objects to SQL types.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/29/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Convert Java Instant object to Long for SQLite storage.
 * - Convert Long data types from the database to Java Instant types.
 */

package cs360.inventoryapp.database.converters;

import androidx.room.TypeConverter;

import java.time.Instant;

public class DateConverters {
    // Convert between Java Instant object and Long for SQLite storage
    @TypeConverter
    public static Long fromInstant(Instant instant) {
        if (instant ==  null) {
            return null;
        }
        else {
            return instant.toEpochMilli();
        }
    }

    // Convert between Long and Java Instant for SQLite storage
    @TypeConverter
    public static Instant toInstant(Long millisSinceEpoch) {
        if (millisSinceEpoch == null) {
            return null;
        }
        else if (millisSinceEpoch == 0) {
            return Instant.EPOCH;
        }
        else {
            return Instant.ofEpochMilli(millisSinceEpoch);
        }
    }
}
