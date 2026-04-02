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
 * VIEW: ReturnView.java
 * Giao diện trả sách và tính phạt
 */
public class ReturnView extends JPanel {

    private final BookController bookCtrl;
    private final MemberController memberCtrl;
    private final IssueController issueCtrl;

    private JComboBox<String> cmbIssue;
    private JTextField txtReturnDate;
    private JLabel lblFine;
    private DefaultTableModel tableModel;
    private List<Issue> activeIssues;

    public ReturnView(BookController bc, MemberController mc, IssueController ic) {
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
        JLabel title = new JLabel("📥 Return Book");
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
        formCard.setMaximumSize(new Dimension(620, 200));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbIssue     = new JComboBox<>();
        txtReturnDate = new JTextField(LocalDate.now().toString());
        lblFine       = new JLabel("Select an issue to calculate fine");
        lblFine.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblFine.setForeground(new Color(113, 128, 150));

        cmbIssue.addActionListener(e -> calculateFine());
        txtReturnDate.addActionListener(e -> calculateFine());

        addFormRow(formCard, gbc, 0, "Active Issue *", cmbIssue);
        addFormRow(formCard, gbc, 1, "Return Date *", txtReturnDate);
        addFormRow(formCard, gbc, 2, "Fine", lblFine);

        JButton btnReturn = createButton("📥 Process Return", new Color(56, 161, 105));
        btnReturn.addActionListener(e -> processReturn());
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        formCard.add(btnReturn, gbc);

        center.add(formCard);
        center.add(Box.createVerticalStrut(20));

        // Return history table
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tblTitle = new JLabel("📋 Return History");
        tblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        String[] cols = {"#", "Issue ID", "Member", "Book", "Issue Date", "Return Date", "Fine (VND)", "Status"};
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

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.25;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.75;
        panel.add(comp, gbc);
    }

    private void calculateFine() {
        int idx = cmbIssue.getSelectedIndex();
        if (idx < 0 || activeIssues == null || idx >= activeIssues.size()) return;
        String returnDate = txtReturnDate.getText().trim();
        if (returnDate.isEmpty()) return;
        try {
            Issue iss  = activeIssues.get(idx);
            double fine = issueCtrl.calculateFine(iss.getDueDate(), returnDate);
            if (fine > 0) {
                lblFine.setText(String.format("%.0f VND (overdue)", fine));
                lblFine.setForeground(new Color(229, 62, 62));
            } else {
                lblFine.setText("No fine — returned on time ✅");
                lblFine.setForeground(new Color(56, 161, 105));
            }
        } catch (Exception e) {
            lblFine.setText("Invalid date format");
        }
    }

    private void processReturn() {
        int idx = cmbIssue.getSelectedIndex();
        if (idx < 0 || activeIssues == null || idx >= activeIssues.size()) {
            showMsg("Please select an active issue!", "Warning"); return;
        }
        String returnDate = txtReturnDate.getText().trim();
        if (returnDate.isEmpty()) { showMsg("Please enter return date!", "Warning"); return; }

        try { LocalDate.parse(returnDate); }
        catch (Exception e) { showMsg("Invalid date format! Use YYYY-MM-DD", "Error"); return; }

        Issue iss = activeIssues.get(idx);
        Issue returned = issueCtrl.processReturn(iss.getId(), returnDate);
        if (returned == null) { showMsg("Error processing return!", "Error"); return; }

        bookCtrl.increaseAvailable(returned.getBookId());

        String msg = returned.getFine() > 0
            ? String.format("Book returned. Fine: %.0f VND", returned.getFine())
            : "Book returned successfully! No fine.";
        showMsg(msg, "Success");
        refresh();
    }

    public void refresh() {
        activeIssues = issueCtrl.getActiveIssues();
        List<Member> members = memberCtrl.getAllMembers();
        List<Book> books     = bookCtrl.getAllBooks();

        cmbIssue.removeAllItems();
        for (Issue iss : activeIssues) {
            Member m = members.stream().filter(x -> x.getId() == iss.getMemberId()).findFirst().orElse(null);
            Book b   = books.stream().filter(x -> x.getId() == iss.getBookId()).findFirst().orElse(null);
            String overdue = "Overdue".equals(iss.getStatus()) ? " ⚠️" : "";
            cmbIssue.addItem("[" + iss.getIssueId() + "] "
                + (m != null ? m.getFullName() : "?") + " — "
                + (b != null ? b.getTitle() : "?")
                + " (Due: " + iss.getDueDate() + ")" + overdue);
        }

        lblFine.setText("Select an issue to calculate fine");
        lblFine.setForeground(new Color(113, 128, 150));

        // Return history
        tableModel.setRowCount(0);
        List<Issue> returned = issueCtrl.getReturnedIssues();
        int i = 1;
        for (Issue iss : returned) {
            Member m = members.stream().filter(x -> x.getId() == iss.getMemberId()).findFirst().orElse(null);
            Book b   = books.stream().filter(x -> x.getId() == iss.getBookId()).findFirst().orElse(null);
            tableModel.addRow(new Object[]{
                i++, iss.getIssueId(),
                m != null ? m.getFullName() : "?",
                b != null ? b.getTitle() : "?",
                iss.getIssueDate(), iss.getReturnDate(),
                String.format("%.0f", iss.getFine()),
                iss.getStatus()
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
