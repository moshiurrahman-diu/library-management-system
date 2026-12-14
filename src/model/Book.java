package model;

import java.io.Serializable;

public class Book implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String bookId;
    private String title;
    private String author;
    private String category;
    private int totalCopies;
    private int availableCopies;

    public Book(String bookId, String title, String author, String category, int copies) {
        this.bookId = requireText(bookId, "Book ID");
        setTitle(title);
        setAuthor(author);
        setCategory(category);
        if (copies < 1) throw new IllegalArgumentException("Copies must be at least 1.");
        this.totalCopies = copies;
        this.availableCopies = copies;
    }
    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }
    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public void setTitle(String title) { this.title = requireText(title, "Title"); }
    public void setAuthor(String author) { this.author = requireText(author, "Author"); }
    public void setCategory(String category) { this.category = requireText(category, "Category"); }
    public void setTotalCopies(int copies) {
        if (copies < 1 || copies < totalCopies - availableCopies)
            throw new IllegalArgumentException("Total copies cannot be less than copies currently issued.");
        int issued = totalCopies - availableCopies;
        totalCopies = copies;
        availableCopies = copies - issued;
    }
    public void issueOne() {
        if (availableCopies <= 0) throw new IllegalStateException("No copies of this book are currently available.");
        availableCopies--;
    }
    public void returnOne() {
        if (availableCopies >= totalCopies) throw new IllegalStateException("All copies are already in the library.");
        availableCopies++;
    }
}
