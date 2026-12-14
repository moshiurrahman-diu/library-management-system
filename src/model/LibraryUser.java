package model;

import java.io.Serializable;

public abstract class LibraryUser implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String memberId;
    private String name;
    private String email;

    protected LibraryUser(String memberId, String name, String email) {
        this.memberId = text(memberId, "Member ID");
        setName(name);
        setEmail(email);
    }
    private static String text(String value, String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }
    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public void setName(String name) { this.name = text(name, "Name"); }
    public void setEmail(String email) {
        String v = text(email, "Email");
        if (!v.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new IllegalArgumentException("Please enter a valid email address.");
        this.email = v;
    }
    public abstract int getBorrowingLimit();
    public abstract String getMemberType();
    public String getSummary() { return getMemberType() + " - " + name + " (" + memberId + ")"; }
}
