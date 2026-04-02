package views;

import controllers.BookController;
import controllers.IssueController;
import controllers.MemberController;
import models.Book;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.*;
import java.text.MessageFormat;
import java.util.List;

public class BookView extends JPanel {

    private final BookController bookCtrl;
    private final IssueController issueCtrl;

    private DefaultTableModel allBooksModel;
    private DefaultTableModel availBooksModel;
    private JTable allBooksTable;
    private JTable availBooksTable;

    private static final String[] COLS_ALL = {
        "BookID", "Subject", "Title", "Author", "Publisher",
        "Copyright", "Edition", "Pages", "NumberOfBooks", "ISBN", "Library", "Available", "Shelf"
    };

    private static final String[] COLS_AVAIL = {
        "BookID", "Subject", "Title", "Author", "Publisher",
        "Copyright", "Edition", "Pages", "ISBN", "Library", "S"
    };

    public BookView(BookController bc, MemberController mc, IssueController ic) {
        this.bookCtrl = bc;
        this.issueCtrl = ic;
        setLayout(new BorderLayout());
        setBackground(new Color(240, 240, 240));
        initUI();
        refresh();
    }

    private void initUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Dialog", Font.PLAIN, 12));
        tabs.addTab("List of All Books", buildAllBooksPanel());
        tabs.addTab("Available Books",   buildAvailBooksPanel());
        add(tabs, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bottom.setBackground(new Color(240, 240, 240));
        bottom.setBorder(new MatteBorder(1, 0, 0, 0, Color.GRAY));

        JButton btnAdd    = makeBtn("Add Book");
        JButton btnEdit   = makeBtn("Edit Book");
        JButton btnDelete = makeBtn("Delete Book");

        btnAdd.addActionListener(e -> openAddDialog());
        btnEdit.addActionListener(e -> {
            if (allBooksTable.getSelectedRow() < 0) { msg("Select a book to edit.", "Warning"); return; }
            openEditDialog(getSelectedBook());
        });
        btnDelete.addActionListener(e -> {
            if (allBooksTable.getSelectedRow() < 0) { msg("Select a book to delete.", "Warning"); return; }
            Book b = getSelectedBook();
            if (JOptionPane.showConfirmDialog(this, "Delete book: " + b.getTitle() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION) == 0) {
                bookCtrl.deleteBook(b.getId());
                refresh();
            }
        });

        bottom.add(btnAdd);
        bottom.add(btnEdit);
        bottom.add(btnDelete);
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel buildAllBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel title = new JLabel("THE LIST FOR THE BOOKS", SwingConstants.CENTER);
        title.setFont(new Font("Dialog", Font.BOLD, 14));
        title.setBorder(new EmptyBorder(6, 0, 4, 0));

        JLabel sub = new JLabel("Books:");
        sub.setFont(new Font("Dialog", Font.PLAIN, 12));
        sub.setBorder(new EmptyBorder(0, 2, 4, 0));

        JPanel printBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        printBar.setBackground(Color.WHITE);
        JButton btnPrint = makePrintBtn("print the books");
        btnPrint.addActionListener(e -> printTable(allBooksTable, "THE LIST FOR THE BOOKS"));
        printBar.add(btnPrint);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(title, BorderLayout.NORTH);
        top.add(sub, BorderLayout.CENTER);
        top.add(printBar, BorderLayout.SOUTH);

        allBooksModel = new DefaultTableModel(COLS_ALL, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        allBooksTable = buildTable(allBooksModel);

        JLabel footer = new JLabel("—— List of All Books");
        footer.setFont(new Font("Dialog", Font.PLAIN, 11));
        footer.setForeground(Color.GRAY);
        footer.setBorder(new EmptyBorder(4, 2, 0, 0));

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(allBooksTable), BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAvailBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel title = new JLabel("THE LIST FOR THE AVAILBLE BOOKS", SwingConstants.CENTER);
        title.setFont(new Font("Dialog", Font.BOLD, 14));
        title.setBorder(new EmptyBorder(6, 0, 4, 0));

        JLabel sub = new JLabel("Availble books:");
        sub.setFont(new Font("Dialog", Font.PLAIN, 12));
        sub.setBorder(new EmptyBorder(0, 2, 4, 0));

        JPanel printBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        printBar.setBackground(Color.WHITE);
        JButton btnPrint = makePrintBtn("print the books");
        btnPrint.addActionListener(e -> printTable(availBooksTable, "THE LIST FOR THE AVAILBLE BOOKS"));
        printBar.add(btnPrint);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(title, BorderLayout.NORTH);
        top.add(sub, BorderLayout.CENTER);
        top.add(printBar, BorderLayout.SOUTH);

        availBooksModel = new DefaultTableModel(COLS_AVAIL, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        availBooksTable = buildTable(availBooksModel);

        JLabel footer = new JLabel("—— Available Books");
        footer.setFont(new Font("Dialog", Font.PLAIN, 11));
        footer.setForeground(Color.GRAY);
        footer.setBorder(new EmptyBorder(4, 2, 0, 0));

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(availBooksTable), BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private void openAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Books", true);
        dialog.setSize(420, 460);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        JLabel dlgTitle = new JLabel("BOOK INFORMATION", SwingConstants.CENTER);
        dlgTitle.setFont(new Font("Dialog", Font.BOLD, 13));
        dlgTitle.setBorder(new EmptyBorder(10, 0, 6, 0));

        JLabel addLabel = new JLabel("Add a new book:");
        addLabel.setFont(new Font("Dialog", Font.PLAIN, 12));
        addLabel.setBorder(new EmptyBorder(0, 10, 6, 0));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(dlgTitle, BorderLayout.NORTH);
        topPanel.add(addLabel, BorderLayout.SOUTH);

        JTextField fSubject   = new JTextField();
        JTextField fTitle     = new JTextField();
        JTextField fAuthor    = new JTextField();
        JTextField fPublisher = new JTextField();
        JTextField fCopyright = new JTextField();
        JTextField fEdition   = new JTextField();
        JTextField fPages     = new JTextField();
        JTextField fIsbn      = new JTextField();
        JTextField fCopies    = new JTextField();
        JTextField fLibrary   = new JTextField();
        JTextField fShelf     = new JTextField();

        String[] labels = {
            "The book subject:", "The book title:", "The name of the Author(s):",
            "The name of the Publisher:", "Copyright for the book:", "The edition number:",
            "The number of Pages:", "ISBN for the book:", "The number of copies:",
            "The name of the Library:", "Shelf No"
        };
        JTextField[] fields = {
            fSubject, fTitle, fAuthor, fPublisher, fCopyright,
            fEdition, fPages, fIsbn, fCopies, fLibrary, fShelf
        };

        JPanel form = buildForm(labels, fields);

        JPanel btnPanel = new JPanel(new BorderLayout());
        btnPanel.setBackground(new Color(220, 220, 220));
        btnPanel.setBorder(new EmptyBorder(6, 10, 6, 10));

        JButton btnInsert = new JButton("Insert the Information");
        btnInsert.setFont(new Font("Dialog", Font.PLAIN, 12));

        JPanel exitPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        exitPanel.setOpaque(false);
        JButton btnExit = new JButton("Exit");
        btnExit.setFont(new Font("Dialog", Font.PLAIN, 12));
        btnExit.addActionListener(e -> dialog.dispose());
        exitPanel.add(btnExit);

        btnInsert.addActionListener(e -> {
            if (fTitle.getText().trim().isEmpty() || fAuthor.getText().trim().isEmpty()) {
                msg("Title and Author are required!", "Validation"); return;
            }
            Book b = new Book();
            b.setSubject(fSubject.getText().trim());
            b.setTitle(fTitle.getText().trim());
            b.setAuthor(fAuthor.getText().trim());
            b.setPublisher(fPublisher.getText().trim());
            b.setIsbn(fIsbn.getText().trim());
            b.setLibrary(fLibrary.getText().trim());
            b.setShelf(fShelf.getText().trim());
            try { b.setCopyright(Integer.parseInt(fCopyright.getText().trim())); } catch (Exception ex) { b.setCopyright(0); }
            try { b.setEdition(Integer.parseInt(fEdition.getText().trim())); }   catch (Exception ex) { b.setEdition(1); }
            try { b.setPages(Integer.parseInt(fPages.getText().trim())); }       catch (Exception ex) { b.setPages(0); }
            try { b.setCopies(Integer.parseInt(fCopies.getText().trim())); }     catch (Exception ex) { b.setCopies(1); }
            bookCtrl.addBook(b);
            msg("Book inserted successfully!", "Success");
            dialog.dispose();
            refresh();
        });

        JPanel insertPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        insertPanel.setOpaque(false);
        insertPanel.add(btnInsert);
        btnPanel.add(insertPanel, BorderLayout.CENTER);
        btnPanel.add(exitPanel, BorderLayout.SOUTH);

        dialog.add(topPanel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(form), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void openEditDialog(Book book) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Book", true);
        dialog.setSize(420, 460);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        JLabel dlgTitle = new JLabel("BOOK INFORMATION", SwingConstants.CENTER);
        dlgTitle.setFont(new Font("Dialog", Font.BOLD, 13));
        dlgTitle.setBorder(new EmptyBorder(10, 0, 6, 0));

        JLabel editLabel = new JLabel("Edit book:");
        editLabel.setFont(new Font("Dialog", Font.PLAIN, 12));
        editLabel.setBorder(new EmptyBorder(0, 10, 6, 0));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(dlgTitle, BorderLayout.NORTH);
        topPanel.add(editLabel, BorderLayout.SOUTH);

        JTextField fSubject   = new JTextField(book.getSubject() != null ? book.getSubject() : "");
        JTextField fTitle     = new JTextField(book.getTitle() != null ? book.getTitle() : "");
        JTextField fAuthor    = new JTextField(book.getAuthor() != null ? book.getAuthor() : "");
        JTextField fPublisher = new JTextField(book.getPublisher() != null ? book.getPublisher() : "");
        JTextField fCopyright = new JTextField(String.valueOf(book.getCopyright()));
        JTextField fEdition   = new JTextField(String.valueOf(book.getEdition()));
        JTextField fPages     = new JTextField(String.valueOf(book.getPages()));
        JTextField fIsbn      = new JTextField(book.getIsbn() != null ? book.getIsbn() : "");
        JTextField fCopies    = new JTextField(String.valueOf(book.getCopies()));
        JTextField fLibrary   = new JTextField(book.getLibrary() != null ? book.getLibrary() : "");
        JTextField fShelf     = new JTextField(book.getShelf() != null ? book.getShelf() : "");

        String[] labels = {
            "The book subject:", "The book title:", "The name of the Author(s):",
            "The name of the Publisher:", "Copyright for the book:", "The edition number:",
            "The number of Pages:", "ISBN for the book:", "The number of copies:",
            "The name of the Library:", "Shelf No"
        };
        JTextField[] fields = {
            fSubject, fTitle, fAuthor, fPublisher, fCopyright,
            fEdition, fPages, fIsbn, fCopies, fLibrary, fShelf
        };

        JPanel form = buildForm(labels, fields);

        JPanel btnPanel = new JPanel(new BorderLayout());
        btnPanel.setBackground(new Color(220, 220, 220));
        btnPanel.setBorder(new EmptyBorder(6, 10, 6, 10));

        JButton btnSave = new JButton("Update the Information");
        btnSave.setFont(new Font("Dialog", Font.PLAIN, 12));

        JPanel exitPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        exitPanel.setOpaque(false);
        JButton btnExit = new JButton("Exit");
        btnExit.setFont(new Font("Dialog", Font.PLAIN, 12));
        btnExit.addActionListener(e -> dialog.dispose());
        exitPanel.add(btnExit);

        btnSave.addActionListener(e -> {
            book.setSubject(fSubject.getText().trim());
            book.setTitle(fTitle.getText().trim());
            book.setAuthor(fAuthor.getText().trim());
            book.setPublisher(fPublisher.getText().trim());
            book.setIsbn(fIsbn.getText().trim());
            book.setLibrary(fLibrary.getText().trim());
            book.setShelf(fShelf.getText().trim());
            try { book.setCopyright(Integer.parseInt(fCopyright.getText().trim())); } catch (Exception ex) {}
            try { book.setEdition(Integer.parseInt(fEdition.getText().trim())); }   catch (Exception ex) {}
            try { book.setPages(Integer.parseInt(fPages.getText().trim())); }       catch (Exception ex) {}
            try { book.setCopies(Integer.parseInt(fCopies.getText().trim())); }     catch (Exception ex) {}
            bookCtrl.updateBook(book);
            msg("Book updated successfully!", "Success");
            dialog.dispose();
            refresh();
        });

        JPanel savePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        savePanel.setOpaque(false);
        savePanel.add(btnSave);
        btnPanel.add(savePanel, BorderLayout.CENTER);
        btnPanel.add(exitPanel, BorderLayout.SOUTH);

        dialog.add(topPanel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(form), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JPanel buildForm(String[] labels, JTextField[] fields) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(4, 10, 4, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.4;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Dialog", Font.BOLD, 11));
            form.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 0.6;
            fields[i].setFont(new Font("Dialog", Font.PLAIN, 11));
            form.add(fields[i], gbc);
        }
        return form;
    }

    public void refresh() {
        allBooksModel.setRowCount(0);
        for (Book b : bookCtrl.getAllBooks()) {
            allBooksModel.addRow(new Object[]{
                b.getId(), b.getSubject(), b.getTitle(), b.getAuthor(), b.getPublisher(),
                b.getCopyright(), b.getEdition(), b.getPages(), b.getCopies(),
                b.getIsbn(), b.getLibrary(), b.getAvailable(), b.getShelf()
            });
        }

        availBooksModel.setRowCount(0);
        for (Book b : bookCtrl.getAvailableBooks()) {
            availBooksModel.addRow(new Object[]{
                b.getId(), b.getSubject(), b.getTitle(), b.getAuthor(), b.getPublisher(),
                b.getCopyright(), b.getEdition(), b.getPages(),
                b.getIsbn(), b.getLibrary(), "v"
            });
        }
    }

    private Book getSelectedBook() {
        int row = allBooksTable.getSelectedRow();
        int id  = (int) allBooksModel.getValueAt(row, 0);
        return bookCtrl.getBookById(id);
    }

    private void printTable(JTable table, String title) {
        try {
            table.print(JTable.PrintMode.FIT_WIDTH,
                new MessageFormat(title), new MessageFormat("Page {0}"));
        } catch (Exception e) {
            msg("Print error: " + e.getMessage(), "Error");
        }
    }

    private JTable buildTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Dialog", Font.PLAIN, 11));
        table.setRowHeight(20);
        table.getTableHeader().setFont(new Font("Dialog", Font.BOLD, 11));
        table.getTableHeader().setBackground(new Color(220, 220, 220));
        table.setGridColor(Color.LIGHT_GRAY);
        table.setSelectionBackground(new Color(184, 207, 229));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {45, 80, 160, 60, 80, 55, 50, 50, 80, 100, 60, 60, 50};
        for (int i = 0; i < Math.min(widths.length, table.getColumnCount()); i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        return table;
    }

    private JButton makePrintBtn(String text) {
        JButton btn = new JButton("print the books");
        btn.setFont(new Font("Dialog", Font.PLAIN, 11));
        btn.setBackground(new Color(240, 240, 240));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton makeBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Dialog", Font.PLAIN, 12));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void msg(String text, String type) {
        int t = "Error".equals(type) ? JOptionPane.ERROR_MESSAGE
              : "Warning".equals(type) ? JOptionPane.WARNING_MESSAGE
              : JOptionPane.INFORMATION_MESSAGE;
        JOptionPane.showMessageDialog(this, text, type, t);
    }
}
