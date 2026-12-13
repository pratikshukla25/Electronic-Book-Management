import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {
    public static boolean register(String name, String email, String password)
            throws SQLException {
        Connection con = DBConnection.getConnection();

        String checkQuery = "SELECT * FROM users WHERE email = ?";
        PreparedStatement check = con.prepareStatement(checkQuery);
        check.setString(1, email);
        ResultSet rs = check.executeQuery();

        if (rs.next()) {
            con.close();
            return false;
        }

        String query = "INSERT INTO users(name, email, password, role) VALUES (?, ?, ?, 'USER')";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, name);
        ps.setString(2, email);
        ps.setString(3, password);
        ps.executeUpdate();

        con.close();
        return true;
    }

    public static User login(String email, String password) throws SQLException {
        Connection con = DBConnection.getConnection();

        String query = "SELECT * FROM users WHERE email = ? AND password = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, email);
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            User user = new User(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("role")
            );
            con.close();
            return user;
        }

        con.close();
        return null;
    }
}
