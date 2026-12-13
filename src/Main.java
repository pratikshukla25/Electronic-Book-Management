import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;

        do {
            System.out.println("\n===== ELECTRONIC BOOK MANAGEMENT SYSTEM =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            try {
                switch (choice) {
                    case 1:
                        register();
                        break;
                    case 2:
                        login();
                        break;
                    case 3:
                        System.out.println("Thank you!");
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        } while (choice != 3);
    }

    static void register() throws SQLException {
        System.out.print("Enter name: ");
        String name = sc.nextLine();

        System.out.print("Enter email: ");
        String email = sc.nextLine();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        if (UserDAO.register(name, email, password)) {
            System.out.println("Registration successful.");
        } else {
            System.out.println("Email already exists.");
        }
    }

    static void login() throws SQLException {
        System.out.print("Enter email: ");
        String email = sc.nextLine();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        User user = UserDAO.login(email, password);

        if (user == null) {
            System.out.println("Invalid email or password.");
        } else if (user.getRole().equals("ADMIN")) {
            adminMenu();
        } else {
            userMenu(user);
        }
    }

    static void adminMenu() throws SQLException {
        int choice;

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

            switch (choice) {
                case 1:
                    System.out.print("Enter book title: ");
                    String title = sc.nextLine();
                    System.out.print("Enter author name: ");
                    String author = sc.nextLine();
                    BookDAO.addBook(title, author);
                    break;
                case 2:
                    BookDAO.viewBooks();
                    break;
                case 3:
                    System.out.print("Enter title or author: ");
                    BookDAO.searchBook(sc.nextLine());
                    break;
                case 4:
                    System.out.print("Enter book ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    BookDAO.deleteBook(id);
                    break;
                case 5:
                    System.out.println("Admin logged out.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 5);
    }

    static void userMenu(User user) throws SQLException {
        int choice;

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

            switch (choice) {
                case 1:
                    BookDAO.viewBooks();
                    break;
                case 2:
                    System.out.print("Enter title or author: ");
                    BookDAO.searchBook(sc.nextLine());
                    break;
                case 3:
                    System.out.print("Enter book ID: ");
                    int borrowId = sc.nextInt();
                    sc.nextLine();
                    BorrowDAO.borrowBook(user.getId(), borrowId);
                    break;
                case 4:
                    System.out.print("Enter book ID: ");
                    int returnId = sc.nextInt();
                    sc.nextLine();
                    BorrowDAO.returnBook(user.getId(), returnId);
                    break;
                case 5:
                    BorrowDAO.viewMyBooks(user.getId());
                    break;
                case 6:
                    System.out.println("User logged out.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 6);
    }
}
