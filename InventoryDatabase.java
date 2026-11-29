/**
 ** Author: Anya Mikesell
 ** CS360: Inventory Management System
 **/
package cs360.inventoryapp.database;

import static android.content.Context.MODE_PRIVATE;

import android.Manifest;
import android.app.Notification;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.core.content.ContextCompat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.permissions.UserRole;

public class InventoryDatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "inventory.db";
    private static final int VERSION = 6;
    private static final Logger logger = LoggerFactory.getLogger(InventoryDatabase.class);
    private Context mContext;
    private static final int lowStockThreshold = 5;

    // Constructor
    public InventoryDatabase(Context context) {

        super(context, DATABASE_NAME, null, VERSION);
        this.mContext = context;
    }

    // Method to check if SMS notifications are enabled
    private boolean isSmsEnabled() {
        return mContext.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                .getBoolean("sms_enabled", false);
    }

    // Action types allowed
    public enum ActionType {
        ACTION_REVERSED,
        CREATE_ITEM,
        UPDATE_ITEM,
        DELETE_ITEM,
        ACTIVATE_USER,
        CREATE_USER,
        DELETE_USER,
        UPDATE_QUANTITY,
        UPDATE_LOCATION;

        public static ActionType fromString(String value) {
            return ActionType.valueOf(value.toUpperCase());
        }
    }

    // User status types allowed
    public enum UserStatus {
        PENDING,
        ACTIVE,
        INACTIVE;

        // Convert string to Status
        public static UserStatus fromString(String value) {
            return UserStatus.valueOf(value.toUpperCase());
        }
    }

    // User status types allowed
    public enum UserOnlineStatus {
        ONLINE,
        OFFLINE,
        PAUSED;

        // Convert string to Status
        public static UserOnlineStatus fromString(String value) {
            return UserOnlineStatus.valueOf(value.toUpperCase());
        }
    }

    // NewHiresAndFires status
    public enum NewHireFireStatus {
        NEW_HIRE,
        NEW_FIRE;

        public static NewHireFireStatus fromString(String newStatus) {
            return NewHireFireStatus.valueOf(newStatus.toUpperCase());
        }
    }


    // Notifications filters
    public enum NotificationFilter {
        ALL,
        UNREAD,
        READ;

        public static NotificationFilter fromString(String value) {
            return NotificationFilter.valueOf(value.toUpperCase());
        }

        public static Integer filterToStatus(NotificationFilter filter) {
            switch (filter) {
                case ALL:
                    return null;
                case UNREAD:
                    return 0;
                case READ:
                    return 1;
                default:
                    return null;
            }
        }
    }

    // Shipments filters
    public enum ShipmentFilter {
        ARRIVED,
        PENDING,
        VOIDED;

        public static ShipmentFilter fromString(String value) {
            return ShipmentFilter.valueOf(value.toUpperCase());
        }
    }

    // Purchase Orders status
    public enum PurchaseOrderStatus {
        PENDING,
        ORDERED,
        SHIPPED;

        public static PurchaseOrderStatus fromString(String value) {
            return PurchaseOrderStatus.valueOf(value.toUpperCase());
        }
    }

    // Method to handle logging database changes
    public void logAction(Long userId, Long itemId, Long affectedUserId, ActionType action, String description) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        if (userId != null && userId > 0) {
            values.put(AuditLogsTable.COL_USER_ID, userId);
        } else {
            values.putNull(AuditLogsTable.COL_USER_ID);
        }
        if (itemId != null) {
            values.put(AuditLogsTable.COL_ITEM_ID, itemId);
        }
        if (affectedUserId != null) {
            values.put(AuditLogsTable.COL_AFFECTED_USER_ID, affectedUserId);
        }
        values.put(AuditLogsTable.COL_ACTION, action.name());
        values.put(AuditLogsTable.COL_ACTION_DESCRIPTION, description);
        values.put(AuditLogsTable.COL_TIMESTAMP, System.currentTimeMillis());

        db.insert(AuditLogsTable.TABLE, null, values);
    }

    // Inventory table
    private static final class InventoryTable {
        private static final String TABLE = "products";
        private static final String COL_ITEM_ID = "item_id";
        private static final String COL_IMAGE_PATH = "image_path";
        private static final String COL_TITLE = "title";
        private static final String COL_DESCRIPTION = "description";
        private static final String COL_SKU = "sku";
        private static final String COL_MODIFIED = "modified";
        private static final String COL_LOCATION = "location";
        private static final String COL_QUANTITY = "quantity";
        private static final String COL_EXPIRATION = "expiration";
        private static final String COL_IS_ACTIVE = "is_active";
    }

    // Users table
    private static final class UsersTable {
        private static final String TABLE = "users";
        private static final String COL_USER_ID = "user_id";
        private static final String COL_EMPLOYEE_ID = "employee_id";
        private static final String COL_ROLE = "role";
        private static final String COL_STATUS = "status";
        private static final String COL_FULL_NAME = "full_name";
        private static final String COL_PASSWORD_HASH = "password_hash";
        private static final String COL_IS_ONLINE = "is_online";
    }

    // New hires/fires table
    private static final class NewHiresAndFiresTable {
        private static final String TABLE = "new_hires_and_fires";
        private static final String COL_USER_ID = "user_id";
        private static final String COL_EMPLOYEE_ID = "employee_id";
        private static final String COL_FULL_NAME = "full_name";
        private static final String COL_POSITION = "position";
        private static final String COL_NEW_STATUS = "new_status";
        private static final String COL_TIMESTAMP = "timestamp";
    }

    // AuditLogs table
    private static final class AuditLogsTable {
        private static final String TABLE = "audit_logs";
        private static final String COL_LOG_ID = "log_id";
        private static final String COL_USER_ID = "user_id";
        private static final String COL_AFFECTED_USER_ID = "affected_user_id";
        private static final String COL_ACTION = "inventory_action";
        private static final String COL_ACTION_DESCRIPTION = "action_description";
        private static final String COL_ITEM_ID = "item_id";
        private static final String COL_TIMESTAMP = "timestamp";
    }

    // Notifications table
    private static final class NotificationsTable {
        private static final String TABLE = "notifications";
        private static final String COL_NOTIFICATION_ID = "notification_id";
        private static final String COL_ITEM_ID = "item_id";
        private static final String COL_TITLE = "title";
        private static final String COL_MESSAGE = "message";
        private static final String COL_IS_READ = "is_read";
        private static final String COL_TIMESTAMP = "timestamp";
    }

    // Shipments table
    private static final class ShipmentsTable {
        private static final String TABLE = "shipments";
        private static final String COL_SHIPMENT_ID = "shipment_id";
        private static final String COL_TITLE = "shipment_title";
        private static final String COL_SHIPMENT_STATUS = "status";
        private static final String COL_ORDERED = "ordered_timestamp";
        private static final String COL_COMPLETED = "completed_timestamp";
    }

    // Purchase orders table
    private static final class PurchaseOrdersTable {
        private static final String TABLE = "purchase_orders";
        private static final String COL_ORDER_ID = "order_id";
        private static final String COL_TITLE = "order_title";
        private static final String COL_ORDER_STATUS = "order_status";
        private static final String COL_ORDER_TIMESTAMP = "order_timestamp";
    }

    // Inventory item class for retrieving/adding full item details
    public static class InventoryItem {
        private final long id;
        private final String imagePath;
        private final String title;
        private final String description;
        private final String sku;
        private final long modified;
        private final String location;
        private int quantity;
        private Long expiration;
        private boolean isActive;


        // Set inventory item fields
        public InventoryItem(long id, String imagePath, String title, String description,
                             String sku, long modified, String location, int quantity, Long expiration, boolean isActive) {
            this.id = id;
            this.imagePath = imagePath;
            this.title = title;
            this.description = description;
            this.sku = sku;
            this.modified = modified;
            this.location = location;
            this.quantity = quantity;
            this.expiration = expiration;
            this.isActive = isActive;
        }
        // Method to get an item's ID
        public long getItemId() {
            return this.id;
        }
        // Method to get an item's title
        public String getItemTitle() {
            return this.title;
        }
        // Method to get an item's imagePath
        public String getImagePath() {
            return this.imagePath;
        }
        // Method to get an item's quantity
        public int getQuantity() {
            return this.quantity;
        }
        // Method to set an item's quantity
        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
        // Method to get an item's location
        public String getLocation() {
            return this.location;
        }
        // Method to get an item's description
        public String getDescription() {
            return this.description;
        }
        // Method to get an item's SKU
        public String getSKU() {
            return this.sku;
        }
        // Method to get an item's nearest expiration date
        public Long getExpiration() {
            return this.expiration;
        }
        // Method to get an item's last modified date
        public Long getModified() {
            return this.modified;
        }
        // Method to check if an item is active
        public boolean getIsActive() {
            return this.isActive;
        }
        // Method to set an item's active status
        public void setIsActive(boolean isActive) {
            this.isActive = isActive;
        }
    }

    // Class to create minimal field inventory item objects for use in the grid-based list display
    public static class InventoryListItem {
        private final long id;
        private final String imagePath;
        private final String title;
        private final String location;
        private final int quantity;
        private final Long expiration;
        private final Long currentDate = System.currentTimeMillis();

        // Set item fields
        public InventoryListItem(long id, String imagePath, String title, String location, int quantity, Long expiration) {
            this.id = id;
            this.imagePath = imagePath;
            this.title = title;
            this.location = location;
            this.quantity = quantity;
            this.expiration = expiration;

        }
        // Method to get item's ID
        public long getItemId() {
            return this.id;
        }
        // Method to get item imagePath
        public String getImagePath() {
            return this.imagePath;
        }
        // Method to get item's title
        public String getTitle() {
            return this.title;
        }
        // Method to get item's quantity
        public int getQuantity() {
            return this.quantity;
        }
        // Method to get item's location
        public String getLocation() {
            return this.location;
        }
        // Method to get item's expiration date
        public Long getExpiration() {
            return this.expiration;
        }
        // Method to get item's formatted quantity
        public String getFormattedQuantity() {
            return "Qty: " + quantity;
        }
        // Method to get item's formatted location
        public String getFormattedLocation() {
            return "Loc: " + location;
        }
        // Method to check if item is low on stock
        public boolean isLowStock() {
            return this.quantity < lowStockThreshold;
        }
        // Method to check if item is expired
        public boolean isExpired() {
            if (this.expiration == null) {
                return false;
            }
            return this.expiration < currentDate;
        }
    }

    // Audit logs class
    public static class AuditLogs {
        private final long id;
        private final long userId;
        private final String action;
        private final String description;
        private final long timestamp;
        private final long itemId;
        private final long affectedUserId;

        // Constructor
        public AuditLogs(long id, long userId, long affectedUserId, String action, String description, long timestamp, long itemId) {
            this.id = id;
            this.userId = userId;
            this.affectedUserId = affectedUserId;
            this.action = action;
            this.description = description;
            this.timestamp = timestamp;
            this.itemId = itemId;
        }
        // Method to get audit log ID
        public long getAuditLogId() {
            return this.id;
        }
        // Method to get audit log user ID
        public long getAuditLogUserId() {
            return this.userId;
        }
            // Method to get audit log affected user ID
        public long getAffectedUserId() {
            return this.affectedUserId;
        }
        // Method to get audit log action
        public String getAuditAction() {
            return this.action;
        }
        // Method to get audit log description
        public String getAuditLogDescription() {
            return this.description;
            }
        // Method to get audit log timestamp
        public long getAuditLogTimestamp() {
            return this.timestamp;
            }
        // Method to get audit log item ID
        public long getAuditLogItemId() {
            return this.itemId;
        }
    }

    // Inventory user class
    public static class InventoryUser {
        private final long id;
        private final String employeeID;
        private UserRole role;
        private final String name;
        private String passwordHash;
        private final String status;
        private UserOnlineStatus isOnline;

        // Set user fields
        public InventoryUser(long id, String employeeID, UserRole role, String name, String passwordHash,
                             String status, UserOnlineStatus isOnline) {
            this.id = id;
            this.employeeID = employeeID;
            this.role = role;
            this.name = name;
            if (passwordHash == null) {
                this.passwordHash = null;
            }
            this.passwordHash = passwordHash;
            this.status = status;
            this.isOnline = isOnline;
        }
        // Method to get user's ID
        public long getId() {
            return this.id;
        }
        // Method to get user's employeeID
        public String getEmployeeId() {
            return this.employeeID;
        }
        // Method to get user's role
        public UserRole getRole() {
            return this.role;
        }
        // Method to set user's role for debug/testing purposes
        public void setRole(UserRole role) {
            this.role = role;
        }
        // Method to get user's name
        public String getName() {
            return this.name;
        }
        // Method to get user's hashed password
        public String getPasswordHash() {
            return this.passwordHash;
        }
        // Method to get user's status
        public String getStatus() {
            return this.status;
        }
        // Method to get a user's online status
        public UserOnlineStatus getOnline() {
            return this.isOnline;
        }
        // Method to set a user's online status
        public void setOnline(UserOnlineStatus isOnline) {
            this.isOnline = isOnline;
        }
    }

    // NewHiresAndFires class
    public static class NewHiresAndFires {
        private final long userId;
        private final String employeeId;
        private final String fullName;
        private final UserRole position;
        private NewHireFireStatus newStatus;
        private final long timestamp;

        // Constructor
        public NewHiresAndFires(long userId, String employeeId, String fullName, String position,
                                String newStatus, long timestamp) {
            this.userId = userId;
            this.employeeId = employeeId;
            this.fullName = fullName;
            this.position = UserRole.fromString(position);
            this.newStatus = NewHireFireStatus.fromString(newStatus);
            this.timestamp = timestamp;
        }
        // Method to get new hire/fire user ID
        public long getNewHireFireId() {
            return this.userId;
        }
        // Method to get new hire/fire employee ID
        public String getEmployeeId() {
            return this.employeeId;
        }
        // Method to get new hire/fire full name
        public String getFullName() {
            return this.fullName;
        }
        // Method to get new hire/fire position
        public UserRole getPosition() {
            return this.position;
        }
        // Method to get new hire/fire status
        public NewHireFireStatus getStatus() {
            return this.newStatus;
        }
        // Method to set status
        public void setStatus(NewHireFireStatus newStatus) {
            this.newStatus = newStatus;
        }
        // Method to get new hire/fire timestamp
        public long getTimestamp() {
            return this.timestamp;
        }
    }

    // Notifications class
    public static class Notifications {
        private final long id;
        private final long itemId;
        private final String title;
        private final String message;
        private boolean isRead;
        private final long timestamp;

        public Notifications(long id, long itemId, String title, String message, boolean isRead, long timestamp) {
            this.id = id;
            this.itemId = itemId;
            this.title = title;
            this.message = message;
            this.isRead = isRead;
            this.timestamp = timestamp;
        }
        // Method to get notification ID
        public long getId() {
            return this.id;
        }
        // Method to get notification item ID
        public long getItemId() {
            return this.itemId;
        }
        // Method to get notification title
        public String getTitle() {
            return this.title;
        }
        // Method to get notification message
        public String getMessage() {
            return this.message;
        }
        // Method to check if notification is read
        public boolean isRead() {
            return this.isRead;
        }
        // Method to set notification read status
        public void setRead(boolean isRead) {
            this.isRead = isRead;
        }
        // Method to get notification timestamp
        public long getTimestamp() {
            return this.timestamp;
        }
    }

    // Shipments class
    public static class Shipments {
        private final long id;
        private final String title;
        private final ShipmentFilter status;
        private final long orderedTimestamp;
        private final long completedTimestamp;

        public Shipments(long id, String title, ShipmentFilter status, long orderedTimestamp, long completedTimestamp) {
            this.id = id;
            this.title = title;
            this.status = status;
            this.orderedTimestamp = orderedTimestamp;
            this.completedTimestamp = completedTimestamp;
        }
        // Method to get shipment ID
        public long getShipmentId() {
            return this.id;
        }
        // Method to get shipment title
        public String getShipmentTitle() {
            return this.title;
        }
        // Method to get shipment status
        public ShipmentFilter getStatus() {
            return this.status;
        }
        // Method to get shipment order date
        public long getOrderedTimestamp() {
            return this.orderedTimestamp;
        }
        // Method to get shipment completed timestamp
        public long getCompletedTimestamp() {
            return this.completedTimestamp;
        }
    }

    // PurchaseOrders class
    public static class PurchaseOrders {
        private final long id;
        private final String title;
        private final PurchaseOrderStatus status;
        private final long orderTimestamp;

        public PurchaseOrders(long id, String title, PurchaseOrderStatus status, long orderTimestamp) {
            this.id = id;
            this.title = title;
            this.status = status;
            this.orderTimestamp = orderTimestamp;
        }
        // Method to get purchase order ID
        public long getOrderId() {
            return this.id;
        }
        // Method to get order title
        public String getOrderTitle() {
            return this.title;
        }
        // Method to get order status
        public PurchaseOrderStatus getStatus() {
            return this.status;
        }
        // Method to get order date
        public long getOrderTimestamp() {
            return this.orderTimestamp;
        }
    }

    // onCreate() method - Instantiates database tables with their respective columns
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("PRAGMA foreign_keys=ON;");
        db.execSQL("create table " + InventoryDatabase.InventoryTable.TABLE + " (" +
                InventoryTable.COL_ITEM_ID + " integer primary key autoincrement, " +
                InventoryTable.COL_TITLE + " text NOT NULL, " +
                InventoryTable.COL_IMAGE_PATH + " text, " +
                InventoryTable.COL_DESCRIPTION + " text NOT NULL, " +
                InventoryTable.COL_SKU + " text unique, " +
                InventoryTable.COL_MODIFIED + " integer, " +
                InventoryTable.COL_LOCATION + " text NOT NULL, " +
                InventoryTable.COL_QUANTITY + " integer NOT NULL, " +
                InventoryTable.COL_EXPIRATION + " integer DEFAULT null," +
                InventoryTable.COL_IS_ACTIVE + " integer DEFAULT 1)");

        db.execSQL("create table " + InventoryDatabase.UsersTable.TABLE + " (" +
                UsersTable.COL_USER_ID + " integer primary key autoincrement, " +
                UsersTable.COL_EMPLOYEE_ID + " text unique, " +
                UsersTable.COL_ROLE + " text NOT NULL, " +
                UsersTable.COL_FULL_NAME + " text NOT NULL, " +
                UsersTable.COL_STATUS + " text DEFAULT 'PENDING', " +
                UsersTable.COL_PASSWORD_HASH + " text, " +
                UsersTable.COL_IS_ONLINE + " text DEFAULT 'OFFLINE' NOT NULL )");

        db.execSQL("create table " + InventoryDatabase.NewHiresAndFiresTable.TABLE + " (" +
                NewHiresAndFiresTable.COL_USER_ID + " integer primary key autoincrement, " +
                NewHiresAndFiresTable.COL_EMPLOYEE_ID + " text unique, " +
                NewHiresAndFiresTable.COL_FULL_NAME + " text NOT NULL, " +
                NewHiresAndFiresTable.COL_POSITION + " text NOT NULL, " +
                NewHiresAndFiresTable.COL_NEW_STATUS + " text DEFAULT 'NEW_HIRE' NOT NULL, " +
                NewHiresAndFiresTable.COL_TIMESTAMP + " integer DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY(" + NewHiresAndFiresTable.COL_USER_ID + ") REFERENCES " +
                UsersTable.TABLE + "(" + UsersTable.COL_USER_ID + ") ON DELETE CASCADE" +
                ")");

        db.execSQL("create table " + InventoryDatabase.AuditLogsTable.TABLE + " (" +
                AuditLogsTable.COL_LOG_ID + " integer primary key autoincrement, " +
                AuditLogsTable.COL_USER_ID + " integer, " +
                AuditLogsTable.COL_AFFECTED_USER_ID + " integer, " +
                AuditLogsTable.COL_ACTION + " text NOT NULL, " +
                AuditLogsTable.COL_ACTION_DESCRIPTION + " text, " +
                AuditLogsTable.COL_ITEM_ID + " integer, " +
                AuditLogsTable.COL_TIMESTAMP + " integer DEFAULT CURRENT_TIMESTAMP, " +

                "FOREIGN KEY(" + AuditLogsTable.COL_USER_ID + ") REFERENCES " +
                UsersTable.TABLE + "(" + UsersTable.COL_USER_ID + ") ON DELETE CASCADE," +

                "FOREIGN KEY(" + AuditLogsTable.COL_ITEM_ID + ") REFERENCES " +
                InventoryTable.TABLE + "(" + InventoryTable.COL_ITEM_ID + ") ON DELETE CASCADE" +
                ")");

        db.execSQL("create table " + InventoryDatabase.NotificationsTable.TABLE + " (" +
                NotificationsTable.COL_NOTIFICATION_ID + " integer primary key autoincrement, " +
                NotificationsTable.COL_ITEM_ID + " integer NOT NULL, " +
                NotificationsTable.COL_TITLE + " text NOT NULL, " +
                NotificationsTable.COL_MESSAGE + " text NOT NULL, " +
                NotificationsTable.COL_IS_READ + " integer default 0, " +
                NotificationsTable.COL_TIMESTAMP + " integer DEFAULT CURRENT_TIMESTAMP," +

                "FOREIGN KEY(" + NotificationsTable.COL_ITEM_ID + ") REFERENCES " +
                InventoryTable.TABLE + "(" + InventoryTable.COL_ITEM_ID + ") ON DELETE CASCADE" +
                ")");

        db.execSQL("create table " + InventoryDatabase.ShipmentsTable.TABLE + " (" +
                ShipmentsTable.COL_SHIPMENT_ID + " integer primary key autoincrement, " +
                ShipmentsTable.COL_TITLE + " text NOT NULL, " +
                ShipmentsTable.COL_SHIPMENT_STATUS + " text NOT NULL, " +
                ShipmentsTable.COL_ORDERED + " integer DEFAULT CURRENT_TIMESTAMP, " +
                ShipmentsTable.COL_COMPLETED + " integer default null" +
                ")");

        db.execSQL("create table " + InventoryDatabase.PurchaseOrdersTable.TABLE + " (" +
                PurchaseOrdersTable.COL_ORDER_ID + " integer primary key autoincrement, " +
                PurchaseOrdersTable.COL_TITLE + " text NOT NULL, " +
                PurchaseOrdersTable.COL_ORDER_STATUS + " text NOT NULL, " +
                PurchaseOrdersTable.COL_ORDER_TIMESTAMP + " integer DEFAULT CURRENT_TIMESTAMP" +
                ")");
    }

    // onUpgrade() method
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + AuditLogsTable.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + InventoryTable.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + UsersTable.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + NewHiresAndFiresTable.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + NotificationsTable.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + ShipmentsTable.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + PurchaseOrdersTable.TABLE);
        onCreate(db);
    }

    // onConfigure() method - enables foreign key usage
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Method to create new inventory items
    public long createItem(String title, String sku, String description, String location, int quantity) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        // Title is restricted to alphanumeric characters, pound signs, hyphens, commas, periods
        if (title != null && title.matches("^[a-zA-Z0-9\\s\\-#.,]+$")) {
            values.put(InventoryTable.COL_TITLE, title);
        }
        else {
            logger.error("Invalid title: {}", title);
            return -1;
        }

        // SKU is restricted to alphanumeric Unicode characters
        if (sku != null && sku.matches("^[\\p{L}0-9]+$")) {
            values.put(InventoryTable.COL_SKU, sku);
        }
        else {
            logger.error("Invalid SKU: {}", sku);
            return -1;
        }

        // Description is restricted to alphanumeric Unicode characters, pound signs, hyphens, commas, periods
        if (description != null && description.matches("^[\\p{L}0-9\\s\\-#.,]+$")) {
            values.put(InventoryTable.COL_DESCRIPTION, description);
        }
        else {
            logger.error("Invalid description: {}", description);
        }

        // Quantity is restricted to positive integers
        if (quantity >= 0) {
            values.put(InventoryTable.COL_QUANTITY, quantity);
        }
        else {
            logger.error("Invalid quantity: {}", quantity);
            return -1;
        }

        if (location != null) {
            values.put(InventoryTable.COL_LOCATION, location);
        }
        else {
            logger.error("Invalid location: {}", location);
            return -1;
        }

        // Set new item details
        values.put(InventoryTable.COL_IS_ACTIVE, 1);

        // Automatically update the last modified time
        values.put(InventoryTable.COL_MODIFIED, System.currentTimeMillis());

        // Retrieve itemId
        long itemId = db.insert(InventoryTable.TABLE, null, values);

        // Get userId
        long userId = SessionManager.getUserId();

        // Log action, for new items the itemId is required
        if (userId != -1 && itemId != -1) {
            logAction(
                    userId,                   // Who performed action
                    itemId,                   // Item on which action was performed
                    null,                     // Affected user ID
                    ActionType.CREATE_ITEM,   // Action performed
                    "Created item: " + title + " (SKU: " + sku + ")"
            );
        }
        return itemId;
    }

    // Method to retrieve all inventory items for the inventory grid-display
    public List<InventoryListItem> getInventoryItemList() {
        SQLiteDatabase db = getReadableDatabase();

        // Define a projection that specifies which columns from the InventoryTable
        // will be used with read query.
        String[] projection = {
                InventoryTable.COL_ITEM_ID,
                InventoryTable.COL_IMAGE_PATH,
                InventoryTable.COL_TITLE,
                InventoryTable.COL_LOCATION,
                InventoryTable.COL_QUANTITY,
                InventoryTable.COL_EXPIRATION
        };

        // Filter results WHERE 'is_active' = '1'
        String selection = InventoryTable.COL_IS_ACTIVE + " = ?";
        String[] selectionArgs = { "1" };

        // Sort results in ascending alphabetic order in the resulting Cursor
        String sortOrder =
                InventoryTable.COL_TITLE + " ASC";

        Cursor cursor = db.query(
                InventoryTable.TABLE,   // The table to query
                projection,             // The array of columns to return (pass null to get all)
                selection,              // The columns for the WHERE clause
                selectionArgs,          // The values for the WHERE clause
                null,                   // don't group the rows
                null,                   // don't filter by row groups
                sortOrder               // The sort order
        );

        // List to hold items
        List<InventoryListItem> items = new ArrayList<>();

        // Assign image parameters/fields
        while (cursor.moveToNext()) {
            // Get item id
            long id = cursor.getLong(
                    cursor.getColumnIndexOrThrow(InventoryTable.COL_ITEM_ID));
            // Get item image
            String image = cursor.getString(
                    cursor.getColumnIndexOrThrow(InventoryTable.COL_IMAGE_PATH));
            // Get item title
            String title = cursor.getString(
                    cursor.getColumnIndexOrThrow(InventoryTable.COL_TITLE));
            // Get item location
            String location = cursor.getString(
                    cursor.getColumnIndexOrThrow(InventoryTable.COL_LOCATION));
            // Get item quantity
            int quantity = cursor.getInt(
                    cursor.getColumnIndexOrThrow(InventoryTable.COL_QUANTITY));
            Long expiration = cursor.getLong(
                    cursor.getColumnIndexOrThrow(InventoryTable.COL_EXPIRATION));

            if (expiration == 0) {
                expiration = null;
            }

            // Add item details to items list
            items.add(new InventoryListItem(id, image, title, location, quantity, expiration));
        }

        cursor.close();
        return items;
    }

    // Method to retrieve the details for a specific inventory item
    public InventoryItem getItemById(long itemId) {
        SQLiteDatabase db = getReadableDatabase();

        // Filter results WHERE 'item_id' = 'itemId'
        String selection = InventoryTable.COL_ITEM_ID + " = ?";
        String[] selectionArgs = {String.valueOf(itemId)};

        Cursor cursor = db.query(
                InventoryTable.TABLE,   // Table to query
                null,                   // Return ALL columns
                selection,              // WHERE clause columns
                selectionArgs,          // WHERE clause values
                null,                   // Don't group rows
                null,                   // Don't filter by row groups
                null                    // No sort order
        );

        // Instantiate a new InventoryItem object to return the desired item's details
        InventoryItem item = null;

        // Iterate over the specific item's row to retrieve all columns
        if (cursor.moveToFirst()) {
            item = new InventoryItem(
                    cursor.getLong(cursor.getColumnIndexOrThrow(InventoryTable.COL_ITEM_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(InventoryTable.COL_IMAGE_PATH)),
                    cursor.getString(cursor.getColumnIndexOrThrow(InventoryTable.COL_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(InventoryTable.COL_DESCRIPTION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(InventoryTable.COL_SKU)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(InventoryTable.COL_MODIFIED)),
                    cursor.getString(cursor.getColumnIndexOrThrow(InventoryTable.COL_LOCATION)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(InventoryTable.COL_QUANTITY)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(InventoryTable.COL_EXPIRATION)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(InventoryTable.COL_IS_ACTIVE)) == 1
            );
        }

        cursor.close();
        return item;
    }

    // Accessor method for total number of inventory products
    public long getTotalProducts() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Count only products that are active
        String selection = InventoryTable.COL_IS_ACTIVE + "=?";
        String[] selectionArgs = {String.valueOf(1)};

        return DatabaseUtils.queryNumEntries(db, InventoryTable.TABLE,
               selection, selectionArgs);
    }

    // Accessor method to retrieve the total quantity for all active inventory items
    public long getTotalQuantity() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Active items only
        String selection = InventoryTable.COL_IS_ACTIVE + "=?";
        String[] selectionArgs = {String.valueOf(1)};

        // Raw query to get the sum of all active items' quantities
        Cursor cursor = db.rawQuery("SELECT SUM(" + InventoryTable.COL_QUANTITY + ") FROM " +
                        InventoryTable.TABLE + " WHERE " + selection, selectionArgs);

        long total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getLong(0);
        }
        cursor.close();
        return total;
    }

    // Accessor method to retrieve the total number of low-stock items
    public long getLowStockCount() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Items with low stock
        String selection = InventoryTable.COL_QUANTITY + "<=?";
        String[] selectionArgs = {String.valueOf(lowStockThreshold)};

        return DatabaseUtils.queryNumEntries(db, InventoryTable.TABLE,
                selection, selectionArgs);
    }

    // Accessor method to retrieve the total number of expired items
    public long getExpiredItemsCount() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Items with an expiration date in the past
        String selection = InventoryTable.COL_EXPIRATION + " < ?";
        String[] selectionArgs = {String.valueOf(System.currentTimeMillis())};

        return DatabaseUtils.queryNumEntries(db, InventoryTable.TABLE,
                selection, selectionArgs);
    }

    // Method to update item fields
    public boolean updateInventoryItem(long itemId, String imagePath, String title, String description, String sku, String expiration) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        List<String> updatedFields = new ArrayList<>();

        // Automatically update the last modified time
        values.put(InventoryTable.COL_MODIFIED, System.currentTimeMillis());

        // Set the new content for the fields that were passed in
        if (imagePath != null) {
            // Add to list of updated fields and update the table column accordingly
            updatedFields.add("IMAGE_PATH");
            values.put(InventoryTable.COL_IMAGE_PATH, imagePath);
        }
        if (title != null) {
            // Add to list of updated fields and update the table column accordingly
            updatedFields.add("TITLE");
            values.put(InventoryTable.COL_TITLE, title);
        }
        if (description != null) {
            // Add to list of updated fields and update the table column accordingly
            updatedFields.add("DESCRIPTION");
            values.put(InventoryTable.COL_DESCRIPTION, description);
        }
        if (sku != null) {
            // Add to list of updated fields and update the table column accordingly
            updatedFields.add("SKU");
            values.put(InventoryTable.COL_SKU, sku);
        }
        if (expiration != null) {
            // First convert input string to integer
            // Add to list of updated fields and update the table column accordingly
            Long expirationMillis = parseExpiration(expiration);
            updatedFields.add("EXPIRATION");
            values.put(InventoryTable.COL_EXPIRATION, expirationMillis);
        }

        // Update item fields
        int rows = db.update(
                InventoryTable.TABLE,
                values,
                InventoryTable.COL_ITEM_ID + "=?",
                new String[]{String.valueOf(itemId)}
        );

        // StringBuilder object that will be built within for-loop
        // String is needed for logging the action
        StringBuilder fields = new StringBuilder();
        // Build fields string by appending each updated field from the updatedFields list to the string
        for (Iterator<String> it = updatedFields.iterator(); it.hasNext();) {
            String field = it.next();
            fields.append(field);
            // If the final field has not been reached, add a comma between each updated field
            if (it.hasNext()) {
                fields.append(",");
            }
        }

        // Get user ID
        long userId = SessionManager.getUserId();
        // Log action only if successful
        if (userId != -1 && itemId != 0 && rows > 0) {
            logAction(
                    userId,                       // Who performed action
                    itemId,                       // Item on which action was performed
                    null,                         // Affected user ID
                    ActionType.UPDATE_ITEM,       // Action performed
                    "Updated item: " + title + ", item ID: " + itemId + ", fields updated: " + fields
            );
        }

        return rows > 0;
    }

    // Method to update item quantity
    public boolean updateItemQuantity(InventoryItem item, Integer quantity) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        // Automatically update the last modified time
        values.put(InventoryTable.COL_MODIFIED, System.currentTimeMillis());

        // Set new item quantity
        if (quantity != null) {
            values.put(InventoryTable.COL_QUANTITY, quantity);
        }

        // Update item
        int rows = db.update(
                InventoryTable.TABLE,
                values,
                InventoryTable.COL_ITEM_ID + "=?",
                new String[]{String.valueOf(item.getItemId())}
        );

        // Get user ID
        long userId = SessionManager.getUserId();
        long itemId = item.getItemId();

        // Log action only if successful
        if (userId != -1 && itemId != 0 && rows > 0) {
            logAction(
                    userId,                       // Who performed action
                    itemId,                       // Item on which action was performed
                    null,                         // Affected user ID
                    ActionType.UPDATE_QUANTITY,   // Action performed
                    "Updated quantity for item: " + item.getItemTitle() + ", SKU: " +
                            item.getSKU() + ", new quantity: " + quantity
            );
        }

        return rows > 0;
    }

    // Method to update item location
    public boolean updateItemLocation(InventoryItem item, String location) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        long itemId = item.getItemId();

        // Automatically set the modification time
        values.put(InventoryTable.COL_MODIFIED, System.currentTimeMillis());

        // Set new item location
        if (location != null) {
            values.put(InventoryTable.COL_LOCATION, location);
        }

        // Update item
        int rows = db.update(
                InventoryTable.TABLE,
                values,
                InventoryTable.COL_ITEM_ID + "=?",
                new String[]{String.valueOf(itemId)}
        );

        // Get userId
        long userId = SessionManager.getUserId();

        // Log action, when updating items, the itemId is required
        if (userId != -1 && itemId != -1 && rows > 0) {
            logAction(
                    userId,                       // Who performed action
                    itemId,                       // Item on which action was performed
                    null,                         // Affected user ID
                    ActionType.UPDATE_LOCATION,   // Action performed
                    "Updated location for item: " + item.getItemTitle() + ", SKU: " +
                            item.getSKU() + ", new location: " + location
            );
        }

        return rows > 0;
    }

    // Method to perform soft deletes on inventory items
    public boolean removeItem(Long itemId) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        InventoryItem item = getItemById(itemId);

        // Automatically update the last modified time
        values.put(InventoryTable.COL_MODIFIED, System.currentTimeMillis());

        // Soft delete the item by setting the 'is_active' field to FALSE (0)
        values.put(InventoryTable.COL_IS_ACTIVE, 0);

        // Update item's active status
        int rows = db.update(
                InventoryTable.TABLE,
                values,
                InventoryTable.COL_ITEM_ID + "=?",
                new String[]{String.valueOf(itemId)}
        );

        // Get user ID
        long userId = SessionManager.getUserId();

        // Log action
        if (userId != -1 && itemId != 0 && rows > 0 && item != null) {
            logAction(
                    userId,                       // Who performed action
                    itemId,                       // Item on which action was performed
                    null,                         // Affected user ID
                    ActionType.DELETE_ITEM,       // Action performed
                    "Item: " + item.getItemTitle() + ", SKU: " + item.getSKU() + ", removed from inventory."
            );
        }

        return rows > 0;
    }

    // Convert user-entered expiration date to a long
    public Long parseExpiration(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return 0L;
        try {
            // Convert slashes to dashes
            String formattedDate = dateStr.replace("/", "-");
            // Define date format and parse string to match
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate date = LocalDate.parse(formattedDate, formatter);

            return date.atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
        // Handle exceptions
        } catch (DateTimeParseException e) {
            // Use exception to prevent crashes
            Log.e("InventoryDB", "Failed to parse date: " + dateStr);
            return null;
        }
    }

    // Method for an admin to instantiate a new user account
    public long createUserByAdmin(String employeeId, String fullName, UserRole role) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        // Verify employeeId is unique
        String selection = UsersTable.COL_EMPLOYEE_ID + "= ? AND";
        String[] selectionArgs = {String.valueOf(employeeId)};

        boolean alreadyExists = DatabaseUtils.queryNumEntries(db, UsersTable.TABLE, selection, selectionArgs) > 0;

        // EmployeeID restricted to digits
        if (employeeId != null && employeeId.matches("^[0-9]+$") && !alreadyExists) {
            values.put(UsersTable.COL_EMPLOYEE_ID, employeeId);
        }
        else {
            logger.error("Invalid employee ID: {}", employeeId);
            return -1;
        }

        // Full name restricted to Unicode characters, spaces, periods, commas, and hyphens
        if (fullName != null && fullName.matches("^[\\p{L}\\s\\-.']+$")) {
            values.put(UsersTable.COL_FULL_NAME, fullName);
        }
        else {
            logger.error("Invalid full name: {}", fullName);
            return -1;
        }

        values.put(UsersTable.COL_ROLE, role.name());
        // Employee user will set password.
        values.put(UsersTable.COL_PASSWORD_HASH, (String) null);
        values.put(UsersTable.COL_STATUS, UserStatus.PENDING.name());
        values.put(UsersTable.COL_IS_ONLINE, UserOnlineStatus.OFFLINE.name());
        long userId = db.insert(UsersTable.TABLE, null, values);
        // Log action, when adding users, itemId is not necessary
        if (userId != -1) {
            logAction(
                    SessionManager.getUserId(),   // Who performed action
                    null,                         // Item on which action was performed
                    userId,                       // Affected user ID
                    ActionType.CREATE_USER,       // Action performed
                    "New user: " + fullName + ", EmployeeID: " + employeeId + ", Role: " + role.name() + " added to database."
            );
        }
        // Remove user from NewHireFire table
        NewHiresAndFires record = getNewHireFireByEmployeeId(employeeId);
        if (record != null) {
            deleteNewHireFire(record);
        }
        return userId;
    }

    // Method for user to create new account (employee ID and name should already be set)
    public boolean activateUserAccountByUser(String employeeId, String passwordHash) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(UsersTable.COL_PASSWORD_HASH, passwordHash);
        values.put(UsersTable.COL_STATUS, UserStatus.ACTIVE.name());

        int rows = db.update(
                UsersTable.TABLE,
                values,
                UsersTable.COL_EMPLOYEE_ID + "=? AND " +
                        UsersTable.COL_PASSWORD_HASH + " IS NULL AND " +
                        UsersTable.COL_STATUS + "=?",
                new String[]{employeeId, UserStatus.PENDING.name()}
        );

        long userId = SessionManager.getUserId();

        if (userId != -1 && rows > 0) {
            // Log action, when adding users, itemId is not necessary
            logAction(
                    userId,                     // Who performed action
                    null,                       // Item on which action was performed
                    userId,                     // Affected user ID
                    ActionType.ACTIVATE_USER,   // Action performed
                    "User account for employee ID: " + employeeId + " activated."
            );
        }
        return rows > 0;
    }

    // Method to get user list for admin screen
    public List<InventoryUser> getUserList() {
        SQLiteDatabase db = getReadableDatabase();

        // Define a projection that specifies which columns from the UsersTable
        // will be used with read query.
        String[] projection = {
                UsersTable.COL_USER_ID,
                UsersTable.COL_EMPLOYEE_ID,
                UsersTable.COL_FULL_NAME,
                UsersTable.COL_STATUS,
                UsersTable.COL_ROLE,
                UsersTable.COL_IS_ONLINE
        };

        // Sort results in ascending alphabetic order in the resulting Cursor
        String sortOrder =
                UsersTable.COL_STATUS + " ASC";

        Cursor cursor = db.query(
                UsersTable.TABLE,   // The table to query
                projection,             // The array of columns to return (pass null to get all)
                null,                   // The columns for the WHERE clause
                null,                   // The values for the WHERE clause
                null,                   // don't group the rows
                null,                   // don't filter by row groups
                sortOrder               // The sort order
        );

        // List to hold users
        List<InventoryUser> users = new ArrayList<>();

        // Assign image parameters/fields
        while (cursor.moveToNext()) {
            // Get user id
            long id = cursor.getLong(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_USER_ID));
            // Get employee id
            String employeeId = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_EMPLOYEE_ID));
            // Get user's name
            String name = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_FULL_NAME));
            // Get user status
            String status = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_STATUS));
            // Get user role
            String role = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_ROLE));
            // Get user's online status
            String isOnline = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_IS_ONLINE));

            UserRole userRole = UserRole.fromString(role);
            UserOnlineStatus userOnlineStatus = UserOnlineStatus.fromString(isOnline);
            // Add user info to users list
            users.add(new InventoryUser(id, employeeId, userRole, name, null, status, userOnlineStatus));
        }

        cursor.close();
        return users;
    }

    // Method to get user info using employee ID
    public InventoryUser getUserByEmployeeId(String employeeId) {
        SQLiteDatabase db = getReadableDatabase();
        // Necessary process to get user info
        String[] projection = {
                UsersTable.COL_USER_ID,
                UsersTable.COL_FULL_NAME,
                UsersTable.COL_STATUS,
                UsersTable.COL_ROLE,
                UsersTable.COL_IS_ONLINE
        };
        String selection = UsersTable.COL_EMPLOYEE_ID + "=?";
        String[] selectionArgs = {String.valueOf(employeeId)};
        Cursor cursor = db.query(
                UsersTable.TABLE,       // The table to query
                projection,             // The array of columns to return (pass null to get all)
                selection,              // The columns for the WHERE clause
                selectionArgs,          // The values for the WHERE clause
                null,                   // don't group the rows
                null,                   // don't filter by row groups
                null                    // The sort order
        );
        long userId = 0;
        String name = "";
        String role = "";
        String status = "";
        String isOnline = "";


        InventoryUser user = null;

        if (cursor.moveToFirst()) {
            userId = cursor.getLong(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_USER_ID)
            );
            name = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_FULL_NAME)
            );
            status = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_STATUS)
            );
            role = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_ROLE)
            );
            isOnline = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_IS_ONLINE)
            );

            UserRole userRole = UserRole.fromString(role);
            UserOnlineStatus onlineStatus = UserOnlineStatus.fromString(isOnline);
            // Create new user
            user = new InventoryUser(userId, employeeId, userRole, name, null, status, onlineStatus);
        }

        cursor.close();
        return user;
    }

    // Method to get new hire fire user using employee ID
    public NewHiresAndFires getNewHireFireByEmployeeId(String employeeId) {
        SQLiteDatabase db = getReadableDatabase();
        // Necessary process to get user info
        String[] projection = {
                NewHiresAndFiresTable.COL_USER_ID,
                NewHiresAndFiresTable.COL_FULL_NAME,
                NewHiresAndFiresTable.COL_POSITION,
                NewHiresAndFiresTable.COL_NEW_STATUS
        };
        String selection = NewHiresAndFiresTable.COL_EMPLOYEE_ID + "=?";
        String[] selectionArgs = {String.valueOf(employeeId)};
        Cursor cursor = db.query(
                NewHiresAndFiresTable.TABLE,       // The table to query
                projection,             // The array of columns to return (pass null to get all)
                selection,              // The columns for the WHERE clause
                selectionArgs,          // The values for the WHERE clause
                null,                   // don't group the rows
                null,                   // don't filter by row groups
                null                    // The sort order
        );
        long userId = 0;
        String name = "";
        String position = "";
        String newStatus;
        NewHiresAndFires user = null;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(NewHiresAndFiresTable.COL_USER_ID));
            name = cursor.getString(cursor.getColumnIndexOrThrow(NewHiresAndFiresTable.COL_FULL_NAME));
            position = cursor.getString(cursor.getColumnIndexOrThrow(NewHiresAndFiresTable.COL_POSITION));
            newStatus = cursor.getString(cursor.getColumnIndexOrThrow(NewHiresAndFiresTable.COL_NEW_STATUS));
            long timestamp = System.currentTimeMillis();
            // Create new user
            user = new NewHiresAndFires(userId, employeeId, name, position, newStatus, timestamp);
        }
        cursor.close();
        return user;
    }

    // Method to get user info using user ID
    public InventoryUser getUserByUserId(Long userId) {
        SQLiteDatabase db = getReadableDatabase();

        // Necessary process to get user info
        String[] projection = {
                UsersTable.COL_EMPLOYEE_ID,
                UsersTable.COL_FULL_NAME,
                UsersTable.COL_STATUS,
                UsersTable.COL_ROLE,
                UsersTable.COL_IS_ONLINE
        };

        String selection = UsersTable.COL_USER_ID + "=?";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = db.query(
                UsersTable.TABLE,       // The table to query
                projection,             // The array of columns to return (pass null to get all)
                selection,              // The columns for the WHERE clause
                selectionArgs,          // The values for the WHERE clause
                null,                   // don't group the rows
                null,                   // don't filter by row groups
                null                    // The sort order
        );

        String employeeId = "";
        String name = "";
        String role = "";
        String status = "";
        String isOnline = "";


        UserOnlineStatus onlineStatus = null;
        if (cursor.moveToFirst()) {
            employeeId = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_EMPLOYEE_ID)
            );
            role = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_ROLE)
            );
            name = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_FULL_NAME)
            );
            status = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_STATUS)
            );
            isOnline = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_IS_ONLINE)
            );

            onlineStatus = UserOnlineStatus.fromString(isOnline);
        }

        UserRole userRole = UserRole.fromString(role);
        // Create new user
        InventoryUser user = new InventoryUser(userId, employeeId, userRole, name, null, status, onlineStatus);

        cursor.close();
        return user;
    }

    // Accessor method to retrieve the number of online users
    public long getOnlineUsersCount() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Users with UserOnlineStatus of ONLINE
        String selection = UsersTable.COL_IS_ONLINE + " = ?";
        String[] selectionArgs = {String.valueOf(UserOnlineStatus.ONLINE.name())};

        return DatabaseUtils.queryNumEntries(db, UsersTable.TABLE,
                selection, selectionArgs);
    }

    // Accessor method to retrieve the number of newly hired employees needing account creation
    public long getNewHiresCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        // Users with NewHireFireStatus of NEW_HIRE
        String selection = NewHiresAndFiresTable.COL_NEW_STATUS + " = ?";
        String[] selectionArgs = {String.valueOf(NewHireFireStatus.NEW_HIRE.name())};
        return DatabaseUtils.queryNumEntries(db, NewHiresAndFiresTable.TABLE,
                selection, selectionArgs);
    }

    // Method to get the number of newly terminated users
    public long getNewFiresCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        // Users with NewHireFireStatus of NEW_FIRE
        String selection = NewHiresAndFiresTable.COL_NEW_STATUS + " = ?";
        String[] selectionArgs = {String.valueOf(NewHireFireStatus.NEW_FIRE.name())};
        return DatabaseUtils.queryNumEntries(db, NewHiresAndFiresTable.TABLE, selection, selectionArgs);
    }

    // method to delete NewHireFire
    public void deleteNewHireFire(NewHiresAndFires user) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(NewHiresAndFiresTable.TABLE, NewHiresAndFiresTable.COL_USER_ID + "=?",
                new String[]{String.valueOf(user.getNewHireFireId())});
    }

    // Method to update a user's online status
    public boolean updateUserOnlineStatus(InventoryUser user, UserOnlineStatus status) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(UsersTable.COL_IS_ONLINE, status.name());
        int rows = db.update(
                UsersTable.TABLE,
                values,
                UsersTable.COL_USER_ID + "=?",
                new String[]{String.valueOf(user.getId())}
        );
        return rows > 0;
    }

    // Method to update a user's role and permissions
    public boolean updateUserRole(InventoryUser user, UserRole role) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(UsersTable.COL_ROLE, role.name());
        int rows = db.update(
                UsersTable.TABLE,
                values,
                UsersTable.COL_USER_ID + "=?",
                new String[]{String.valueOf(user.getId())}
        );
        return rows > 0;
    }

    // Method to perform soft deletes on user accounts
    public boolean removeUser(InventoryUser user) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        long id = user.getId();
        // Soft delete the user account by setting the 'status' field to 'inactive'
        values.put(UsersTable.COL_STATUS, UserStatus.INACTIVE.name());

        // Update user's active status
        int rows = db.update(
                UsersTable.TABLE,
                values,
                UsersTable.COL_USER_ID + "=?",
                new String[]{String.valueOf(id)}
        );
        // Get user ID
        long userId = SessionManager.getUserId();
        if (userId != -1 && rows > 0) {
            // Log action
            logAction(
                    userId,                       // Who performed action
                    null,                         // Item on which action was performed
                    id,                           // Affected user ID
                    ActionType.DELETE_USER,       // Action performed
                    "User: " + user.getName() + ", Employee ID: " + user.getEmployeeId() + ", removed from inventory."
            );
        }

        // Delete newFire from NewHiresAndFiresTable
        NewHiresAndFires record = getNewHireFireByEmployeeId(user.getEmployeeId());
        if (record != null) {
            deleteNewHireFire(record);
        }
        return rows > 0;
    }

    // Method to get user's hashed password for login verification
    public String getPasswordHashByEmployeeId(String employeeId) {
        SQLiteDatabase db = getReadableDatabase();

        // Necessary process to get user's hashed password
        String[] projection = {
                UsersTable.COL_PASSWORD_HASH
        };

        // WHERE clause - using employeeId to retrieve the hashed password from db
        String selection = UsersTable.COL_EMPLOYEE_ID + "=?";
        String[] selectionArgs = {String.valueOf(employeeId)};

        Cursor cursor = db.query(
                UsersTable.TABLE,       // The table to query
                projection,             // The array of columns to return (pass null to get all)
                selection,              // The columns for the WHERE clause
                selectionArgs,          // The values for the WHERE clause
                null,                   // don't group the rows
                null,                   // don't filter by row groups
                null                    // The sort order
        );

        // String to hold the user's hashed password
        String passwordHash = "";

        if (cursor.moveToFirst()) {
            passwordHash = cursor.getString(
                    cursor.getColumnIndexOrThrow(UsersTable.COL_PASSWORD_HASH)
            );
        }

        cursor.close();
        // Return hashed password
        return passwordHash;
    }

    // Method to create a new notification
    public void createNotification(long itemId, String title, String message) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        // Set notification item ID
        values.put(NotificationsTable.COL_ITEM_ID, itemId);
        // Set notification title
        values.put(NotificationsTable.COL_TITLE, title);
        // Set notification message
        values.put(NotificationsTable.COL_MESSAGE, message);
        // Set notification as unread by default
        values.put(NotificationsTable.COL_IS_READ, 0);
        // Set notification timestamp
        values.put(NotificationsTable.COL_TIMESTAMP, System.currentTimeMillis());
        // Insert notification into database
        db.insert(NotificationsTable.TABLE, null, values);
    }

    // Method to get all notifications
    public List<Notifications> getAllNotifications(NotificationFilter filter) {
        SQLiteDatabase db = getReadableDatabase();

        // Define a projection that specifies which columns from the NotificationsTable
        // will be used with read query.
        String[] projection = {
                NotificationsTable.COL_NOTIFICATION_ID,
                NotificationsTable.COL_ITEM_ID,
                NotificationsTable.COL_TITLE,
                NotificationsTable.COL_MESSAGE,
                NotificationsTable.COL_IS_READ,
                NotificationsTable.COL_TIMESTAMP
        };

        Integer isReadValue = NotificationFilter.filterToStatus(filter);

        // WHERE clause - using filter to select only selected notifications
        String selection = null;
        String[] selectionArgs = null;

        // Only apply a WHERE clause if we aren't looking for ALL
        if (filter != NotificationFilter.ALL) {
            selection = NotificationsTable.COL_IS_READ + "=?";
            selectionArgs = new String[]{ String.valueOf(NotificationFilter.filterToStatus(filter)) };
        }

        // Sort results in ascending alphabetic order in the resulting Cursor
        String sortOrder =
                NotificationsTable.COL_TIMESTAMP + " ASC";

        Cursor cursor = db.query(
                NotificationsTable.TABLE,   // The table to query
                projection,             // The array of columns to return (pass null to get all)
                selection,              // The columns for the WHERE clause,
                selectionArgs,          // The values for the WHERE clause
                null,                   // don't group the rows
                null,                   // don't filter by row groups
                sortOrder               // The sort order
        );

        // List to hold notifications
        List<Notifications> notifications = new ArrayList<>();

        // Get notification details
        while (cursor.moveToNext()) {
            // Get notification id
            long id = cursor.getLong(
                    cursor.getColumnIndexOrThrow(NotificationsTable.COL_NOTIFICATION_ID));
            // Get the itemID
            long itemId = cursor.getLong(
                    cursor.getColumnIndexOrThrow(NotificationsTable.COL_ITEM_ID));
            // Get notification title
            String title = cursor.getString(
                    cursor.getColumnIndexOrThrow(NotificationsTable.COL_TITLE));
            // Get notification message
            String message = cursor.getString(
                    cursor.getColumnIndexOrThrow(NotificationsTable.COL_MESSAGE));
            // Get notification read status
            int isRead = cursor.getInt(
                    cursor.getColumnIndexOrThrow(NotificationsTable.COL_IS_READ));
            // Get notification timestamp
            long timestamp = cursor.getLong(
                    cursor.getColumnIndexOrThrow(NotificationsTable.COL_TIMESTAMP));

            boolean isReadBool;
            isReadBool = isRead != 0;

            // Add notification details to notifications list
            notifications.add(new Notifications(id, itemId, title, message, isReadBool, timestamp));
        }

        cursor.close();
        return notifications;
    }

    // Method to update notification read status
    public void updateNotification(Notifications notification) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(NotificationsTable.COL_IS_READ, notification.isRead() ? 1 : 0);
        // Update notification
        db.update(NotificationsTable.TABLE, values, NotificationsTable.COL_NOTIFICATION_ID + "=?",
                new String[]{String.valueOf(notification.getId())});
    }

    // Method to sync low stock notifications
    public void syncLowStockNotifications() {
        SQLiteDatabase db = getWritableDatabase();

        // Use a raw query to force the numeric comparison
        String rawQuery = "SELECT * FROM " + InventoryTable.TABLE +
                " WHERE " + InventoryTable.COL_QUANTITY + " <= " + lowStockThreshold;

        Cursor cursor = db.rawQuery(rawQuery, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long itemId = cursor.getLong(cursor.getColumnIndexOrThrow(InventoryTable.COL_ITEM_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(InventoryTable.COL_TITLE));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow(InventoryTable.COL_QUANTITY));

                // Log to see if we even found an item
                Log.d("SYNC_DEBUG", "Found low stock item: " + title);

                if (!hasRecentNotification(itemId)) {
                    createNotification(itemId, "Low Stock Alert",
                            title + " only has " + quantity + " units in stock.");
                }
            } while (cursor.moveToNext());
        } else {
            Log.d("SYNC_DEBUG", "No low stock items found in DB.");
        }

        cursor.close();
    }

    // Method to check if a notification already exists for this item
    private boolean hasRecentNotification(long itemId) {
        SQLiteDatabase db = getReadableDatabase();

        // Calculate the cutoff point (one week ago)
        long oneWeekAgo = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000);

        // Update selection to only look for notifications within the last week
        String selection = NotificationsTable.COL_ITEM_ID + "=? AND " +
                NotificationsTable.COL_TIMESTAMP + " >= ?";
        String[] selectionArgs = {String.valueOf(itemId), String.valueOf(oneWeekAgo)};

        Cursor cursor = db.query(
                NotificationsTable.TABLE,
                new String[]{NotificationsTable.COL_TIMESTAMP},
                selection,
                selectionArgs,
                null, null, null
        );

        boolean exists = (cursor != null && cursor.getCount() > 0);
        cursor.close();

        return exists;
    }

    // Method to create a new shipment
    public void createShipment(long itemId, String title) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        // Set shipment ID
        values.put(ShipmentsTable.COL_SHIPMENT_ID, itemId);
        // Set shipment title
        values.put(ShipmentsTable.COL_TITLE, title);
        // Set status to PENDING by default
        values.put(ShipmentsTable.COL_SHIPMENT_STATUS, ShipmentFilter.PENDING.name());
        // Set shipment order timestamp
        values.put(ShipmentsTable.COL_ORDERED, System.currentTimeMillis());
        // Insert shipment into database
        db.insert(ShipmentsTable.TABLE, null, values);
    }

    // Method to get all shipments
    public List<Shipments> getAllShipments(ShipmentFilter filter) {
        SQLiteDatabase db = getReadableDatabase();

        // Define a projection that specifies which columns from the ShipmentsTable
        // will be used with read query.
        String[] projection = {
                ShipmentsTable.COL_SHIPMENT_ID,
                ShipmentsTable.COL_TITLE,
                ShipmentsTable.COL_SHIPMENT_STATUS,
                ShipmentsTable.COL_ORDERED,
                ShipmentsTable.COL_COMPLETED
        };

        // WHERE clause - using filter to select only selected shipments
        String selection = ShipmentsTable.COL_SHIPMENT_STATUS + "=?";
        String[] selectionArgs = new String[]{ String.valueOf(filter) };


        // Sort results in descending order
        String sortOrder =
                ShipmentsTable.COL_ORDERED + " DESC";

        Cursor cursor = db.query(
                ShipmentsTable.TABLE,   // The table to query
                projection,             // The array of columns to return (pass null to get all)
                selection,              // The columns for the WHERE clause,
                selectionArgs,          // The values for the WHERE clause
                null,                   // don't group the rows
                null,                   // don't filter by row groups
                sortOrder               // The sort order
        );

        // List to hold shipments
        List<Shipments> shipments = new ArrayList<>();

        // Get shipment details
        while (cursor.moveToNext()) {
            // Get shipment id
            long id = cursor.getLong(
                    cursor.getColumnIndexOrThrow(ShipmentsTable.COL_SHIPMENT_ID));
            // Get shipment title
            String title = cursor.getString(
                    cursor.getColumnIndexOrThrow(ShipmentsTable.COL_TITLE));
            // Get shipment status
            String status = cursor.getString(
                    cursor.getColumnIndexOrThrow(ShipmentsTable.COL_SHIPMENT_STATUS));
            // Get shipment timestamp
            long timestamp = cursor.getLong(
                    cursor.getColumnIndexOrThrow(ShipmentsTable.COL_ORDERED));
            // Get shipment completion timestamp
            long completion = cursor.getLong(
                    cursor.getColumnIndexOrThrow(ShipmentsTable.COL_COMPLETED));

            ShipmentFilter shipmentStatus = ShipmentFilter.fromString(status);

            // Add shipment details to shipments list
            shipments.add(new Shipments(id, title, shipmentStatus, timestamp, completion));
        }

        cursor.close();
        return shipments;
    }

    // Method to remove notifications
    public void removeNotifications(Notifications notification) {
        SQLiteDatabase db = getWritableDatabase();
        // Remove selected notification
        db.delete(NotificationsTable.TABLE, NotificationsTable.COL_NOTIFICATION_ID + "=?",
                new String[]{String.valueOf(notification.getId())});
    }

    // Method to update shipment status
    public void updateShipment(Shipments shipment, ShipmentFilter status) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(ShipmentsTable.COL_SHIPMENT_STATUS, status.name());
        // Update shipment
        db.update(ShipmentsTable.TABLE, values, ShipmentsTable.COL_SHIPMENT_ID + "=?",
                new String[]{String.valueOf(shipment.getShipmentId())});
    }

    // Method to remove shipments
    public void removeShipments(Shipments shipment) {
        SQLiteDatabase db = getWritableDatabase();
        // Remove selected shipment
        db.delete(ShipmentsTable.TABLE, ShipmentsTable.COL_SHIPMENT_ID + "=?",
                new String[]{String.valueOf(shipment.getShipmentId())});
    }

    // Method to check if SMS alerts are enabled
    public void checkAndSendSmsAlert(String itemName, int quantity) {
        // Get user's preferences
        SharedPreferences prefs = mContext.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        // Check if SMS alerts are enabled
        boolean userOptedIn = prefs.getBoolean("sms_enabled", false);
        // Get the user's phone number
        String phone = prefs.getString("user_phone", "");

        // Check system permission
        boolean hasSystemPermission = ContextCompat.checkSelfPermission(mContext,
                Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;

        // Check if all conditions are met and send SMS alert
        if (userOptedIn && hasSystemPermission && !phone.isEmpty() && quantity <= lowStockThreshold) {
            String alertMsg = "LOW STOCK: " + itemName + " is down to " + quantity + " units.";
            sendSms(phone, alertMsg);
        }

        // Sync low stock notifications
        syncLowStockNotifications();
    }

    // Method to send SMS alert
    private void sendSms(String phoneNumber, String message) {
        try {
            // Create an instance of SmsManager
            SmsManager smsManager;
            // Check system permission
            smsManager = mContext.getSystemService(SmsManager.class);

            // Send the SMS message
            if (smsManager != null) {
                smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            }
        }
        // Handle exceptions
        catch (Exception e) {
            // Use exception to prevent crashes
            Log.e("SMS_ERROR", "Failed to send SMS", e);
        }
    }

    // Ensure test account is deleted if debug session is not ended by logging out
    public void resetTestAccount() {
        SQLiteDatabase db = getWritableDatabase();

        // Delete test account
        int rowsDeleted = db.delete(
                UsersTable.TABLE,
                UsersTable.COL_EMPLOYEE_ID + " = ?",
                new String[]{"createAccountTest"}
        );

        // Log whether test account was deleted
        if (rowsDeleted > 0) {
            Log.d("DEBUG_CLEANUP", "Stale test account found and removed.");
        } else {
            Log.d("DEBUG_CLEANUP", "No test account existed; nothing to clean.");
        }
    }

    // Method to get all inventory audit actions from the last week
    public List<AuditLogs> getInventoryAuditLogs() {
        SQLiteDatabase db = getReadableDatabase();

        // Define a projection that specifies which columns from the AuditLogsTable
        // will be used with read query.
        String[] projection = {
                AuditLogsTable.COL_LOG_ID,
                AuditLogsTable.COL_USER_ID,
                AuditLogsTable.COL_ACTION,
                AuditLogsTable.COL_ACTION_DESCRIPTION,
                AuditLogsTable.COL_ITEM_ID,
                AuditLogsTable.COL_TIMESTAMP
        };

        // Calculate the cutoff point (one week ago)
        long oneWeekAgo = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000);

        // WHERE clause - using filter to select only selected shipments
        String selection = AuditLogsTable.COL_TIMESTAMP + " >= ?";
        String[] selectionArgs = new String[]{ String.valueOf(oneWeekAgo) };


        // Sort results in descending order
        String sortOrder =
                AuditLogsTable.COL_TIMESTAMP + " DESC";

        Cursor cursor = db.query(
                AuditLogsTable.TABLE,   // The table to query
                projection,             // The array of columns to return (pass null to get all)
                selection,              // The columns for the WHERE clause,
                selectionArgs,          // The values for the WHERE clause
                null,                   // don't group the rows
                null,                   // don't filter by row groups
                sortOrder               // The sort order
        );

        // List to hold shipments
        List<AuditLogs> inventoryActions = new ArrayList<>();

        // Get shipment details
        while (cursor.moveToNext()) {
            // Get audit log id
            long id = cursor.getLong(
                    cursor.getColumnIndexOrThrow(AuditLogsTable.COL_LOG_ID));
            // Get user id
            long userId = cursor.getLong(
                    cursor.getColumnIndexOrThrow(AuditLogsTable.COL_USER_ID));
            // Get affected user id
            long affectedUserId = cursor.getLong(
                    cursor.getColumnIndexOrThrow(AuditLogsTable.COL_AFFECTED_USER_ID));
            // Get action
            String action = cursor.getString(
                    cursor.getColumnIndexOrThrow(AuditLogsTable.COL_ACTION));
            // Get action description
            String description = cursor.getString(
                    cursor.getColumnIndexOrThrow(AuditLogsTable.COL_ACTION_DESCRIPTION));
            // Get item id
            long itemId = cursor.getLong(
                    cursor.getColumnIndexOrThrow(AuditLogsTable.COL_ITEM_ID));
            // Get timestamp
            long timestamp = cursor.getLong(
                    cursor.getColumnIndexOrThrow(AuditLogsTable.COL_TIMESTAMP));

            // Add shipment details to shipments list
            inventoryActions.add(new AuditLogs(id, userId, affectedUserId, action, description, timestamp, itemId));
        }

        cursor.close();
        return inventoryActions;
    }

    // Method to get the number of recent audit log/inventory actions
    public long getRecentAuditLogCount() {
        SQLiteDatabase db = getReadableDatabase();
        // Calculate the cutoff point (one week ago)
        long oneWeekAgo = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000);
        // WHERE clause - using onWeekAgo to select only recent inventory actions
        String selection = AuditLogsTable.COL_TIMESTAMP + " >= ?";
        String[] selectionArgs = new String[]{ String.valueOf(oneWeekAgo) };

        return DatabaseUtils.queryNumEntries(db, AuditLogsTable.TABLE,
                selection, selectionArgs);
    }

    // Method to undo inventory action based on audit log information
    public void undoInventoryAction(AuditLogs auditLog) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        String action = auditLog.getAuditAction();
        Long itemId = auditLog.getAuditLogItemId();
        Long affectedUserId = auditLog.getAffectedUserId();
        ActionType auditAction = ActionType.fromString(action);
        String description = auditLog.getAuditLogDescription();
        long userId = SessionManager.getUserId();

        // Only implemented some of these as they are optional additions
        switch (auditAction) {
            case CREATE_ITEM:
                // Delete new item from inventory
                removeItem(itemId);
                break;
            case UPDATE_ITEM:
                // Call updateItem method if desired, or create a new method to handle this case
                break;
            case DELETE_ITEM:
                // Revert item's active status to true
                values.put(InventoryTable.COL_MODIFIED, System.currentTimeMillis());
                values.put(InventoryTable.COL_IS_ACTIVE, 1);
                int rows1 = db.update(
                        InventoryTable.TABLE,
                        values,
                        InventoryTable.COL_ITEM_ID + "=?",
                        new String[]{String.valueOf(itemId)}
                );
                break;
            case ACTIVATE_USER:
                // Revert user's active status to PENDING
                values.put(UsersTable.COL_STATUS, UserStatus.PENDING.name());
                int rows2 = db.update(
                        UsersTable.TABLE,
                        values,
                        UsersTable.COL_USER_ID + "=?",
                        new String[]{String.valueOf(affectedUserId)}
                );
                break;
            case CREATE_USER:
                // Set user's active status to INACTIVE
                values.put(UsersTable.COL_STATUS, UserStatus.INACTIVE.name());
                int rows3 = db.update(
                        UsersTable.TABLE,
                        values,
                        UsersTable.COL_USER_ID + "=?",
                        new String[]{String.valueOf(affectedUserId)}
                );
                break;
            case DELETE_USER:
                // Revert user's active status to ACTIVE
                values.put(UsersTable.COL_STATUS, UserStatus.ACTIVE.name());
                int rows4 = db.update(
                        UsersTable.TABLE,
                        values,
                        UsersTable.COL_USER_ID + "=?",
                        new String[]{String.valueOf(affectedUserId)}
                );
                break;
            case UPDATE_QUANTITY:
                // Call update quantity method if desired
                break;
            case UPDATE_LOCATION:
                // Call update location method if desired
                break;
            default:
                logger.error("Unknown audit action: {}", auditAction);
                break;
        }
        // Log action
        logAction(
                userId,                       // Who performed action
                itemId,                         // Item on which action was performed
                affectedUserId,               // Affected user ID
                ActionType.ACTION_REVERSED,   // Action performed
                "Audit Log Action Reversed: " + auditAction + ", " + description
        );
    }
}