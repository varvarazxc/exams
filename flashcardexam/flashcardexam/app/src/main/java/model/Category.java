package com.example.flashcardexam.model;

public enum Category {
    PSYCHOLOGY("Психология"),
    PROGRAMMING("Программирование"),
    GEOGRAPHY("География");

    private String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}