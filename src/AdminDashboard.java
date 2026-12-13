import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminDashboard extends JFrame {
    private final BookDAO bookDAO = new BookDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Title", "Author", "Category", "ISBN", "Total", "Available"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField titleField = new JTextField(12);
    private final JTextField authorField = new JTextField(12);
    private final JTextField categoryField = new JTextField(10);
    private final JTextField isbnField = new JTextField(12);
    private final JTextField copiesField = new JTextField(4);

    public AdminDashboard(User admin) {
        setTitle("Admin Dashboard - " + admin.getFullName());
        setSize(950, 570);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel("Book Management", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 21));

        JPanel form = new JPanel(new FlowLayout());
        form.setBorder(BorderFactory.createTitledBorder("Book Details"));
        form.add(new JLabel("Title:")); form.add(titleField);
        form.add(new JLabel("Author:")); form.add(authorField);
        form.add(new JLabel("Category:")); form.add(categoryField);
        form.add(new JLabel("ISBN:")); form.add(isbnField);
        form.add(new JLabel("Copies:")); form.add(copiesField);

        JButton addButton = new JButton("Add Book");
        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton clearButton = new JButton("Clear Fields");
        JButton refreshButton = new JButton("Refresh");
        JButton logoutButton = new JButton("Logout");

        addButton.addActionListener(e -> addBook());
        updateButton.addActionListener(e -> updateBook());
        deleteButton.addActionListener(e -> deleteBook());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadBooks());
        logoutButton.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        JPanel buttons = new JPanel();
        buttons.add(addButton); buttons.add(updateButton); buttons.add(deleteButton);
        buttons.add(clearButton); buttons.add(refreshButton); buttons.add(logoutButton);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                titleField.setText(model.getValueAt(r, 1).toString());
                authorField.setText(model.getValueAt(r, 2).toString());
                categoryField.setText(model.getValueAt(r, 3).toString());
                isbnField.setText(model.getValueAt(r, 4).toString());
                copiesField.setText(model.getValueAt(r, 5).toString());
            }
        });

        JPanel north = new JPanel(new BorderLayout());
        north.add(heading, BorderLayout.NORTH);
        north.add(form, BorderLayout.CENTER);
        north.add(buttons, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadBooks();
    }

    private int copies() {
        int value = Integer.parseInt(copiesField.getText().trim());
        if (value < 0) throw new NumberFormatException();
        return value;
    }

    private boolean valid() {
        if (titleField.getText().trim().isEmpty() || authorField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title and author are required.");
            return false;
        }
        try { copies(); return true; }
        catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Copies must be a whole number zero or greater.");
            return false;
        }
    }

    private void addBook() {
        if (!valid()) return;
        try {
            bookDAO.addBook(titleField.getText().trim(), authorField.getText().trim(),
                    categoryField.getText().trim(), isbnField.getText().trim(), copies());
            JOptionPane.showMessageDialog(this, "Book added.");
            clearFields(); loadBooks();
        } catch (Exception ex) { showError(ex); }
    }

    private void updateBook() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a book first."); return; }
        if (!valid()) return;
        int id = (int) model.getValueAt(row, 0);
        try {
            boolean updated = bookDAO.updateBook(id, titleField.getText().trim(),
                    authorField.getText().trim(), categoryField.getText().trim(),
                    isbnField.getText().trim(), copies());
            JOptionPane.showMessageDialog(this, updated ? "Book updated." :
                    "Update not possible. Check available copies and borrowed books.");
            loadBooks();
        } catch (Exception ex) { showError(ex); }
    }

    private void deleteBook() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a book first."); return; }
        int id = (int) model.getValueAt(row, 0);
        int answer = JOptionPane.showConfirmDialog(this, "Delete selected book?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            if (bookDAO.deleteBook(id)) JOptionPane.showMessageDialog(this, "Book deleted.");
            else JOptionPane.showMessageDialog(this, "Cannot delete a book that is currently borrowed.");
            clearFields(); loadBooks();
        } catch (Exception ex) { showError(ex); }
    }

    private void loadBooks() {
        try {
            model.setRowCount(0);
            for (Book b : bookDAO.getBooks("")) {
                model.addRow(new Object[]{b.getBookId(), b.getTitle(), b.getAuthor(),
                        b.getCategory(), b.getIsbn(), b.getTotalCopies(), b.getAvailableCopies()});
            }
        } catch (Exception ex) { showError(ex); }
    }

    private void clearFields() {
        titleField.setText(""); authorField.setText(""); categoryField.setText("");
        isbnField.setText(""); copiesField.setText(""); table.clearSelection();
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
    }
}
