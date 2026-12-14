package model;

public class StudentMember extends LibraryUser {
    private static final long serialVersionUID = 1L;
    public StudentMember(String id, String name, String email) { super(id, name, email); }
    @Override public int getBorrowingLimit() { return 3; }
    @Override public String getMemberType() { return "Student"; }
}
