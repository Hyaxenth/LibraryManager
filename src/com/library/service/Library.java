package com.library.service;

import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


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


    public void saveToFile(File file) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            for (LibraryItem item : items) {
                if (item instanceof Book) {
                    Book b = (Book) item;
                    out.println(String.join(",", "BOOK", csv(b.getTitle()), csv(b.getAuthor()),
                            String.valueOf(b.getYear()), csv(b.getGenre()), "",
                            String.valueOf(b.isBorrowed()), csv(b.getBorrower())));
                } else if (item instanceof Magazine) {
                    Magazine m = (Magazine) item;
                    out.println(String.join(",", "MAGAZINE", csv(m.getTitle()), "",
                            String.valueOf(m.getYear()), "", String.valueOf(m.getIssueNumber()),
                            String.valueOf(m.isBorrowed()), csv(m.getBorrower())));
                }
            }
            if (out.checkError()) {
                throw new IOException("Could not write to the file.");
            }
        }
    }


    public void loadFromFile(File file) throws IOException {
        List<LibraryItem> loaded = new ArrayList<>();
        int id = 1;
        int lineNumber = 0;
        try (Scanner in = new Scanner(file)) {
            while (in.hasNextLine()) {
                String line = in.nextLine();
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    List<String> f = parseCsvLine(line);
                    if (f.size() != 8) {
                        throw new IllegalArgumentException("expected 8 fields but found " + f.size());
                    }
                    int year = Integer.parseInt(f.get(3).trim());
                    boolean borrowed = Boolean.parseBoolean(f.get(6).trim());
                    LibraryItem item;
                    if (f.get(0).equals("BOOK")) {
                        item = new Book(id, f.get(1), f.get(2), year, f.get(4));
                    } else if (f.get(0).equals("MAGAZINE")) {
                        item = new Magazine(id, f.get(1), year, Integer.parseInt(f.get(5).trim()));
                    } else {
                        throw new IllegalArgumentException("unknown type \"" + f.get(0) + "\"");
                    }
                    if (borrowed) {
                        ((Borrowable) item).borrow(f.get(7));
                    }
                    loaded.add(item);
                    id++;
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Line " + lineNumber + ": " + ex.getMessage());
                }
            }
        }
        items.clear();
        items.addAll(loaded);
        nextId = id;
    }

    private static String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else if (c == '"') {
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}