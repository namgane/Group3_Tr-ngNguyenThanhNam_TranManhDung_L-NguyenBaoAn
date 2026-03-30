package views;

import controllers.BookController;
import controllers.IssueController;
import controllers.MemberController;

import javax.swing.*;
import java.awt.*;

/**
 * VIEW: MainFrame.java
 * Cửa sổ chính của ứng dụng - chứa sidebar navigation và content panel
 */
public class MainFrame extends JFrame {

    private JPanel contentPanel;
    private CardLayout cardLayout;

    private BookView bookView;
    private MemberView memberView;
    private IssueView issueView;
    private ReturnView returnView;
    private SearchView searchView;
    private ReportView reportView;
    private DashboardView dashboardView;

    private BookController bookController;
    private MemberController memberController;
    private IssueController issueController;

    public MainFrame() {
        bookController   = new BookController();
        memberController = new MemberController();
        issueController  = new IssueController();

        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);

        initUI();
        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = buildSidebar();
        add(sidebar, BorderLayout.WEST);

        // Content
        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(240, 244, 248));

        dashboardView = new DashboardView(bookController, memberController, issueController);
        bookView      = new BookView(bookController, memberController, issueController);
        memberView    = new MemberView(memberController, issueController);
        issueView     = new IssueView(bookController, memberController, issueController);
        returnView    = new ReturnView(bookController, memberController, issueController);
        searchView    = new SearchView(bookController);
        reportView    = new ReportView(bookController, memberController, issueController);

        contentPanel.add(dashboardView, "dashboard");
        contentPanel.add(bookView,      "books");
        contentPanel.add(memberView,    "members");
        contentPanel.add(issueView,     "issue");
        contentPanel.add(returnView,    "return");
        contentPanel.add(searchView,    "search");
        contentPanel.add(reportView,    "reports");

        add(contentPanel, BorderLayout.CENTER);
        cardLayout.show(contentPanel, "dashboard");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(26, 54, 93));
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        logoPanel.setBackground(new Color(26, 54, 93));
        logoPanel.setMaximumSize(new Dimension(210, 60));
        JLabel logo = new JLabel("📚 LibraryMS");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logoPanel.add(logo);
        sidebar.add(logoPanel);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 40));
        sep.setMaximumSize(new Dimension(210, 1));
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(8));

        // Nav items
        addSectionLabel(sidebar, "MAIN");
        addNavButton(sidebar, "🏠  Dashboard",   "dashboard");
        addSectionLabel(sidebar, "CATALOG");
        addNavButton(sidebar, "📖  Books",        "books");
        addNavButton(sidebar, "👥  Members",      "members");
        addSectionLabel(sidebar, "CIRCULATION");
        addNavButton(sidebar, "📤  Issue Book",   "issue");
        addNavButton(sidebar, "📥  Return Book",  "return");
        addSectionLabel(sidebar, "TOOLS");
        addNavButton(sidebar, "🔍  Search Books", "search");
        addNavButton(sidebar, "📊  Reports",      "reports");

        sidebar.add(Box.createVerticalGlue());

        // Footer
        JLabel footer = new JLabel("  Library MS v1.0");
        footer.setForeground(new Color(255, 255, 255, 80));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 16, 14, 0));
        sidebar.add(footer);

        return sidebar;
    }

    private void addSectionLabel(JPanel sidebar, String text) {
        JLabel lbl = new JLabel("  " + text);
        lbl.setForeground(new Color(255, 255, 255, 90));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 8, 2, 0));
        lbl.setMaximumSize(new Dimension(210, 24));
        sidebar.add(lbl);
    }

    private void addNavButton(JPanel sidebar, String text, String page) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(210, 38));
        btn.setPreferredSize(new Dimension(210, 38));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(26, 54, 93));
        btn.setForeground(new Color(255, 255, 255, 180));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(255, 255, 255, 25));
                btn.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(26, 54, 93));
                btn.setForeground(new Color(255, 255, 255, 180));
            }
        });

        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, page);
            refreshPage(page);
        });

        sidebar.add(btn);
    }

    private void refreshPage(String page) {
        switch (page) {
            case "dashboard" -> dashboardView.refresh();
            case "books"     -> bookView.refresh();
            case "members"   -> memberView.refresh();
            case "issue"     -> issueView.refresh();
            case "return"    -> returnView.refresh();
            case "search"    -> searchView.refresh();
            case "reports"   -> reportView.refresh();
        }
    }
}
