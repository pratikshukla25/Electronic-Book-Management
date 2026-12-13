import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserDashboard extends JFrame {
    private final User user;
    private final BookDAO bookDAO = new BookDAO();
    private final BorrowDAO borrowDAO = new BorrowDAO();
    private final JTextField searchField = new JTextField(18);
    private final DefaultTableModel bookModel = new DefaultTableModel(
            new String[]{"ID", "Title", "Author", "Category", "Available"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable bookTable = new JTable(bookModel);
    private final DefaultTableModel borrowModel = new DefaultTableModel(
            new String[]{"Borrow ID", "Book", "Borrow Date", "Status"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable borrowTable = new JTable(borrowModel);

    public UserDashboard(User user) {
        this.user = user;
        setTitle("User Dashboard - " + user.getFullName());
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel welcome = new JLabel("Welcome, " + user.getFullName());
        welcome.setFont(new Font("Arial", Font.BOLD, 18));

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");
        JButton borrowButton = new JButton("Borrow Selected Book");
        JButton returnButton = new JButton("Return Selected Book");
        JButton logoutButton = new JButton("Logout");

        searchButton.addActionListener(e -> loadBooks());
        refreshButton.addActionListener(e -> { searchField.setText(""); loadBooks(); loadBorrowings(); });
        borrowButton.addActionListener(e -> borrowSelected());
        returnButton.addActionListener(e -> returnSelected());
        logoutButton.addActionListener(e -> logout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(welcome);
        top.add(Box.createHorizontalStrut(25));
        top.add(new JLabel("Search:"));
        top.add(searchField);
        top.add(searchButton);
        top.add(refreshButton);

        JPanel bookButtons = new JPanel();
        bookButtons.add(borrowButton);
        JPanel borrowButtons = new JPanel();
        borrowButtons.add(returnButton);
        borrowButtons.add(logoutButton);

        JPanel booksPanel = new JPanel(new BorderLayout(5, 5));
        booksPanel.setBorder(BorderFactory.createTitledBorder("Available Books"));
        booksPanel.add(new JScrollPane(bookTable), BorderLayout.CENTER);
        booksPanel.add(bookButtons, BorderLayout.SOUTH);

        JPanel borrowPanel = new JPanel(new BorderLayout(5, 5));
        borrowPanel.setBorder(BorderFactory.createTitledBorder("My Borrowing History"));
        borrowPanel.add(new JScrollPane(borrowTable), BorderLayout.CENTER);
        borrowPanel.add(borrowButtons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, booksPanel, borrowPanel);
        split.setResizeWeight(0.55);
        add(top, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        loadBooks();
        loadBorrowings();
    }

    private void loadBooks() {
        try {
            bookModel.setRowCount(0);
            List<Book> books = bookDAO.getBooks(searchField.getText());
            for (Book b : books) {
                bookModel.addRow(new Object[]{b.getBookId(), b.getTitle(), b.getAuthor(),
                        b.getCategory(), b.getAvailableCopies()});
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void loadBorrowings() {
        try {
            borrowModel.setRowCount(0);
            for (String[] row : borrowDAO.getUserBorrowings(user.getUserId())) {
                borrowModel.addRow(row);
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void borrowSelected() {
        int row = bookTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a book first."); return; }
        int id = (int) bookModel.getValueAt(row, 0);
        try {
            if (borrowDAO.borrowBook(user.getUserId(), id)) {
                JOptionPane.showMessageDialog(this, "Book borrowed successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "No copies are currently available.");
            }
            loadBooks();
            loadBorrowings();
        } catch (Exception ex) { showError(ex); }
    }

    private void returnSelected() {
        int row = borrowTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a borrowing record first."); return; }
        int id = Integer.parseInt(borrowModel.getValueAt(row, 0).toString());
        try {
            if (borrowDAO.returnBook(id, user.getUserId())) {
                JOptionPane.showMessageDialog(this, "Book returned successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "This book is already returned.");
            }
            loadBooks();
            loadBorrowings();
        } catch (Exception ex) { showError(ex); }
    }

    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
    }
}
