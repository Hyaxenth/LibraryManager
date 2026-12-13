package com.library.model;

import java.time.Year;

public abstract class LibraryItem {
    public static final int MIN_YEAR = 1450;

    private final int id;
    private String title;
    private int year;

    protected LibraryItem(int id, String title, int year) {
        this.id = id;
        setTitle(title);
        setYear(year);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public final void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public int getYear() {
        return year;
    }

    public final void setYear(int year) {
        int current = Year.now().getValue();
        if (year < MIN_YEAR || year > current) {
            throw new IllegalArgumentException(
                    "Year must be a whole number between " + MIN_YEAR + " and " + current + ".");
        }
        this.year = year;
    }

    public abstract String getDetails();

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + ", title=" + title + ", year=" + year + "]";
    }
}
