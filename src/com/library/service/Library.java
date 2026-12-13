package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.util.ArrayList;
import java.util.List;

public class Library {
    private final ArrayList<LibraryItem> items = new ArrayList<>();
    private int nextId = 1;

    public Book addBook(String title, String author, int year, String genre) {
        Book book = new Book(nextId, title, author, year, genre); // validates
        nextId++;
        items.add(book);
        return book;
    }

    public Magazine addMagazine(String title, int year, int issueNumber) {
        Magazine magazine = new Magazine(nextId, title, year, issueNumber); // validates
        nextId++;
        items.add(magazine);
        return magazine;
    }

    public boolean remove(int id) {
        LibraryItem item = findById(id);
        return item != null && items.remove(item);
    }

    public boolean updateBook(int id, String title, String author, int year, String genre) {
        LibraryItem item = findById(id);
        if (!(item instanceof Book)) {
            return false;
        }
        new Book(0, title, author, year, genre); // validate everything before changing anything
        Book book = (Book) item;
        book.setTitle(title);
        book.setAuthor(author);
        book.setYear(year);
        book.setGenre(genre);
        return true;
    }

    public boolean updateMagazine(int id, String title, int year, int issueNumber) {
        LibraryItem item = findById(id);
        if (!(item instanceof Magazine)) {
            return false;
        }
        new Magazine(0, title, year, issueNumber); // validate first
        Magazine magazine = (Magazine) item;
        magazine.setTitle(title);
        magazine.setYear(year);
        magazine.setIssueNumber(issueNumber);
        return true;
    }

    public LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }


    public List<LibraryItem> getAll() {
        return new ArrayList<>(items);
    }

    public List<LibraryItem> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        String k = keyword.trim().toLowerCase();
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items) {
            boolean match = item.getTitle().toLowerCase().contains(k);
            if (!match && item instanceof Book) {
                match = ((Book) item).getAuthor().toLowerCase().contains(k);
            }
            if (match) {
                result.add(item);
            }
        }
        return result;
    }
}
