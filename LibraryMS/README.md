# Library Management System - Java MVC + SQL Server

## Cấu trúc dự án (MVC)

```
LibraryMS/
├── src/
│   ├── Main.java
│   ├── database/
│   │   └── DBConnection.java        ← Kết nối SQL Server
│   ├── models/
│   │   ├── Book.java
│   │   ├── Member.java
│   │   └── Issue.java
│   ├── controllers/
│   │   ├── BookController.java
│   │   ├── MemberController.java
│   │   └── IssueController.java
│   └── views/
│       ├── MainFrame.java
│       ├── DashboardView.java
│       ├── BookView.java
│       ├── MemberView.java
│       ├── IssueView.java
│       ├── ReturnView.java
│       ├── SearchView.java
│       └── ReportView.java
└── lib/
    └── mssql-jdbc-12.x.x.jre11.jar  ← SQL Server JDBC Driver
```

## Yêu cầu

- Java JDK 17+
- SQL Server 2017+ (hoặc SQL Server Express)
- Microsoft JDBC Driver for SQL Server

## Cài đặt JDBC Driver

Download tại: https://learn.microsoft.com/en-us/sql/connect/jdbc/download-microsoft-jdbc-driver-for-sql-server

Bỏ file `mssql-jdbc-xx.x.x.jreXX.jar` vào thư mục `lib/`

## Cấu hình kết nối

Mở file `src/database/DBConnection.java` và chỉnh:

```java
private static final String SERVER   = "localhost";    // IP hoặc tên server
private static final String PORT     = "1433";         // port mặc định SQL Server
private static final String DATABASE = "LibraryDB";    // tên database
private static final String USERNAME = "sa";           // username
private static final String PASSWORD = "your_password"; // password
```

## Cách compile và chạy

### Dùng Command Line

```bat
:: Tạo thư mục output
mkdir out

:: Compile (Windows)
javac -cp ".;lib/mssql-jdbc-12.6.0.jre11.jar" -d out -sourcepath src src/Main.java src/database/*.java src/models/*.java src/controllers/*.java src/views/*.java

:: Chạy
java -cp "out;lib/mssql-jdbc-12.6.0.jre11.jar" Main
```

### Dùng IntelliJ IDEA
1. File → Open → chọn thư mục `LibraryMS`
2. File → Project Structure → Libraries → thêm file JAR trong `lib/`
3. Đặt `src/` là Sources Root (chuột phải → Mark Directory as → Sources Root)
4. Chạy `Main.java`

### Dùng Eclipse
1. File → New → Java Project → chọn thư mục `LibraryMS`
2. Chuột phải project → Build Path → Add External JARs → chọn file JAR
3. Chạy `Main.java`

## Database SQL Server

Database `LibraryDB` và 3 bảng được tạo **tự động** khi chạy lần đầu:

```sql
-- Bảng sách
Books (id, isbn, title, author, genre, publisher, year, copies, available, shelf)

-- Bảng thành viên
Members (id, memberId, firstName, lastName, type, email, phone, department, joinDate, active)

-- Bảng phiếu mượn
Issues (id, issueId, memberId, bookId, issueDate, dueDate, returnDate, fine, status)
```

## Chức năng

| Module | Chức năng |
|--------|-----------|
| Dashboard | Thống kê tổng quan, recent issues, recent books |
| Books | Thêm/sửa/xóa sách, tìm kiếm, lọc genre/status |
| Members | Quản lý Student/Faculty/Staff, kích hoạt/vô hiệu hóa |
| Issue Book | Mượn sách, kiểm tra available, chọn ngày |
| Return Book | Trả sách, tự động tính phạt 5.000 VND/ngày quá hạn |
| Search | Tìm theo title, author, ISBN, genre |
| Reports | Tổng kết, sách theo genre, sách quá hạn, sách phổ biến |
