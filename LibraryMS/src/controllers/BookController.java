package controllers;

import database.DBConnection;
import models.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookController {

    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Books ORDER BY id")) {
            while (rs.next()) list.add(mapBook(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Book> getAvailableBooks() {
        List<Book> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Books WHERE available > 0 ORDER BY id")) {
            while (rs.next()) list.add(mapBook(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Book> searchBooks(String keyword, String subject) {
        List<Book> list = new ArrayList<>();
        String kw = "%" + (keyword == null ? "" : keyword.toLowerCase()) + "%";
        StringBuilder sql = new StringBuilder(
            "SELECT * FROM Books WHERE (LOWER(title) LIKE ? OR LOWER(author) LIKE ? OR LOWER(isbn) LIKE ? OR LOWER(subject) LIKE ?)");
        if (subject != null && !subject.isEmpty()) sql.append(" AND subject = ?");
        sql.append(" ORDER BY id");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, kw); ps.setString(2, kw);
            ps.setString(3, kw); ps.setString(4, kw);
            if (subject != null && !subject.isEmpty()) ps.setString(5, subject);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBook(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Book getBookById(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM Books WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBook(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean addBook(Book b) {
        String sql = "INSERT INTO Books (subject,title,author,publisher,copyright,edition,pages,copies,isbn,library,available,shelf) " +
                     "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getSubject());
            ps.setString(2, b.getTitle());
            ps.setString(3, b.getAuthor());
            ps.setString(4, b.getPublisher());
            ps.setInt(5, b.getCopyright());
            ps.setInt(6, b.getEdition());
            ps.setInt(7, b.getPages());
            ps.setInt(8, b.getCopies());
            ps.setString(9, b.getIsbn());
            ps.setString(10, b.getLibrary());
            ps.setInt(11, b.getCopies());
            ps.setString(12, b.getShelf());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateBook(Book b) {
        String sql = "UPDATE Books SET subject=?,title=?,author=?,publisher=?,copyright=?,edition=?,pages=?,copies=?,isbn=?,library=?,shelf=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getSubject());
            ps.setString(2, b.getTitle());
            ps.setString(3, b.getAuthor());
            ps.setString(4, b.getPublisher());
            ps.setInt(5, b.getCopyright());
            ps.setInt(6, b.getEdition());
            ps.setInt(7, b.getPages());
            ps.setInt(8, b.getCopies());
            ps.setString(9, b.getIsbn());
            ps.setString(10, b.getLibrary());
            ps.setString(11, b.getShelf());
            ps.setInt(12, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteBook(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Books WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean decreaseAvailable(int bookId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE Books SET available=available-1 WHERE id=? AND available>0")) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean increaseAvailable(int bookId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE Books SET available=available+1 WHERE id=? AND available<copies")) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Book mapBook(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("id"),
            rs.getString("subject"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("publisher"),
            rs.getInt("copyright"),
            rs.getInt("edition"),
            rs.getInt("pages"),
            rs.getInt("copies"),
            rs.getString("isbn"),
            rs.getString("library"),
            rs.getInt("available"),
            rs.getString("shelf")
        );
    }
}
