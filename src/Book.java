public class Book {
    private final int bookId;
    private final String title;
    private final String author;
    private final String category;
    private final String isbn;
    private final int totalCopies;
    private final int availableCopies;

    public Book(int bookId, String title, String author, String category,
                String isbn, int totalCopies, int availableCopies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isbn = isbn;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public String getIsbn() { return isbn; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }

    @Override
    public String toString() {
        return bookId + " | " + title + " | " + author + " | "
                + category + " | Available: " + availableCopies;
    }
}
