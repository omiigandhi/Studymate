package com.example.studymate;

import java.io.Serializable; // Implement Serializable for passing via Intent

public class Task implements Serializable {
    private int id;
    private String title;
    private String subject;
    private String date;
    private String time;
    private String priority;
    private boolean isCompleted;
    private int userId; // To link task to a user

    public Task(int id, String title, String subject, String date, String time, String priority, boolean isCompleted) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.date = date;
        this.time = time;
        this.priority = priority;
        this.isCompleted = isCompleted;
    }

    // Constructor without ID for new tasks
    public Task(String title, String subject, String date, String time, String priority, boolean isCompleted, int userId) {
        this.title = title;
        this.subject = subject;
        this.date = date;
        this.time = time;
        this.priority = priority;
        this.isCompleted = isCompleted;
        this.userId = userId;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubject() {
        return subject;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getPriority() {
        return priority;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public int getUserId() {
        return userId;
    }

    // Setters (if you need to modify task properties after creation)
    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}