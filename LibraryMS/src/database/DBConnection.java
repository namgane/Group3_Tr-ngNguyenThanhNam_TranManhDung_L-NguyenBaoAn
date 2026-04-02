package database;

import java.sql.*;

public class DBConnection {

    private static final String SERVER   = "localhost";
    private static final String PORT     = "1433";
    private static final String DATABASE = "LibraryDB";
    private static final String USERNAME = "sa";
    private static final String PASSWORD = "your_password";

    private static final String URL =
        "jdbc:sqlserver://" + SERVER + ":" + PORT
        + ";databaseName=" + DATABASE
        + ";encrypt=false"
        + ";trustServerCertificate=true";

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("[DB] Connected: " + DATABASE);
            } catch (ClassNotFoundException e) {
                throw new SQLException("JDBC Driver not found!", e);
            }
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void initDatabase() {
        createDatabaseIfNotExists();

        String createBooks =
            "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Books' AND xtype='U') " +
            "CREATE TABLE Books (" +
            "  id         INT IDENTITY(1,1) PRIMARY KEY," +
            "  subject    NVARCHAR(100)," +
            "  title      NVARCHAR(200) NOT NULL," +
            "  author     NVARCHAR(100) NOT NULL," +
            "  publisher  NVARCHAR(100)," +
            "  copyright  INT," +
            "  edition    INT," +
            "  pages      INT," +
            "  copies     INT DEFAULT 1," +
            "  isbn       NVARCHAR(50)," +
            "  library    NVARCHAR(100)," +
            "  available  INT DEFAULT 1," +
            "  shelf      NVARCHAR(20)" +
            ")";

        String createMembers =
            "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Members' AND xtype='U') " +
            "CREATE TABLE Members (" +
            "  id         INT IDENTITY(1,1) PRIMARY KEY," +
            "  memberId   NVARCHAR(20)  NOT NULL UNIQUE," +
            "  firstName  NVARCHAR(50)  NOT NULL," +
            "  lastName   NVARCHAR(50)  NOT NULL," +
            "  type       NVARCHAR(20)," +
            "  email      NVARCHAR(100)," +
            "  phone      NVARCHAR(20)," +
            "  department NVARCHAR(100)," +
            "  joinDate   NVARCHAR(20)," +
            "  active     INT DEFAULT 1" +
            ")";

        String createIssues =
            "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Issues' AND xtype='U') " +
            "CREATE TABLE Issues (" +
            "  id         INT IDENTITY(1,1) PRIMARY KEY," +
            "  issueId    NVARCHAR(20)  NOT NULL," +
            "  memberId   INT," +
            "  bookId     INT," +
            "  issueDate  NVARCHAR(20)," +
            "  dueDate    NVARCHAR(20)," +
            "  returnDate NVARCHAR(20)," +
            "  fine       FLOAT DEFAULT 0," +
            "  status     NVARCHAR(20) DEFAULT 'Active'" +
            ")";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createBooks);
            stmt.execute(createMembers);
            stmt.execute(createIssues);
            System.out.println("[DB] Tables ready.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private static void createDatabaseIfNotExists() {
        String masterUrl =
            "jdbc:sqlserver://" + SERVER + ":" + PORT
            + ";databaseName=master;encrypt=false;trustServerCertificate=true";
        String sql = "IF NOT EXISTS (SELECT name FROM sys.databases WHERE name='"
            + DATABASE + "') CREATE DATABASE " + DATABASE;
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            try (Connection conn = DriverManager.getConnection(masterUrl, USERNAME, PASSWORD);
                 Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
                System.out.println("[DB] Database '" + DATABASE + "' ready.");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}
