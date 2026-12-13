/*
 * FILE: PermissionManagerTest.java
 *
 * PURPOSE: This file implements the PermissionManagerTest class, which is responsible
 * for testing the functionality of the PermissionManager class.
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
 * - Test the functionality of the authorization mechanisms.
 */

package cs360.inventoryapp.security;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.database.InventoryRoomDatabase;
import cs360.inventoryapp.database.dao.UserDao;
import cs360.inventoryapp.database.entities.UserEntity;
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.enums.UserStatus;
import cs360.inventoryapp.permissions.PermissionManager;

@RunWith(AndroidJUnit4.class)
public class PermissionManagerTest {
    private InventoryRoomDatabase db;

    @Before
    public void createDb() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = Room.inMemoryDatabaseBuilder(context, InventoryRoomDatabase.class)
                .allowMainThreadQueries()
                .build();
        UserDao userDao = db.userDao();

        // Insert valid user into DB to prevent audit log foreign key constraint error
        UserEntity user = new UserEntity("user123", UserRole.ASSOCIATE, "Valid User", "pass_hash123", UserStatus.ACTIVE);
        userDao.createUser(user);
        SessionManager.startSession(userDao.getUserIdByEmployeeId("user123"), user.getRole());
    }

    @After
    public void closeDb() {
        SessionManager.clearSession();
        db.close();
    }

    // Verify that associates cannot delete items
    @Test
    public void testAssociateCannotDeleteItem() {
        assertFalse(PermissionManager.canDeleteItem(UserRole.ASSOCIATE));
    }

    // Verify that ADMINs, MANAGERs, and SPECIALISTs can delete items
    @Test
    public void testAdminManagerSpecialistCanDeleteItem() {
        assertTrue(PermissionManager.canDeleteItem(UserRole.ADMIN));
        assertTrue(PermissionManager.canDeleteItem(UserRole.MANAGER));
        assertTrue(PermissionManager.canDeleteItem(UserRole.SPECIALIST));
    }

    // Verify that associates cannot create items
    @Test
    public void testAssociateCannotCreateItem() {
        assertFalse(PermissionManager.canCreateItem(UserRole.ASSOCIATE));
    }

    // Verify that ADMINs, MANAGERs, and SPECIALISTs can create items
    @Test
    public void testAdminManagerSpecialistCanCreateItem() {
        assertTrue(PermissionManager.canCreateItem(UserRole.ADMIN));
        assertTrue(PermissionManager.canCreateItem(UserRole.MANAGER));
        assertTrue(PermissionManager.canCreateItem(UserRole.SPECIALIST));
    }

    // Verify that managers, associates, and specialists cannot create users
    @Test
    public void testManagerSpecialistAssociateCannotCreateUser() {
        assertFalse(PermissionManager.canCreateUser(UserRole.MANAGER));
        assertFalse(PermissionManager.canCreateUser(UserRole.ASSOCIATE));
        assertFalse(PermissionManager.canCreateUser(UserRole.SPECIALIST));
    }

    // Verify that ADMINs can create users
    @Test
    public void testAdminCanCreateUser() {
        assertTrue(PermissionManager.canCreateUser(UserRole.ADMIN));
    }

    // Verify that managers, specialists, and associates cannot view audit logs
    @Test
    public void testManagerSpecialistAssociateCannotViewLogs() {
        assertFalse(PermissionManager.canViewLogs(UserRole.MANAGER));
        assertFalse(PermissionManager.canViewLogs(UserRole.SPECIALIST));
        assertFalse(PermissionManager.canViewLogs(UserRole.ASSOCIATE));
    }

    // Verify that ADMINs can view audit logs
    @Test
    public void testAdminCanViewLogs() {
        assertTrue(PermissionManager.canViewLogs(UserRole.ADMIN));
    }

    // Verify that managers, specialists, and associates cannot access admin screen
    @Test
    public void testManagerSpecialistAssociateCannotAccessAdmin() {
        assertFalse(PermissionManager.canAccessAdmin(UserRole.MANAGER));
        assertFalse(PermissionManager.canAccessAdmin(UserRole.SPECIALIST));
        assertFalse(PermissionManager.canAccessAdmin(UserRole.ASSOCIATE));
    }

    // Verify that ADMINs can access admin screen
    @Test
    public void testAdminCanAccessAdmin() {
        assertTrue(PermissionManager.canAccessAdmin(UserRole.ADMIN));
    }
}
