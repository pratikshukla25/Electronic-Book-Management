import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    public LoginFrame() {
        setTitle("Electronic Book Management System - Login");
        setSize(430, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel("Electronic Book Management System", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 12));
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Create Account");
        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> new RegisterFrame().setVisible(true));

        JPanel buttons = new JPanel();
        buttons.add(loginButton);
        buttons.add(registerButton);

        JPanel content = new JPanel(new BorderLayout(12, 18));
        content.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        content.add(heading, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        add(content);
    }

    private void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter email and password.");
            return;
        }
        try {
            User user = new UserDAO().login(email, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid email or password.");
            } else {
                dispose();
                if ("ADMIN".equals(user.getRole())) {
                    new AdminDashboard(user).setVisible(true);
                } else {
                    new UserDashboard(user).setVisible(true);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
}
