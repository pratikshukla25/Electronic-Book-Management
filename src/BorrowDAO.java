import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BorrowDAO {
    public boolean borrowBook(int userId, int bookId) throws SQLException {
        String update = "UPDATE books SET available_copies=available_copies-1 WHERE book_id=? AND available_copies>0";
        String insert = "INSERT INTO borrowed_books(user_id,book_id,borrow_date,status) VALUES(?,?,CURDATE(),'BORROWED')";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement up = con.prepareStatement(update);
                 PreparedStatement in = con.prepareStatement(insert)) {
                up.setInt(1, bookId);
                if (up.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }
                in.setInt(1, userId);
                in.setInt(2, bookId);
                in.executeUpdate();
                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public boolean returnBook(int borrowId, int userId) throws SQLException {
        String updateBorrow = "UPDATE borrowed_books SET status='RETURNED', return_date=CURDATE() " +
                "WHERE borrow_id=? AND user_id=? AND status='BORROWED'";
        String updateBook = "UPDATE books SET available_copies=available_copies+1 " +
                "WHERE book_id=(SELECT book_id FROM borrowed_books WHERE borrow_id=?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement first = con.prepareStatement(updateBorrow);
                 PreparedStatement second = con.prepareStatement(updateBook)) {
                first.setInt(1, borrowId);
                first.setInt(2, userId);
                if (first.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }
                second.setInt(1, borrowId);
                second.executeUpdate();
                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<String[]> getUserBorrowings(int userId) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT bb.borrow_id,b.title,bb.borrow_date,bb.status " +
                "FROM borrowed_books bb JOIN books b ON bb.book_id=b.book_id " +
                "WHERE bb.user_id=? ORDER BY bb.borrow_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{String.valueOf(rs.getInt("borrow_id")),
                            rs.getString("title"), rs.getString("borrow_date"), rs.getString("status")});
                }
            }
        }
        return rows;
    }
}
