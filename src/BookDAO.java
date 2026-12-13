import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BookDAO {
    public static void addBook(String title, String author) throws SQLException {
        Connection con = DBConnection.getConnection();

        String query = "INSERT INTO books(title, author, available) VALUES (?, ?, true)";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, title);
        ps.setString(2, author);
        ps.executeUpdate();

        System.out.println("Book added successfully.");
        con.close();
    }

    public static void viewBooks() throws SQLException {
        Connection con = DBConnection.getConnection();

        String query = "SELECT * FROM books";
        PreparedStatement ps = con.prepareStatement(query);
        ResultSet rs = ps.executeQuery();

        System.out.println("\nID\tTITLE\t\tAUTHOR\t\tSTATUS");
        while (rs.next()) {
            String status;
            if (rs.getBoolean("available")) {
                status = "Available";
            } else {
                status = "Borrowed";
            }

            System.out.println(rs.getInt("id") + "\t"
                    + rs.getString("title") + "\t\t"
                    + rs.getString("author") + "\t\t" + status);
        }

        con.close();
    }

    public static void searchBook(String keyword) throws SQLException {
        Connection con = DBConnection.getConnection();

        String query = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, "%" + keyword + "%");
        ps.setString(2, "%" + keyword + "%");

        ResultSet rs = ps.executeQuery();

        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.println(rs.getInt("id") + " - "
                    + rs.getString("title") + " - "
                    + rs.getString("author"));
        }

        if (!found) {
            System.out.println("Book not found.");
        }

        con.close();
    }

    public static void deleteBook(int id) throws SQLException {
        Connection con = DBConnection.getConnection();

        String query = "DELETE FROM books WHERE id = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, id);

        int result = ps.executeUpdate();
        if (result > 0) {
            System.out.println("Book deleted successfully.");
        } else {
            System.out.println("Book ID not found.");
        }

        con.close();
    }
}
