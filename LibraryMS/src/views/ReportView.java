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
import java.util.*;
import java.util.List;

public class ReportView extends JPanel {

    private final BookController bookCtrl;
    private final MemberController memberCtrl;
    private final IssueController issueCtrl;

    private DefaultTableModel summaryModel, subjectModel, overdueModel, popularModel;

    public ReportView(BookController bc, MemberController mc, IssueController ic) {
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
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("Reports & Analytics");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(26, 54, 93));

        JButton btnRefresh = createButton("Refresh", new Color(49, 130, 206));
        btnRefresh.addActionListener(e -> refresh());

        header.add(title, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JPanel row1 = new JPanel(new GridLayout(1, 2, 16, 0));
        row1.setOpaque(false);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);

        summaryModel = new DefaultTableModel(new String[]{"Metric", "Value"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        row1.add(buildTableCard("Library Summary", summaryModel));

        subjectModel = new DefaultTableModel(new String[]{"Subject", "Titles", "Available"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        row1.add(buildTableCard("Books by Subject", subjectModel));

        content.add(row1);
        content.add(Box.createVerticalStrut(16));

        overdueModel = new DefaultTableModel(
            new String[]{"Issue ID", "Member", "Book", "Due Date", "Days Overdue", "Fine (VND)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JPanel overdueCard = buildTableCard("Overdue Books", overdueModel);
        overdueCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        overdueCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(overdueCard);
        content.add(Box.createVerticalStrut(16));

        popularModel = new DefaultTableModel(
            new String[]{"Rank", "Title", "Author", "Subject", "Times Borrowed"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JPanel popularCard = buildTableCard("Most Borrowed Books", popularModel);
        popularCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        popularCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(popularCard);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        add(scroll, BorderLayout.CENTER);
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
        table.setRowHeight(26);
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
        List<Book> books      = bookCtrl.getAllBooks();
        List<Member> members  = memberCtrl.getAllMembers();
        List<Issue> allIssues = issueCtrl.getAllIssues();
        List<Issue> active    = issueCtrl.getActiveIssues();
        List<Issue> overdue   = issueCtrl.getOverdueIssues();
        List<Issue> returned  = issueCtrl.getReturnedIssues();

        int totalCopies   = books.stream().mapToInt(Book::getCopies).sum();
        int availCopies   = books.stream().mapToInt(Book::getAvailable).sum();
        double totalFines = returned.stream().mapToDouble(Issue::getFine).sum();

        summaryModel.setRowCount(0);
        Object[][] summary = {
            {"Total Books (Titles)", books.size()},
            {"Total Book Copies", totalCopies},
            {"Available Copies", availCopies},
            {"Total Members", members.size()},
            {"Active Members", members.stream().filter(Member::isActive).count()},
            {"Total Issues (All Time)", allIssues.size()},
            {"Currently Issued", active.size()},
            {"Overdue Books", overdue.size()},
            {"Total Returns", returned.size()},
            {"Total Fines Collected (VND)", String.format("%.0f", totalFines)},
        };
        for (Object[] row : summary) summaryModel.addRow(row);

        subjectModel.setRowCount(0);
        Map<String, int[]> subjectMap = new LinkedHashMap<>();
        for (Book b : books) {
            String key = b.getSubject() != null && !b.getSubject().isEmpty() ? b.getSubject() : "Unknown";
            subjectMap.computeIfAbsent(key, k -> new int[2]);
            subjectMap.get(key)[0]++;
            subjectMap.get(key)[1] += b.getAvailable();
        }
        subjectMap.entrySet().stream()
            .sorted((a, b) -> b.getValue()[0] - a.getValue()[0])
            .forEach(e -> subjectModel.addRow(new Object[]{e.getKey(), e.getValue()[0], e.getValue()[1]}));

        overdueModel.setRowCount(0);
        for (Issue iss : overdue) {
            Member m = members.stream().filter(x -> x.getId() == iss.getMemberId()).findFirst().orElse(null);
            Book b   = books.stream().filter(x -> x.getId() == iss.getBookId()).findFirst().orElse(null);
            long days = issueCtrl.getDaysOverdue(iss.getDueDate());
            overdueModel.addRow(new Object[]{
                iss.getIssueId(),
                m != null ? m.getFullName() : "?",
                b != null ? b.getTitle() : "?",
                iss.getDueDate(), days,
                String.format("%.0f", days * Issue.FINE_PER_DAY)
            });
        }

        popularModel.setRowCount(0);
        Map<Integer, Integer> borrowCount = new HashMap<>();
        for (Issue iss : allIssues) borrowCount.merge(iss.getBookId(), 1, Integer::sum);

        books.stream()
            .filter(b -> borrowCount.containsKey(b.getId()))
            .sorted((a, b) -> borrowCount.get(b.getId()) - borrowCount.get(a.getId()))
            .limit(10)
            .forEach(b -> {
                int rank = popularModel.getRowCount() + 1;
                String medal = rank == 1 ? "1st" : rank == 2 ? "2nd" : rank == 3 ? "3rd" : String.valueOf(rank);
                popularModel.addRow(new Object[]{medal, b.getTitle(), b.getAuthor(), b.getSubject(), borrowCount.get(b.getId())});
            });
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
}
