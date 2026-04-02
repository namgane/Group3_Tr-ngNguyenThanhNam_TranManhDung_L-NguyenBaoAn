package views;

import controllers.BookController;
import controllers.IssueController;
import controllers.MemberController;
import models.Book;
import models.Issue;
import models.Member;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * VIEW: IssueView.java
 * Giao diện mượn sách
 */
public class IssueView extends JPanel {

    private final BookController bookCtrl;
    private final MemberController memberCtrl;
    private final IssueController issueCtrl;

    private JComboBox<String> cmbMember, cmbBook;
    private JTextField txtIssueDate, txtDueDate;
    private DefaultTableModel tableModel;

    public IssueView(BookController bc, MemberController mc, IssueController ic) {
        this.bookCtrl   = bc;
        this.memberCtrl = mc;
        this.issueCtrl  = ic;
        setLayout(new BorderLayout());
        setBackground(new Color(240, 244, 248));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        initUI();
        refresh();
    }

    private void initUI() {
        JLabel title = new JLabel("📤 Issue Book");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(26, 54, 93));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        // Form card
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formCard.setMaximumSize(new Dimension(620, 220));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbMember = new JComboBox<>();
        cmbBook   = new JComboBox<>();
        txtIssueDate = new JTextField(LocalDate.now().toString());
        txtDueDate   = new JTextField(LocalDate.now().plusDays(14).toString());

        Object[][] rows = {
            {"Member *", cmbMember}, {"Book *", cmbBook},
            {"Issue Date *", txtIssueDate}, {"Due Date *", txtDueDate}
        };

        for (int i = 0; i < rows.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.25;
            JLabel lbl = new JLabel((String) rows[i][0]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            formCard.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 0.75;
            formCard.add((JComponent) rows[i][1], gbc);
        }

        JButton btnIssue = createButton("📤 Issue Book", new Color(43, 108, 176));
        btnIssue.addActionListener(e -> issueBook());
        gbc.gridx = 1; gbc.gridy = rows.length; gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        formCard.add(btnIssue, gbc);

        center.add(formCard);
        center.add(Box.createVerticalStrut(20));

        // Active issues table
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tblTitle = new JLabel("📋 Active Issues");
        tblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        String[] cols = {"#", "Issue ID", "Member", "Book", "Issue Date", "Due Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        styleTable(table);

        tableCard.add(tblTitle, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        center.add(tableCard);
        add(center, BorderLayout.CENTER);
    }

    private void issueBook() {
        if (cmbMember.getSelectedIndex() < 0 || cmbBook.getSelectedIndex() < 0) {
            showMsg("Please select member and book!", "Warning"); return;
        }
        if (txtIssueDate.getText().trim().isEmpty() || txtDueDate.getText().trim().isEmpty()) {
            showMsg("Please enter issue and due dates!", "Warning"); return;
        }

        Member m = memberCtrl.getActiveMembers().get(cmbMember.getSelectedIndex());
        List<Book> availBooks = bookCtrl.getAllBooks().stream().filter(Book::isAvailable).toList();
        Book b = availBooks.get(cmbBook.getSelectedIndex());

        try {
            LocalDate issue = LocalDate.parse(txtIssueDate.getText().trim());
            LocalDate due   = LocalDate.parse(txtDueDate.getText().trim());
            if (!due.isAfter(issue)) { showMsg("Due date must be after issue date!", "Warning"); return; }
        } catch (Exception ex) { showMsg("Invalid date format! Use YYYY-MM-DD", "Error"); return; }

        boolean decreased = bookCtrl.decreaseAvailable(b.getId());
        if (!decreased) { showMsg("Book is not available!", "Error"); return; }

        issueCtrl.issueBook(m.getId(), b.getId(), txtIssueDate.getText().trim(), txtDueDate.getText().trim());
        showMsg("Book issued successfully to " + m.getFullName() + "!", "Success");
        refresh();
    }

    public void refresh() {
        // Populate member combo
        cmbMember.removeAllItems();
        for (Member m : memberCtrl.getActiveMembers())
            cmbMember.addItem(m.getMemberId() + " - " + m.getFullName());

        // Populate book combo (only available)
        cmbBook.removeAllItems();
        for (Book b : bookCtrl.getAllBooks())
            if (b.isAvailable())
                cmbBook.addItem(b.getTitle() + " (" + b.getAvailable() + " available)");

        // Refresh table
        tableModel.setRowCount(0);
        List<Issue> issues  = issueCtrl.getActiveIssues();
        List<Member> members = memberCtrl.getAllMembers();
        List<Book> books    = bookCtrl.getAllBooks();
        int i = 1;
        for (Issue iss : issues) {
            Member m = members.stream().filter(x -> x.getId() == iss.getMemberId()).findFirst().orElse(null);
            Book b   = books.stream().filter(x -> x.getId() == iss.getBookId()).findFirst().orElse(null);
            tableModel.addRow(new Object[]{
                i++, iss.getIssueId(),
                m != null ? m.getFullName() : "?",
                b != null ? b.getTitle() : "?",
                iss.getIssueDate(), iss.getDueDate(), iss.getStatus()
            });
        }
    }

    private void styleTable(JTable t) {
        t.setRowHeight(28);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setBackground(new Color(247, 250, 252));
        t.setGridColor(new Color(240, 244, 248));
        t.setSelectionBackground(new Color(235, 248, 255));
    }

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

    private void showMsg(String msg, String type) {
        int t = type.equals("Error") ? JOptionPane.ERROR_MESSAGE
              : type.equals("Warning") ? JOptionPane.WARNING_MESSAGE
              : JOptionPane.INFORMATION_MESSAGE;
        JOptionPane.showMessageDialog(this, msg, type, t);
    }
}
