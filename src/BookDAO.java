import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    public List<Book> getBooks(String search) throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR category LIKE ? ORDER BY title";
        String term = "%" + (search == null ? "" : search.trim()) + "%";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, term);
            ps.setString(2, term);
            ps.setString(3, term);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapBook(rs));
                }
            }
        }
        return books;
    }

    public boolean addBook(String title, String author, String category, String isbn, int copies)
            throws SQLException {
        String sql = "INSERT INTO books(title,author,category,isbn,total_copies,available_copies) VALUES(?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, category);
            ps.setString(4, isbn);
            ps.setInt(5, copies);
            ps.setInt(6, copies);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean updateBook(int id, String title, String author, String category, String isbn, int total)
            throws SQLException {
        String sql = "UPDATE books SET title=?, author=?, category=?, isbn=?, " +
                "available_copies=available_copies + (? - total_copies), total_copies=? " +
                "WHERE book_id=? AND available_copies + (? - total_copies) >= 0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, category);
            ps.setString(4, isbn);
            ps.setInt(5, total);
            ps.setInt(6, total);
            ps.setInt(7, id);
            ps.setInt(8, total);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean deleteBook(int id) throws SQLException {
        String sql = "DELETE FROM books WHERE book_id=? AND NOT EXISTS " +
                "(SELECT 1 FROM borrowed_books WHERE book_id=? AND status='BORROWED')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    private Book mapBook(ResultSet rs) throws SQLException {
        return new Book(rs.getInt("book_id"), rs.getString("title"), rs.getString("author"),
                rs.getString("category"), rs.getString("isbn"),
                rs.getInt("total_copies"), rs.getInt("available_copies"));
    }
}
