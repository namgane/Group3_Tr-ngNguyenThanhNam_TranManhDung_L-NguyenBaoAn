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
import java.util.List;

public class DashboardView extends JPanel {

    private final BookController bookCtrl;
    private final MemberController memberCtrl;
    private final IssueController issueCtrl;

    private JLabel lblBooks, lblMembers, lblIssued, lblOverdue;
    private DefaultTableModel recentIssueModel, recentBookModel;

    public DashboardView(BookController bc, MemberController mc, IssueController ic) {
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
        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(26, 54, 93));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        lblBooks   = new JLabel("0");
        lblMembers = new JLabel("0");
        lblIssued  = new JLabel("0");
        lblOverdue = new JLabel("0");

        statsRow.add(buildStatCard("Total Books",   lblBooks,   new Color(66, 153, 225)));
        statsRow.add(buildStatCard("Total Members", lblMembers, new Color(72, 187, 120)));
        statsRow.add(buildStatCard("Books Issued",  lblIssued,  new Color(237, 137, 54)));
        statsRow.add(buildStatCard("Overdue",       lblOverdue, new Color(245, 101, 101)));

        center.add(statsRow);
        center.add(Box.createVerticalStrut(20));

        JPanel tablesRow = new JPanel(new GridLayout(1, 2, 16, 0));
        tablesRow.setOpaque(false);

        recentIssueModel = new DefaultTableModel(new String[]{"Member", "Book", "Due Date", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablesRow.add(buildTableCard("Recent Issues", recentIssueModel));

        recentBookModel = new DefaultTableModel(new String[]{"Title", "Author", "Subject", "Available"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablesRow.add(buildTableCard("Recently Added Books", recentBookModel));

        center.add(tablesRow);
        add(center, BorderLayout.CENTER);
    }

    private JPanel buildStatCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(113, 128, 150));
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(new Color(26, 54, 93));
        card.add(lbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTableCard(String title, DefaultTableModel model) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(45, 55, 72));
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(247, 250, 252));
        table.setGridColor(new Color(240, 244, 248));
        table.setSelectionBackground(new Color(235, 248, 255));
        card.add(lbl, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        List<Book> books     = bookCtrl.getAllBooks();
        List<Member> members = memberCtrl.getAllMembers();
        List<Issue> active   = issueCtrl.getActiveIssues();
        List<Issue> overdue  = issueCtrl.getOverdueIssues();

        lblBooks.setText(String.valueOf(books.size()));
        lblMembers.setText(String.valueOf(members.size()));
        lblIssued.setText(String.valueOf(active.size()));
        lblOverdue.setText(String.valueOf(overdue.size()));

        recentIssueModel.setRowCount(0);
        int limit = Math.min(5, active.size());
        for (int i = 0; i < limit; i++) {
            Issue iss = active.get(i);
            Member m  = memberCtrl.getMemberById(iss.getMemberId());
            Book b    = bookCtrl.getBookById(iss.getBookId());
            recentIssueModel.addRow(new Object[]{
                m != null ? m.getFullName() : "?",
                b != null ? b.getTitle() : "?",
                iss.getDueDate(), iss.getStatus()
            });
        }

        recentBookModel.setRowCount(0);
        int bLimit = Math.min(5, books.size());
        for (int i = books.size() - 1; i >= books.size() - bLimit; i--) {
            Book b = books.get(i);
            recentBookModel.addRow(new Object[]{
                b.getTitle(), b.getAuthor(), b.getSubject(), b.getAvailable()
            });
        }
    }
}
