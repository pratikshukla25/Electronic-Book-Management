import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {
    private final JTextField nameField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public RegisterFrame() {
        setTitle("Create User Account");
        setSize(400, 260);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 12));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        form.add(new JLabel("Full name:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JButton registerButton = new JButton("Register");
        registerButton.addActionListener(e -> register());

        add(form, BorderLayout.CENTER);
        add(registerButton, BorderLayout.SOUTH);
    }

    private void register() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (name.isEmpty() || email.isEmpty() || password.length() < 6) {
            JOptionPane.showMessageDialog(this,
                    "Enter all details. Password must contain at least 6 characters.");
            return;
        }
        try {
            if (new UserDAO().register(name, email, password)) {
                JOptionPane.showMessageDialog(this, "Account created. You can now log in.");
                dispose();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not register. Check whether the email is already used.\n" + ex.getMessage());
        }
    }
}
