package model;

import java.io.Serializable;
import java.time.LocalDate;

public class Loan implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String loanId;
    private final String bookId;
    private final String memberId;
    private final LocalDate issueDate;
    private LocalDate returnDate;

    public Loan(String loanId, String bookId, String memberId) {
        this.loanId = loanId; this.bookId = bookId; this.memberId = memberId;
        this.issueDate = LocalDate.now();
    }
    public String getLoanId() { return loanId; }
    public String getBookId() { return bookId; }
    public String getMemberId() { return memberId; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isActive() { return returnDate == null; }
    public void close() {
        if (!isActive()) throw new IllegalStateException("This loan has already been returned.");
        returnDate = LocalDate.now();
    }
}
