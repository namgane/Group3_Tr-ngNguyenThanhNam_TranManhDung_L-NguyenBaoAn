package models;

/**
 * MODEL: Member.java
 * Đại diện cho thành viên thư viện (Student, Faculty, Staff)
 */
public class Member {
    private int id;
    private String memberId;
    private String firstName;
    private String lastName;
    private String type;       // Student | Faculty | Staff
    private String email;
    private String phone;
    private String department;
    private String joinDate;
    private boolean active;

    public Member() {}

    public Member(int id, String memberId, String firstName, String lastName,
                  String type, String email, String phone, String department,
                  String joinDate, boolean active) {
        this.id = id;
        this.memberId = memberId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.type = type;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.joinDate = joinDate;
        this.active = active;
    }

    public int getId()           { return id; }
    public String getMemberId()  { return memberId; }
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public String getType()      { return type; }
    public String getEmail()     { return email; }
    public String getPhone()     { return phone; }
    public String getDepartment(){ return department; }
    public String getJoinDate()  { return joinDate; }
    public boolean isActive()    { return active; }

    public void setId(int id)                  { this.id = id; }
    public void setMemberId(String memberId)   { this.memberId = memberId; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName)   { this.lastName = lastName; }
    public void setType(String type)           { this.type = type; }
    public void setEmail(String email)         { this.email = email; }
    public void setPhone(String phone)         { this.phone = phone; }
    public void setDepartment(String dept)     { this.department = dept; }
    public void setJoinDate(String joinDate)   { this.joinDate = joinDate; }
    public void setActive(boolean active)      { this.active = active; }

    public String getFullName() { return firstName + " " + lastName; }

    @Override
    public String toString() { return memberId + " - " + getFullName(); }
}
