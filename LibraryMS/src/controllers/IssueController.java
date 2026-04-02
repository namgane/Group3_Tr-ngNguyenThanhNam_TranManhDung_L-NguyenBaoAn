package controllers;

import database.DBConnection;
import models.Issue;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLLER: IssueController.java
 * Nghiệp vụ mượn/trả sách - dùng SQL Server
 */
public class IssueController {

    public List<Issue> getAllIssues() {
        List<Issue> list = new ArrayList<>();
        String sql = "SELECT * FROM Issues ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Issue issue = mapIssue(rs);
                syncOverdueStatus(issue);
                list.add(issue);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Issue> getActiveIssues() {
        List<Issue> list = new ArrayList<>();
        String sql = "SELECT * FROM Issues WHERE status <> 'Returned' ORDER BY dueDate";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Issue issue = mapIssue(rs);
                syncOverdueStatus(issue);
                list.add(issue);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Issue> getReturnedIssues() {
        List<Issue> list = new ArrayList<>();
        String sql = "SELECT * FROM Issues WHERE status = 'Returned' ORDER BY returnDate DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapIssue(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Issue> getOverdueIssues() {
        List<Issue> list = new ArrayList<>();
        for (Issue i : getActiveIssues())
            if ("Overdue".equals(i.getStatus())) list.add(i);
        return list;
    }

    public List<Issue> getIssuesByMember(int memberId) {
        List<Issue> list = new ArrayList<>();
        String sql = "SELECT * FROM Issues WHERE memberId = ? AND status <> 'Returned'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapIssue(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countBorrowsByBook(int bookId) {
        String sql = "SELECT COUNT(*) FROM Issues WHERE bookId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public boolean issueBook(int memberId, int bookId, String issueDate, String dueDate) {
        // SQL Server dùng TOP thay vì LIMIT
        String issueId = "ISS" + String.format("%03d", getTotalCount() + 1);
        String sql = "INSERT INTO Issues (issueId, memberId, bookId, issueDate, dueDate, returnDate, fine, status) VALUES (?,?,?,?,?,NULL,0,'Active')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, issueId);
            ps.setInt(2, memberId);
            ps.setInt(3, bookId);
            ps.setString(4, issueDate);
            ps.setString(5, dueDate);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public Issue processReturn(int issueId, String returnDate) {
        String selectSql = "SELECT * FROM Issues WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setInt(1, issueId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;

            Issue issue = mapIssue(rs);
            double fine = calculateFine(issue.getDueDate(), returnDate);

            String updateSql = "UPDATE Issues SET returnDate=?, fine=?, status='Returned' WHERE id=?";
            try (PreparedStatement ups = conn.prepareStatement(updateSql)) {
                ups.setString(1, returnDate);
                ups.setDouble(2, fine);
                ups.setInt(3, issueId);
                ups.executeUpdate();
            }

            issue.setReturnDate(returnDate);
            issue.setFine(fine);
            issue.setStatus("Returned");
            return issue;
        } catch (SQLException e) { e.printStackTrace(); return null; }
    }

    public double calculateFine(String dueDate, String returnDate) {
        try {
            LocalDate due = LocalDate.parse(dueDate);
            LocalDate ret = LocalDate.parse(returnDate);
            long days = ChronoUnit.DAYS.between(due, ret);
            return days > 0 ? days * Issue.FINE_PER_DAY : 0;
        } catch (Exception e) { return 0; }
    }

    public long getDaysOverdue(String dueDate) {
        try {
            long days = ChronoUnit.DAYS.between(LocalDate.parse(dueDate), LocalDate.now());
            return days > 0 ? days : 0;
        } catch (Exception e) { return 0; }
    }

    public boolean deleteIssue(int id) {
        String sql = "DELETE FROM Issues WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM Issues";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private void syncOverdueStatus(Issue issue) {
        if ("Active".equals(issue.getStatus())) {
            try {
                if (LocalDate.now().isAfter(LocalDate.parse(issue.getDueDate()))) {
                    issue.setStatus("Overdue");
                    String sql = "UPDATE Issues SET status='Overdue' WHERE id=?";
                    try (Connection conn = DBConnection.getConnection();
                         PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, issue.getId());
                        ps.executeUpdate();
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private Issue mapIssue(ResultSet rs) throws SQLException {
        return new Issue(
            rs.getInt("id"),
            rs.getString("issueId"),
            rs.getInt("memberId"),
            rs.getInt("bookId"),
            rs.getString("issueDate"),
            rs.getString("dueDate"),
            rs.getString("returnDate"),
            rs.getDouble("fine"),
            rs.getString("status")
        );
    }
}
