package models;

/**
 * MODEL: Issue.java
 * Đại diện cho phiếu mượn/trả sách
 */
public class Issue {
    private int id;
    private String issueId;
    private int memberId;
    private int bookId;
    private String issueDate;
    private String dueDate;
    private String returnDate;
    private double fine;
    private String status;   // Active | Overdue | Returned

    public static final double FINE_PER_DAY = 5000.0; // VND

    public Issue() {}

    public Issue(int id, String issueId, int memberId, int bookId,
                 String issueDate, String dueDate, String returnDate,
                 double fine, String status) {
        this.id = id;
        this.issueId = issueId;
        this.memberId = memberId;
        this.bookId = bookId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
        this.status = status;
    }

    public int getId()           { return id; }
    public String getIssueId()   { return issueId; }
    public int getMemberId()     { return memberId; }
    public int getBookId()       { return bookId; }
    public String getIssueDate() { return issueDate; }
    public String getDueDate()   { return dueDate; }
    public String getReturnDate(){ return returnDate; }
    public double getFine()      { return fine; }
    public String getStatus()    { return status; }

    public void setId(int id)                  { this.id = id; }
    public void setIssueId(String issueId)     { this.issueId = issueId; }
    public void setMemberId(int memberId)      { this.memberId = memberId; }
    public void setBookId(int bookId)          { this.bookId = bookId; }
    public void setIssueDate(String issueDate) { this.issueDate = issueDate; }
    public void setDueDate(String dueDate)     { this.dueDate = dueDate; }
    public void setReturnDate(String returnDate){ this.returnDate = returnDate; }
    public void setFine(double fine)           { this.fine = fine; }
    public void setStatus(String status)       { this.status = status; }

    @Override
    public String toString() { return issueId + " [" + status + "]"; }
}
