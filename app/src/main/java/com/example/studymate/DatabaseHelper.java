package com.example.studymate;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    public static final String DATABASE_NAME = "StudyMate.db";
    public static final int DATABASE_VERSION = 1;

    // Table: Users
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";

    // Table: Tasks
    public static final String TABLE_TASKS = "tasks";
    public static final String COLUMN_TASK_ID = "id";
    public static final String COLUMN_TASK_TITLE = "title";
    public static final String COLUMN_TASK_SUBJECT = "subject";
    public static final String COLUMN_TASK_DUEDATE = "due_date";
    public static final String COLUMN_TASK_TIME = "due_time";
    public static final String COLUMN_TASK_PRIORITY = "priority";
    public static final String COLUMN_TASK_IS_COMPLETED = "is_completed";
    public static final String COLUMN_TASK_USER_ID = "user_id";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_NAME + " TEXT,"
                + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
                + COLUMN_USER_PASSWORD + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create Tasks Table
        String CREATE_TASKS_TABLE = "CREATE TABLE " + TABLE_TASKS + "("
                + COLUMN_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TASK_TITLE + " TEXT,"
                + COLUMN_TASK_SUBJECT + " TEXT,"
                + COLUMN_TASK_DUEDATE + " TEXT,"
                + COLUMN_TASK_TIME + " TEXT,"
                + COLUMN_TASK_PRIORITY + " TEXT,"
                + COLUMN_TASK_IS_COMPLETED + " INTEGER DEFAULT 0,"
                + COLUMN_TASK_USER_ID + " INTEGER,"
                + "FOREIGN KEY(" + COLUMN_TASK_USER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE" + ")"; // Added ON DELETE CASCADE
        db.execSQL(CREATE_TASKS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ============== USER OPERATIONS ==============

    public boolean addUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, name);
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public String checkUserDetailed(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String result;
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_PASSWORD}, COLUMN_USER_EMAIL + " = ?", new String[]{email}, null, null, null);
            if (cursor == null || cursor.getCount() == 0) {
                result = "no_user";
            } else {
                cursor.moveToFirst();
                String storedPassword = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD));
                if (storedPassword != null && storedPassword.equals(password)) {
                    result = "success";
                } else {
                    result = "wrong_password";
                }
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return result;
    }

    public int getUserId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        int userId = -1;
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID}, COLUMN_USER_EMAIL + " = ?", new String[]{email}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return userId;
    }

    /**
     * Get user name by user ID
     * @param userId The ID of the user
     * @return The user's name, or null if not found
     */
    public String getUserName(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String userName = null;
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_NAME},
                    COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)},
                    null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                userName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME));
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return userName;
    }

    /**
     * Get user email by user ID
     * @param userId The ID of the user
     * @return The user's email, or null if not found
     */
    public String getUserEmail(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String userEmail = null;
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_EMAIL},
                    COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)},
                    null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL));
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return userEmail;
    }

    /**
     * Updates the user's name in the database.
     * @param userId The ID of the user to update.
     * @param newName The new name for the user.
     * @return True if the update was successful, false otherwise.
     */
    public boolean updateUserName(int userId, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, newName);
        int rowsAffected = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
        return rowsAffected > 0;
    }

    /**
     * Updates the user's email in the database.
     * @param userId The ID of the user to update.
     * @param newEmail The new email for the user.
     * @return True if the update was successful, false otherwise.
     */
    public boolean updateUserEmail(int userId, String newEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_EMAIL, newEmail);
        int rowsAffected = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
        return rowsAffected > 0;
    }

    /**
     * Updates the user's password in the database.
     * @param userId The ID of the user to update.
     * @param newPassword The new password for the user.
     * @return True if the update was successful, false otherwise.
     */
    public boolean updateUserPassword(int userId, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_PASSWORD, newPassword);
        int rowsAffected = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
        return rowsAffected > 0;
    }

    // ============== TASK OPERATIONS ==============

    public boolean addTask(String title, String subject, String dueDate, String dueTime, String priority, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TASK_TITLE, title);
        values.put(COLUMN_TASK_SUBJECT, subject);
        values.put(COLUMN_TASK_DUEDATE, dueDate);
        values.put(COLUMN_TASK_TIME, dueTime);
        values.put(COLUMN_TASK_PRIORITY, priority);
        values.put(COLUMN_TASK_USER_ID, userId);
        values.put(COLUMN_TASK_IS_COMPLETED, 0);
        long result = db.insert(TABLE_TASKS, null, values);
        db.close();
        return result != -1;
    }

    /**
     * Retrieves all tasks for a specific user.
     * @param userId The ID of the user.
     * @return A list of all tasks for that user, ordered by due date.
     */
    public List<Task> getAllTasks(int userId) {
        List<Task> taskList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Query to get all tasks for the given user, ordered by due date
        // Use a proper WHERE clause for user_id
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TASKS + " WHERE " + COLUMN_TASK_USER_ID + " = ? ORDER BY " + COLUMN_TASK_DUEDATE + " ASC, " + COLUMN_TASK_TIME + " ASC", new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TASK_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_TITLE));
                String subject = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_SUBJECT));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_DUEDATE));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_TIME));
                String priority = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_PRIORITY));
                boolean isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TASK_IS_COMPLETED)) == 1;

                Task task = new Task(id, title, subject, date, time, priority, isCompleted);
                task.setUserId(userId);
                taskList.add(task);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return taskList;
    }


    /**
     * Retrieves all tasks for a specific user on a given date.
     * @param userId     The ID of the user.
     * @param dateString The date to search for, formatted as "yyyy-MM-dd".
     * @return A list of tasks for that day.
     */
    public List<Task> getTasksByDateString(int userId, String dateString) {
        List<Task> taskList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        String selection = COLUMN_TASK_USER_ID + " = ? AND " + COLUMN_TASK_DUEDATE + " = ?";
        String[] selectionArgs = {String.valueOf(userId), dateString};

        try {
            // Order by time to display tasks chronologically for the day
            cursor = db.query(TABLE_TASKS, null, selection, selectionArgs, null, null, COLUMN_TASK_TIME + " ASC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TASK_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_TITLE));
                    String subject = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_SUBJECT));
                    String dueDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_DUEDATE));
                    String dueTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_TIME));
                    String priority = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_PRIORITY));
                    boolean isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TASK_IS_COMPLETED)) == 1;

                    Task task = new Task(id, title, subject, dueDate, dueTime, priority, isCompleted);
                    task.setUserId(userId);
                    taskList.add(task);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return taskList;
    }

    /**
     * Updates an existing task in the database.
     * @param task The task object containing updated information.
     * @return The number of rows affected.
     */
    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TASK_TITLE, task.getTitle());
        values.put(COLUMN_TASK_SUBJECT, task.getSubject());
        values.put(COLUMN_TASK_DUEDATE, task.getDate());
        values.put(COLUMN_TASK_TIME, task.getTime());
        values.put(COLUMN_TASK_PRIORITY, task.getPriority());
        values.put(COLUMN_TASK_IS_COMPLETED, task.isCompleted() ? 1 : 0);
        // Assuming COLUMN_TASK_USER_ID is not changed during an update

        int rows = db.update(TABLE_TASKS, values, COLUMN_TASK_ID + " = ?", new String[]{String.valueOf(task.getId())});
        db.close();
        return rows;
    }


    public int updateTaskStatus(int taskId, boolean isCompleted) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TASK_IS_COMPLETED, isCompleted ? 1 : 0);
        int rows = db.update(TABLE_TASKS, values, COLUMN_TASK_ID + " = ?", new String[]{String.valueOf(taskId)});
        db.close();
        return rows;
    }

    public void deleteTask(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TASKS, COLUMN_TASK_ID + " = ?", new String[]{String.valueOf(taskId)});
        db.close();
    }

    // ============== STATISTICS ==============

    public int getTasksCount(int userId, String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query;
        String[] selectionArgs = {String.valueOf(userId)};

        switch (status.toLowerCase()) {
            case "completed":
                query = "SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE " + COLUMN_TASK_USER_ID + " = ? AND " + COLUMN_TASK_IS_COMPLETED + " = 1";
                break;
            case "pending":
                query = "SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE " + COLUMN_TASK_USER_ID + " = ? AND " + COLUMN_TASK_IS_COMPLETED + " = 0";
                break;
            default: // "total"
                query = "SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE " + COLUMN_TASK_USER_ID + " = ?";
                break;
        }

        Cursor cursor = db.rawQuery(query, selectionArgs);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        db.close();
        return count;
    }

    /**
     * Retrieves tasks for a specific user that are not yet completed and due in the future.
     * This is useful for the Planner fragment to show upcoming tasks.
     * @param userId The ID of the user.
     * @param currentDate The current date in "yyyy-MM-dd" format.
     * @return A list of future pending tasks.
     */
    public List<Task> getUpcomingPendingTasks(int userId, String currentDate) {
        List<Task> taskList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        String selection = COLUMN_TASK_USER_ID + " = ? AND " + COLUMN_TASK_IS_COMPLETED + " = 0 AND " + COLUMN_TASK_DUEDATE + " >= ?";
        String[] selectionArgs = {String.valueOf(userId), currentDate};

        try {
            cursor = db.query(TABLE_TASKS, null, selection, selectionArgs, null, null, COLUMN_TASK_DUEDATE + " ASC, " + COLUMN_TASK_TIME + " ASC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TASK_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_TITLE));
                    String subject = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_SUBJECT));
                    String dueDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_DUEDATE));
                    String dueTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_TIME));
                    String priority = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_PRIORITY));
                    boolean isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TASK_IS_COMPLETED)) == 1;

                    Task task = new Task(id, title, subject, dueDate, dueTime, priority, isCompleted);
                    task.setUserId(userId);
                    taskList.add(task);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return taskList;
    }
}