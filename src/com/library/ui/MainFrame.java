package com.library.ui;

import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {"ID", "Title", "Author", "Year", "Genre", "Status"};
    private static final String[] GENRES =
            {"Fiction", "Non-fiction", "Science", "Fantasy", "Mystery", "History", "Biography", "Other"};

    private final Library library = new Library();

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return (column == 0 || column == 3) ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Book", "Magazine"});
    private final JTextField titleField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JComboBox<String> genreCombo = new JComboBox<>(GENRES);
    private final JTextField issueField = new JTextField();
    private final JTextField searchField = new JTextField(20);

    public MainFrame() {
        super("Personal Library Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        setJMenuBar(buildMenuBar());

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        updateFormState();
        refreshTable();
    }



    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem loadItem = new JMenuItem("Load");
        JMenuItem exitItem = new JMenuItem("Exit");
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        saveItem.addActionListener(e -> saveLibrary());
        loadItem.addActionListener(e -> loadLibrary());
        exitItem.addActionListener(e -> System.exit(0));
        return menuBar;
    }

    private void saveLibrary() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("library.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        try {
            library.saveToFile(file);
            JOptionPane.showMessageDialog(this, "Library saved to " + file.getName() + ".");
        } catch (IOException ex) {
            showError("Could not save the file: " + ex.getMessage());
        }
    }

    private void loadLibrary() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Loading replaces the current library. Continue?", "Confirm load",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            library.loadFromFile(chooser.getSelectedFile());
            clearAll();
        } catch (IOException ex) {
            showError("Could not load the file: " + ex.getMessage());
        }
    }

    private JPanel buildTopPanel() {
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 6));
        form.add(new JLabel("Type:"));
        form.add(typeCombo);
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Author:"));
        form.add(authorField);
        form.add(new JLabel("Year:"));
        form.add(yearField);
        form.add(new JLabel("Genre:"));
        form.add(genreCombo);
        form.add(new JLabel("Issue # (magazines):"));
        form.add(issueField);
        form.setBorder(BorderFactory.createTitledBorder("Item details"));

        typeCombo.addActionListener(e -> updateFormState());

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        searchRow.add(new JLabel("Search title/author:"));
        searchRow.add(searchField);
        searchRow.add(searchButton);
        searchRow.add(clearButton);
        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());
        clearButton.addActionListener(e -> clearAll());

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(searchRow, BorderLayout.SOUTH);
        return top;
    }

    private JScrollPane buildTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int viewRow = table.rowAtPoint(e.getPoint());
                    if (viewRow >= 0) {
                        table.setRowSelectionInterval(viewRow, viewRow);
                        LibraryItem item = selectedItem();
                        if (item != null) {
                            // Polymorphism: calls Book's or Magazine's getDetails()
                            JOptionPane.showMessageDialog(MainFrame.this, item.getDetails(),
                                    "Item details", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        return scroll;
    }

    private JPanel buildButtonPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton borrowButton = new JButton("Borrow / Return");
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(borrowButton);

        addButton.addActionListener(e -> addItem());
        editButton.addActionListener(e -> editItem());
        deleteButton.addActionListener(e -> deleteItem());
        borrowButton.addActionListener(e -> borrowOrReturn());
        return buttons;
    }



    private void addItem() {
        try {
            String title = titleField.getText();
            int year = parseYear();
            if (isBookSelected()) {
                library.addBook(title, authorField.getText(), year, (String) genreCombo.getSelectedItem());
            } else {
                library.addMagazine(title, year, parseIssue());
            }
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void editItem() {
        LibraryItem item = selectedItem();
        if (item == null) {
            showError("Please select a row to edit.");
            return;
        }
        try {
            String title = titleField.getText();
            int year = parseYear();
            if (item instanceof Book) {
                library.updateBook(item.getId(), title, authorField.getText(), year,
                        (String) genreCombo.getSelectedItem());
            } else if (item instanceof Magazine) {
                library.updateMagazine(item.getId(), title, year, parseIssue());
            }
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteItem() {
        LibraryItem item = selectedItem();
        if (item == null) {
            showError("Please select a row to delete.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + item.getTitle() + "\"?", "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            library.remove(item.getId());
            clearForm();
            refreshTable();
        }
    }

    private void borrowOrReturn() {
        LibraryItem item = selectedItem();
        if (item == null) {
            showError("Please select a row first.");
            return;
        }
        if (!(item instanceof Borrowable)) {
            showError("This item cannot be borrowed.");
            return;
        }
        Borrowable b = (Borrowable) item;
        try {
            if (b.isBorrowed()) {
                b.returnItem();
            } else {
                String name = JOptionPane.showInputDialog(this, "Borrower's name:",
                        "Borrow item", JOptionPane.QUESTION_MESSAGE);
                if (name == null) {
                    return; // cancelled
                }
                b.borrow(name);
            }
            refreshTable();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }



    /** Reloads the table from the Library, applying the current search text. */
    private void refreshTable() {
        tableModel.setRowCount(0);
        List<LibraryItem> items = library.search(searchField.getText());
        for (LibraryItem item : items) {
            String author = "-";
            String genre = "Magazine";
            if (item instanceof Book) {
                Book book = (Book) item;
                author = book.getAuthor();
                genre = book.getGenre();
            } else if (item instanceof Magazine) {
                genre = "Magazine (Issue " + ((Magazine) item).getIssueNumber() + ")";
            }
            String status = "Available";
            if (item instanceof Borrowable && ((Borrowable) item).isBorrowed()) {
                status = "Borrowed";
            }
            tableModel.addRow(new Object[]{item.getId(), item.getTitle(), author, item.getYear(), genre, status});
        }
    }

    private LibraryItem selectedItem() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        return library.findById(id);
    }

    private void fillFormFromSelection() {
        LibraryItem item = selectedItem();
        if (item == null) {
            return;
        }
        titleField.setText(item.getTitle());
        yearField.setText(String.valueOf(item.getYear()));
        if (item instanceof Book) {
            Book book = (Book) item;
            typeCombo.setSelectedItem("Book");
            authorField.setText(book.getAuthor());
            genreCombo.setSelectedItem(book.getGenre());
            issueField.setText("");
        } else if (item instanceof Magazine) {
            typeCombo.setSelectedItem("Magazine");
            authorField.setText("");
            issueField.setText(String.valueOf(((Magazine) item).getIssueNumber()));
        }
    }

    private boolean isBookSelected() {
        return "Book".equals(typeCombo.getSelectedItem());
    }

    private void updateFormState() {
        boolean book = isBookSelected();
        authorField.setEnabled(book);
        genreCombo.setEnabled(book);
        issueField.setEnabled(!book);
    }

    private int parseYear() {
        try {
            return Integer.parseInt(yearField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Year must be a whole number (e.g. 1999).");
        }
    }

    private int parseIssue() {
        try {
            return Integer.parseInt(issueField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Issue number must be a whole number.");
        }
    }

    private void clearForm() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        issueField.setText("");
        genreCombo.setSelectedIndex(0);
        table.clearSelection();
    }

    private void clearAll() {
        searchField.setText("");
        clearForm();
        refreshTable();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}