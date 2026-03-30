package views;

import controllers.BookController;
import models.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SearchView extends JPanel {

    private final BookController bookCtrl;
    private JTextField txtSearch;
    private JComboBox<String> cmbSubject;
    private DefaultTableModel tableModel;
    private JLabel lblResult;

    public SearchView(BookController bc) {
        this.bookCtrl = bc;
        setLayout(new BorderLayout());
        setBackground(new Color(240, 244, 248));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        initUI();
        refresh();
    }

    private void initUI() {
        JLabel title = new JLabel("Search Books");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(26, 54, 93));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        add(title, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        searchBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        txtSearch  = new JTextField(28);
        cmbSubject = new JComboBox<>(new String[]{"", "Java", "PHP", "HTML", "Assembly",
            "Python", "C++", "Database", "Network", "Mathematics", "Science", "History", "Literature"});

        JButton btnSearch = createButton("Search", new Color(43, 108, 176));
        JButton btnClear  = createButton("Clear",  new Color(160, 174, 192));

        btnSearch.addActionListener(e -> doSearch());
        txtSearch.addActionListener(e -> doSearch());
        cmbSubject.addActionListener(e -> doSearch());
        btnClear.addActionListener(e -> { txtSearch.setText(""); cmbSubject.setSelectedIndex(0); doSearch(); });

        searchBar.add(new JLabel("Keyword:"));
        searchBar.add(txtSearch);
        searchBar.add(new JLabel("Subject:"));
        searchBar.add(cmbSubject);
        searchBar.add(btnSearch);
        searchBar.add(btnClear);

        lblResult = new JLabel("Showing all books");
        lblResult.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblResult.setForeground(new Color(113, 128, 150));
        lblResult.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        String[] cols = {"#", "ISBN", "Title", "Author", "Subject", "Publisher",
                         "Copyright", "Shelf", "Copies", "Available", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(247, 250, 252));
        table.setGridColor(new Color(240, 244, 248));
        table.setSelectionBackground(new Color(235, 248, 255));
        table.getColumnModel().getColumn(0).setMaxWidth(40);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(searchBar, BorderLayout.NORTH);
        top.add(lblResult, BorderLayout.SOUTH);

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    private void doSearch() {
        String keyword = txtSearch.getText().trim();
        String subject = (String) cmbSubject.getSelectedItem();
        List<Book> books = bookCtrl.searchBooks(keyword, subject);

        tableModel.setRowCount(0);
        int i = 1;
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                i++, b.getIsbn(), b.getTitle(), b.getAuthor(), b.getSubject(),
                b.getPublisher(), b.getCopyright(), b.getShelf(),
                b.getCopies(), b.getAvailable(),
                b.isAvailable() ? "Available" : "Borrowed"
            });
        }
        lblResult.setText("Found " + books.size() + " result(s)");
    }

    public void refresh() { doSearch(); }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
