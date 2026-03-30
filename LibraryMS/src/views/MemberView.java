package views;

import controllers.IssueController;
import controllers.MemberController;
import models.Member;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * VIEW: MemberView.java
 * Giao diện quản lý thành viên - Student, Faculty, Staff
 */
public class MemberView extends JPanel {

    private final MemberController memberCtrl;
    private final IssueController issueCtrl;

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;
    private JComboBox<String> cmbType;

    public MemberView(MemberController mc, IssueController ic) {
        this.memberCtrl = mc;
        this.issueCtrl  = ic;
        setLayout(new BorderLayout());
        setBackground(new Color(240, 244, 248));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        initUI();
        refresh();
    }

    private void initUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("👥 Member Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(26, 54, 93));

        JButton btnAdd = createButton("➕ Add Member", new Color(43, 108, 176));
        btnAdd.addActionListener(e -> openMemberDialog(null));

        header.add(title, BorderLayout.WEST);
        header.add(btnAdd, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Card
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        txtSearch = new JTextField(20);
        cmbType   = new JComboBox<>(new String[]{"", "Student", "Faculty", "Staff"});

        JButton btnSearch = createButton("🔍 Search", new Color(49, 130, 206));
        btnSearch.addActionListener(e -> refresh());
        txtSearch.addActionListener(e -> refresh());

        toolbar.add(new JLabel("Search:"));
        toolbar.add(txtSearch);
        toolbar.add(new JLabel("Type:"));
        toolbar.add(cmbType);
        toolbar.add(btnSearch);

        // Table
        String[] cols = {"#", "Member ID", "Full Name", "Type", "Email", "Phone", "Department", "Join Date", "Active Issues", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(40);

        // Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        actions.setOpaque(false);

        JButton btnEdit   = createButton("✏️ Edit",          new Color(49, 130, 206));
        JButton btnToggle = createButton("🔒 Toggle Active", new Color(221, 107, 32));
        JButton btnDelete = createButton("🗑️ Delete",        new Color(229, 62, 62));

        btnEdit.addActionListener(e -> {
            if (table.getSelectedRow() < 0) { showMsg("Select a member first.", "Warning"); return; }
            openMemberDialog(getSelectedMember());
        });

        btnToggle.addActionListener(e -> {
            if (table.getSelectedRow() < 0) { showMsg("Select a member first.", "Warning"); return; }
            Member m = getSelectedMember();
            memberCtrl.toggleActive(m.getId(), !m.isActive());
            refresh();
        });

        btnDelete.addActionListener(e -> {
            if (table.getSelectedRow() < 0) { showMsg("Select a member first.", "Warning"); return; }
            Member m = getSelectedMember();
            if (!issueCtrl.getIssuesByMember(m.getId()).isEmpty()) {
                showMsg("Cannot delete: member has active issues!", "Error"); return;
            }
            if (JOptionPane.showConfirmDialog(this, "Delete member \"" + m.getFullName() + "\"?",
                "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
                memberCtrl.deleteMember(m.getId());
                refresh();
                showMsg("Member deleted.", "Info");
            }
        });

        actions.add(btnEdit);
        actions.add(btnToggle);
        actions.add(btnDelete);

        card.add(toolbar, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    private void openMemberDialog(Member member) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            member == null ? "Add New Member" : "Edit Member", true);
        dialog.setSize(460, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField fMemberId = new JTextField(member != null ? member.getMemberId() : "");
        fMemberId.setEditable(member == null);
        JTextField fFirst    = new JTextField(member != null ? member.getFirstName() : "");
        JTextField fLast     = new JTextField(member != null ? member.getLastName() : "");
        JComboBox<String> fType = new JComboBox<>(new String[]{"Student", "Faculty", "Staff"});
        if (member != null) fType.setSelectedItem(member.getType());
        JTextField fEmail    = new JTextField(member != null ? member.getEmail() : "");
        JTextField fPhone    = new JTextField(member != null ? member.getPhone() : "");
        JTextField fDept     = new JTextField(member != null ? member.getDepartment() : "");

        Object[][] rows = {
            {"Member ID *", fMemberId}, {"First Name *", fFirst}, {"Last Name *", fLast},
            {"Type *", fType}, {"Email *", fEmail}, {"Phone", fPhone}, {"Department", fDept}
        };

        for (int i = 0; i < rows.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.3;
            form.add(new JLabel((String) rows[i][0]), gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            form.add((JComponent) rows[i][1], gbc);
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave   = createButton("💾 Save", new Color(43, 108, 176));
        JButton btnCancel = createButton("Cancel",  new Color(160, 174, 192));
        btnCancel.addActionListener(e -> dialog.dispose());

        btnSave.addActionListener(e -> {
            if (fMemberId.getText().trim().isEmpty() || fFirst.getText().trim().isEmpty()
                || fLast.getText().trim().isEmpty() || fEmail.getText().trim().isEmpty()) {
                showMsg("Please fill in all required fields (*)", "Validation"); return;
            }
            Member m = new Member();
            m.setMemberId(fMemberId.getText().trim());
            m.setFirstName(fFirst.getText().trim());
            m.setLastName(fLast.getText().trim());
            m.setType((String) fType.getSelectedItem());
            m.setEmail(fEmail.getText().trim());
            m.setPhone(fPhone.getText().trim());
            m.setDepartment(fDept.getText().trim());
            m.setActive(true);

            if (member == null) {
                if (memberCtrl.memberIdExists(m.getMemberId())) {
                    showMsg("Member ID already exists!", "Error"); return;
                }
                memberCtrl.addMember(m);
                showMsg("Member added successfully!", "Success");
            } else {
                m.setId(member.getId());
                memberCtrl.updateMember(m);
                showMsg("Member updated successfully!", "Success");
            }
            dialog.dispose();
            refresh();
        });

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    public void refresh() {
        String keyword = txtSearch != null ? txtSearch.getText().trim() : "";
        String type    = cmbType   != null ? (String) cmbType.getSelectedItem() : "";
        List<Member> members = memberCtrl.searchMembers(keyword, type);

        tableModel.setRowCount(0);
        int i = 1;
        for (Member m : members) {
            int activeIssues = issueCtrl.getIssuesByMember(m.getId()).size();
            tableModel.addRow(new Object[]{
                i++, m.getMemberId(), m.getFullName(), m.getType(),
                m.getEmail(), m.getPhone(), m.getDepartment(), m.getJoinDate(),
                activeIssues, m.isActive() ? "Active" : "Inactive"
            });
        }
    }

    private Member getSelectedMember() {
        int row = table.getSelectedRow();
        String keyword = txtSearch.getText().trim();
        String type    = (String) cmbType.getSelectedItem();
        return memberCtrl.searchMembers(keyword, type).get(row);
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
