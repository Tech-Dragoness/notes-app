package com.example.notesapp;

public class Note {
    private int id;
    private String text;
    private long reminderTime;  // New field for reminder time (in milliseconds)

    // Updated constructor with reminderTime
    public Note(int id, String text, long reminderTime) {
        this.id = id;
        this.text = text;
        this.reminderTime = reminderTime;  // Initialize reminderTime
    }

    // Getters for all the fields
    public int getId() {
        return id;
    }

    public String getText() {
        return text;
    }

}
