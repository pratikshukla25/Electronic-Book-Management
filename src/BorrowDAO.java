import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BorrowDAO {
    public static void borrowBook(int userId, int bookId) throws SQLException {
        Connection con = DBConnection.getConnection();

        String checkQuery = "SELECT available FROM books WHERE id = ?";
        PreparedStatement check = con.prepareStatement(checkQuery);
        check.setInt(1, bookId);
        ResultSet rs = check.executeQuery();

        if (rs.next() && rs.getBoolean("available")) {
            String borrowQuery = "INSERT INTO borrowed_books(user_id, book_id, borrow_date) VALUES (?, ?, CURDATE())";
            PreparedStatement borrow = con.prepareStatement(borrowQuery);
            borrow.setInt(1, userId);
            borrow.setInt(2, bookId);
            borrow.executeUpdate();

            String updateQuery = "UPDATE books SET available = false WHERE id = ?";
            PreparedStatement update = con.prepareStatement(updateQuery);
            update.setInt(1, bookId);
            update.executeUpdate();

            System.out.println("Book borrowed successfully.");
        } else {
            System.out.println("Book is not available.");
        }

        con.close();
    }

    public static void returnBook(int userId, int bookId) throws SQLException {
        Connection con = DBConnection.getConnection();

        String checkQuery = "SELECT * FROM borrowed_books "
                + "WHERE user_id = ? AND book_id = ? AND return_date IS NULL";
        PreparedStatement check = con.prepareStatement(checkQuery);
        check.setInt(1, userId);
        check.setInt(2, bookId);
        ResultSet rs = check.executeQuery();

        if (rs.next()) {
            String returnQuery = "UPDATE borrowed_books SET return_date = CURDATE() "
                    + "WHERE user_id = ? AND book_id = ? AND return_date IS NULL";
            PreparedStatement updateBorrow = con.prepareStatement(returnQuery);
            updateBorrow.setInt(1, userId);
            updateBorrow.setInt(2, bookId);
            updateBorrow.executeUpdate();

            String bookQuery = "UPDATE books SET available = true WHERE id = ?";
            PreparedStatement updateBook = con.prepareStatement(bookQuery);
            updateBook.setInt(1, bookId);
            updateBook.executeUpdate();

            System.out.println("Book returned successfully.");
        } else {
            System.out.println("Borrow record not found.");
        }

        con.close();
    }

    public static void viewMyBooks(int userId) throws SQLException {
        Connection con = DBConnection.getConnection();

        String query = "SELECT books.id, books.title, books.author, borrowed_books.borrow_date "
                + "FROM books JOIN borrowed_books ON books.id = borrowed_books.book_id "
                + "WHERE borrowed_books.user_id = ? AND borrowed_books.return_date IS NULL";

        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();

        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.println("Book ID: " + rs.getInt("id")
                    + " | " + rs.getString("title")
                    + " | Author: " + rs.getString("author")
                    + " | Borrowed on: " + rs.getDate("borrow_date"));
        }

        if (!found) {
            System.out.println("You have not borrowed any books.");
        }

        con.close();
    }
}
