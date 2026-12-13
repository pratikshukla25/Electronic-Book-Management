import java.sql.*;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);

    // This method connects the Java program with MySQL.
    public static Connection connect() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/ebook_management";
        String username = "root";
        String password = "pratikshukla@12";
        return DriverManager.getConnection(url, username, password);
    }

    public static void main(String[] args) {
        int choice = 0;

        do {
            System.out.println("\n===== ELECTRONIC BOOK MANAGEMENT SYSTEM =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                register();
            } else if (choice == 2) {
                login();
            } else if (choice == 3) {
                System.out.println("Thank you for using the application.");
            } else {
                System.out.println("Invalid choice.");
            }
        } while (choice != 3);
    }

    // New users can create their account here.
    public static void register() {
        try {
            System.out.print("Enter name: ");
            String name = sc.nextLine();

            System.out.print("Enter email: ");
            String email = sc.nextLine();

            System.out.print("Enter password: ");
            String password = sc.nextLine();

            Connection con = connect();

            String query = "INSERT INTO users(name, email, password, role) VALUES (?, ?, ?, 'USER')";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);

            ps.executeUpdate();
            System.out.println("Registration successful.");

            con.close();
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("This email is already registered.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Checks the login details and opens the correct menu.
    public static void login() {
        try {
            System.out.print("Enter email: ");
            String email = sc.nextLine();

            System.out.print("Enter password: ");
            String password = sc.nextLine();

            Connection con = connect();

            String query = "SELECT * FROM users WHERE email = ? AND password = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("id");
                String role = rs.getString("role");

                System.out.println("Login successful.");

                if (role.equals("ADMIN")) {
                    adminMenu();
                } else {
                    userMenu(userId);
                }
            } else {
                System.out.println("Invalid email or password.");
            }

            con.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Admin can manage the book records.
    public static void adminMenu() {
        int choice = 0;

        do {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. Add Book");
            System.out.println("2. View Books");
            System.out.println("3. Search Book");
            System.out.println("4. Delete Book");
            System.out.println("5. Logout");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                addBook();
            } else if (choice == 2) {
                viewBooks();
            } else if (choice == 3) {
                searchBook();
            } else if (choice == 4) {
                deleteBook();
            } else if (choice == 5) {
                System.out.println("Admin logged out.");
            } else {
                System.out.println("Invalid choice.");
            }
        } while (choice != 5);
    }

    // Normal users can view, search, borrow and return books.
    public static void userMenu(int userId) {
        int choice = 0;

        do {
            System.out.println("\n===== USER MENU =====");
            System.out.println("1. View Books");
            System.out.println("2. Search Book");
            System.out.println("3. Borrow Book");
            System.out.println("4. Return Book");
            System.out.println("5. View My Borrowed Books");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                viewBooks();
            } else if (choice == 2) {
                searchBook();
            } else if (choice == 3) {
                borrowBook(userId);
            } else if (choice == 4) {
                returnBook(userId);
            } else if (choice == 5) {
                viewMyBooks(userId);
            } else if (choice == 6) {
                System.out.println("User logged out.");
            } else {
                System.out.println("Invalid choice.");
            }
        } while (choice != 6);
    }

    public static void addBook() {
        try {
            System.out.print("Enter book title: ");
            String title = sc.nextLine();

            System.out.print("Enter author name: ");
            String author = sc.nextLine();

            Connection con = connect();
            String query = "INSERT INTO books(title, author, available) VALUES (?, ?, TRUE)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, title);
            ps.setString(2, author);
            ps.executeUpdate();

            System.out.println("Book added successfully.");
            con.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void viewBooks() {
        try {
            Connection con = connect();
            String query = "SELECT * FROM books";
            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            System.out.println("\nID | TITLE | AUTHOR | STATUS");
            while (rs.next()) {
                String status;

                if (rs.getBoolean("available")) {
                    status = "Available";
                } else {
                    status = "Borrowed";
                }

                System.out.println(rs.getInt("id") + " | "
                        + rs.getString("title") + " | "
                        + rs.getString("author") + " | " + status);
            }

            con.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void searchBook() {
        try {
            System.out.print("Enter book title or author: ");
            String keyword = sc.nextLine();

            Connection con = connect();
            String query = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();
            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(rs.getInt("id") + " | "
                        + rs.getString("title") + " | "
                        + rs.getString("author"));
            }

            if (found == false) {
                System.out.println("Book not found.");
            }

            con.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void deleteBook() {
        try {
            System.out.print("Enter book ID to delete: ");
            int id = sc.nextInt();
            sc.nextLine();

            Connection con = connect();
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
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void borrowBook(int userId) {
        try {
            System.out.print("Enter book ID to borrow: ");
            int bookId = sc.nextInt();
            sc.nextLine();

            Connection con = connect();

            String checkQuery = "SELECT available FROM books WHERE id = ?";
            PreparedStatement check = con.prepareStatement(checkQuery);
            check.setInt(1, bookId);
            ResultSet rs = check.executeQuery();

            if (rs.next() && rs.getBoolean("available")) {
                String insertQuery = "INSERT INTO borrowed_books(user_id, book_id, borrow_date) VALUES (?, ?, CURDATE())";
                PreparedStatement insert = con.prepareStatement(insertQuery);
                insert.setInt(1, userId);
                insert.setInt(2, bookId);
                insert.executeUpdate();

                String updateQuery = "UPDATE books SET available = FALSE WHERE id = ?";
                PreparedStatement update = con.prepareStatement(updateQuery);
                update.setInt(1, bookId);
                update.executeUpdate();

                System.out.println("Book borrowed successfully.");
            } else {
                System.out.println("Book is not available or book ID is incorrect.");
            }

            con.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void returnBook(int userId) {
        try {
            System.out.print("Enter book ID to return: ");
            int bookId = sc.nextInt();
            sc.nextLine();

            Connection con = connect();

            String checkQuery = "SELECT * FROM borrowed_books WHERE user_id = ? AND book_id = ? AND return_date IS NULL";
            PreparedStatement check = con.prepareStatement(checkQuery);
            check.setInt(1, userId);
            check.setInt(2, bookId);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                String returnQuery = "UPDATE borrowed_books SET return_date = CURDATE() WHERE user_id = ? AND book_id = ? AND return_date IS NULL";
                PreparedStatement updateBorrow = con.prepareStatement(returnQuery);
                updateBorrow.setInt(1, userId);
                updateBorrow.setInt(2, bookId);
                updateBorrow.executeUpdate();

                String bookQuery = "UPDATE books SET available = TRUE WHERE id = ?";
                PreparedStatement updateBook = con.prepareStatement(bookQuery);
                updateBook.setInt(1, bookId);
                updateBook.executeUpdate();

                System.out.println("Book returned successfully.");
            } else {
                System.out.println("You have not borrowed this book.");
            }

            con.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void viewMyBooks(int userId) {
        try {
            Connection con = connect();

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
                        + " | Title: " + rs.getString("title")
                        + " | Author: " + rs.getString("author")
                        + " | Borrow date: " + rs.getDate("borrow_date"));
            }

            if (found == false) {
                System.out.println("You have not borrowed any books.");
            }

            con.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
