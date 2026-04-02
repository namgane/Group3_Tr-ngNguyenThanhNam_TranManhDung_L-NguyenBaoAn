package controllers;

import database.DBConnection;
import models.Member;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLLER: MemberController.java
 * Nghiệp vụ thành viên - dùng SQL Server
 */
public class MemberController {

    public List<Member> getAllMembers() {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT * FROM Members ORDER BY lastName";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapMember(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Member> getActiveMembers() {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT * FROM Members WHERE active = 1 ORDER BY lastName";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapMember(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Member> searchMembers(String keyword, String type) {
        List<Member> list = new ArrayList<>();
        String kw = "%" + (keyword == null ? "" : keyword.toLowerCase()) + "%";
        StringBuilder sql = new StringBuilder(
            "SELECT * FROM Members WHERE (LOWER(firstName) LIKE ? OR LOWER(lastName) LIKE ? OR LOWER(memberId) LIKE ? OR LOWER(email) LIKE ?)");
        if (type != null && !type.isEmpty()) sql.append(" AND type = ?");
        sql.append(" ORDER BY lastName");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, kw); ps.setString(2, kw);
            ps.setString(3, kw); ps.setString(4, kw);
            if (type != null && !type.isEmpty()) ps.setString(5, type);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapMember(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Member getMemberById(int id) {
        String sql = "SELECT * FROM Members WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapMember(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean memberIdExists(String memberId) {
        String sql = "SELECT COUNT(*) FROM Members WHERE memberId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean addMember(Member member) {
        String sql = "INSERT INTO Members (memberId, firstName, lastName, type, email, phone, department, joinDate, active) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, member.getMemberId());
            ps.setString(2, member.getFirstName());
            ps.setString(3, member.getLastName());
            ps.setString(4, member.getType());
            ps.setString(5, member.getEmail());
            ps.setString(6, member.getPhone());
            ps.setString(7, member.getDepartment());
            ps.setString(8, LocalDate.now().toString());
            ps.setInt(9, 1);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateMember(Member member) {
        String sql = "UPDATE Members SET firstName=?, lastName=?, type=?, email=?, phone=?, department=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, member.getFirstName());
            ps.setString(2, member.getLastName());
            ps.setString(3, member.getType());
            ps.setString(4, member.getEmail());
            ps.setString(5, member.getPhone());
            ps.setString(6, member.getDepartment());
            ps.setInt(7, member.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteMember(int id) {
        String sql = "DELETE FROM Members WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean toggleActive(int id, boolean active) {
        String sql = "UPDATE Members SET active = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, active ? 1 : 0);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Member mapMember(ResultSet rs) throws SQLException {
        return new Member(
            rs.getInt("id"),
            rs.getString("memberId"),
            rs.getString("firstName"),
            rs.getString("lastName"),
            rs.getString("type"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("department"),
            rs.getString("joinDate"),
            rs.getInt("active") == 1
        );
    }
}
