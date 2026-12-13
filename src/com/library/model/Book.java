package com.library.model;

public class Book extends LibraryItem implements Borrowable {
    private String author;
    private String genre;
    private boolean borrowed;
    private String borrower;

    public Book(int id, String title, String author, int year, String genre) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
    }

    public String getAuthor() {
        return author;
    }

    public final void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public String getGenre() {
        return genre;
    }

    public final void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    public String getBorrower() {
        return borrower;
    }

    @Override
    public void borrow(String name) {
        if (borrowed) {
            throw new IllegalStateException("This book is already borrowed.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        borrowed = true;
        borrower = name.trim();
    }

    @Override
    public void returnItem() {
        if (!borrowed) {
            throw new IllegalStateException("This book is not borrowed.");
        }
        borrowed = false;
        borrower = null;
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    @Override
    public String getDetails() {
        return "Book #" + getId()
                + "\nTitle: " + getTitle()
                + "\nAuthor: " + author
                + "\nYear: " + getYear()
                + "\nGenre: " + genre
                + "\nStatus: " + (borrowed ? "Borrowed by " + borrower : "Available");
    }

    @Override
    public String toString() {
        return "Book[id=" + getId() + ", title=" + getTitle() + ", author=" + author
                + ", year=" + getYear() + ", genre=" + genre + ", borrowed=" + borrowed + "]";
    }
}

