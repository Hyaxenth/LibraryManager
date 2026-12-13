package com.library.model;

public class Magazine extends LibraryItem implements Borrowable {
    private int issueNumber;
    private boolean borrowed;
    private String borrower;

    public Magazine(int id, String title, int year, int issueNumber) {
        super(id, title, year);
        setIssueNumber(issueNumber);
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public final void setIssueNumber(int issueNumber) {
        if (issueNumber < 1) {
            throw new IllegalArgumentException("Issue number must be a whole number of 1 or more.");
        }
        this.issueNumber = issueNumber;
    }

    public String getBorrower() {
        return borrower;
    }

    @Override
    public void borrow(String name) {
        if (borrowed) {
            throw new IllegalStateException("This magazine is already borrowed.");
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
            throw new IllegalStateException("This magazine is not borrowed.");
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
        return "Magazine #" + getId()
                + "\nTitle: " + getTitle()
                + "\nYear: " + getYear()
                + "\nIssue: " + issueNumber
                + "\nStatus: " + (borrowed ? "Borrowed by " + borrower : "Available");
    }

    @Override
    public String toString() {
        return "Magazine[id=" + getId() + ", title=" + getTitle() + ", year=" + getYear()
                + ", issue=" + issueNumber + ", borrowed=" + borrowed + "]";
    }
}
