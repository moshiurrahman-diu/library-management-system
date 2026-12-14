package model;

public class FacultyMember extends LibraryUser {
    private static final long serialVersionUID = 1L;
    public FacultyMember(String id, String name, String email) { super(id, name, email); }
    @Override public int getBorrowingLimit() { return 5; }
    @Override public String getMemberType() { return "Faculty"; }
}
