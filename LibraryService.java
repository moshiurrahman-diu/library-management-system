package service;

import java.util.*;
import model.*;

public class LibraryService {
    private final List<Book> books = new ArrayList<>();
    private final List<LibraryUser> users = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();
    private int nextLoanNumber = 1;

    public LibraryService() {
        Object[] data = DataStore.load();
        books.addAll(castBooks(data[0]));
        users.addAll(castUsers(data[1]));
        loans.addAll(castLoans(data[2]));
        for (Loan loan : loans) {
            try { nextLoanNumber = Math.max(nextLoanNumber, Integer.parseInt(loan.getLoanId().replace("L", "")) + 1); }
            catch (NumberFormatException ignored) { /* Existing custom loan IDs do not affect generated IDs. */ }
        }
    }
    @SuppressWarnings("unchecked") private List<Book> castBooks(Object o) { return (List<Book>) o; }
    @SuppressWarnings("unchecked") private List<LibraryUser> castUsers(Object o) { return (List<LibraryUser>) o; }
    @SuppressWarnings("unchecked") private List<Loan> castLoans(Object o) { return (List<Loan>) o; }

    private void persist() { DataStore.save(books, users, loans); }
    public List<Book> getBooks() { return Collections.unmodifiableList(books); }
    public List<LibraryUser> getUsers() { return Collections.unmodifiableList(users); }
    public List<Loan> getLoans() { return Collections.unmodifiableList(loans); }

    public void addBook(Book book) {
        if (findBook(book.getBookId()) != null) throw new IllegalArgumentException("A book with this ID already exists.");
        books.add(book); persist();
    }
    public void updateBook(String id, String title, String author, String category, int copies) {
        Book b = requireBook(id);
        if (title == null || title.trim().isEmpty() || author == null || author.trim().isEmpty()
                || category == null || category.trim().isEmpty())
            throw new IllegalArgumentException("Title, author, and category are required.");
        if (copies < 1 || copies < b.getTotalCopies() - b.getAvailableCopies())
            throw new IllegalArgumentException("Total copies cannot be less than copies currently issued.");
        b.setTitle(title); b.setAuthor(author); b.setCategory(category); b.setTotalCopies(copies); persist();
    }
    public void deleteBook(String id) {
        Book b = requireBook(id);
        if (hasActiveLoanForBook(id)) throw new IllegalStateException("This book cannot be deleted while copies are issued.");
        books.remove(b); persist();
    }
    public Book findBook(String id) {
        if (id == null) return null;
        for (Book b : books) if (b.getBookId().equalsIgnoreCase(id.trim())) return b;
        return null;
    }
    // Overloaded search: the one-argument version searches every supported field.
    public List<Book> searchBooks(String query, String field) {
        String q = query == null ? "" : query.trim().toLowerCase();
        String f = field == null ? "all" : field.trim().toLowerCase();
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            boolean match;
            switch (f) {
                case "id": match = b.getBookId().toLowerCase().contains(q); break;
                case "title": match = b.getTitle().toLowerCase().contains(q); break;
                case "author": match = b.getAuthor().toLowerCase().contains(q); break;
                case "category": match = b.getCategory().toLowerCase().contains(q); break;
                case "all": match = b.getBookId().toLowerCase().contains(q) || b.getTitle().toLowerCase().contains(q)
                        || b.getAuthor().toLowerCase().contains(q) || b.getCategory().toLowerCase().contains(q); break;
                default: throw new IllegalArgumentException("Search field must be ID, title, author, category, or all.");
            }
            if (match) result.add(b);
        }
        return result;
    }
    public List<Book> searchBooks(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Book> result = new ArrayList<>();
        for (Book b : books)
            if (b.getBookId().toLowerCase().contains(q) || b.getTitle().toLowerCase().contains(q)
                    || b.getAuthor().toLowerCase().contains(q) || b.getCategory().toLowerCase().contains(q)) result.add(b);
        return result;
    }
    public void registerUser(LibraryUser user) {
        if (findUser(user.getMemberId()) != null) throw new IllegalArgumentException("A member with this ID already exists.");
        users.add(user); persist();
    }
    public LibraryUser findUser(String id) {
        if (id == null) return null;
        for (LibraryUser u : users) if (u.getMemberId().equalsIgnoreCase(id.trim())) return u;
        return null;
    }
    public void issueBook(String bookId, String memberId) {
        Book b = requireBook(bookId);
        LibraryUser u = requireUser(memberId);
        long active = loans.stream().filter(l -> l.isActive() && l.getMemberId().equalsIgnoreCase(memberId.trim())).count();
        if (active >= u.getBorrowingLimit()) throw new IllegalStateException(u.getMemberType() + " borrowing limit is " + u.getBorrowingLimit() + ".");
        b.issueOne();
        loans.add(new Loan(String.format("L%04d", nextLoanNumber++), b.getBookId(), u.getMemberId()));
        persist();
    }
    public void returnBook(String loanId) {
        Loan loan = null;
        for (Loan l : loans) if (l.getLoanId().equalsIgnoreCase(loanId.trim())) { loan = l; break; }
        if (loan == null) throw new IllegalArgumentException("Loan record was not found.");
        if (!loan.isActive()) throw new IllegalStateException("This book has already been returned.");
        requireBook(loan.getBookId()).returnOne();
        loan.close(); persist();
    }
    public long countActiveLoans(String memberId) {
        return loans.stream().filter(l -> l.isActive() && l.getMemberId().equalsIgnoreCase(memberId)).count();
    }
    private Book requireBook(String id) {
        Book b = findBook(id);
        if (b == null) throw new IllegalArgumentException("Book ID was not found.");
        return b;
    }
    private LibraryUser requireUser(String id) {
        LibraryUser u = findUser(id);
        if (u == null) throw new IllegalArgumentException("Member ID was not found.");
        return u;
    }
    private boolean hasActiveLoanForBook(String id) {
        return loans.stream().anyMatch(l -> l.isActive() && l.getBookId().equalsIgnoreCase(id));
    }
}
