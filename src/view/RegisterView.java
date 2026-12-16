
package view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import controller.UserCtrl;
import model.User;

public class RegisterView extends JFrame {

    private final JTextField txtFullName = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JPasswordField txtConfirmPassword = new JPasswordField(18);
    private final JTextField txtWeeklyHours = new JTextField(18);

    private final JButton btnRegister = new JButton("Register");
    private final JButton btnBack = new JButton("Back to Login");

    private final UserCtrl userCtrl = new UserCtrl();

    public RegisterView() {

        setTitle("Smart Study Planner - Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 460);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel lblTitle = new JLabel(
                "Create Account",
                SwingConstants.CENTER
        );

        lblTitle.setFont(lblTitle.getFont().deriveFont(18f));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        panel.add(lblTitle, gbc);

        // Form rows
        gbc.gridwidth = 1;

        addRow(panel, gbc, 1, "Full Name:", txtFullName);
        addRow(panel, gbc, 2, "Email:", txtEmail);
        addRow(panel, gbc, 3, "Username:", txtUsername);
        addRow(panel, gbc, 4, "Password:", txtPassword);
        addRow(panel, gbc, 5, "Confirm Password:", txtConfirmPassword);
        addRow(panel, gbc, 6, "Weekly Study Hours:", txtWeeklyHours);

        // Buttons
        gbc.gridy = 7;
        gbc.gridx = 0;
        panel.add(btnRegister, gbc);

        gbc.gridx = 1;
        panel.add(btnBack, gbc);

        add(panel);

        // Pressing Enter triggers Register
        getRootPane().setDefaultButton(btnRegister);

        btnRegister.addActionListener(e -> handleRegister());
        btnBack.addActionListener(e -> backToLogin());
    }

    // Add a label and input field
    private void addRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            java.awt.Component field) {

        gbc.gridy = row;
        gbc.gridx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    // Handle Registration
    private void handleRegister() {

        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String username = txtUsername.getText().trim();

        String password = new String(txtPassword.getPassword());
        String confirmPassword =
                new String(txtConfirmPassword.getPassword());

        String hoursText = txtWeeklyHours.getText().trim();

        // Check empty fields
        if (fullName.isEmpty() || email.isEmpty()
                || username.isEmpty() || password.isEmpty()
                || confirmPassword.isEmpty() || hoursText.isEmpty()) {

            showError("Please fill in all fields.");
            return;
        }

        // Check email format
        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            showError("Please enter a valid email address.");
            return;
        }

        // Check password length
        if (password.length() < 6) {

            showError("Password must be at least 6 characters.");
            return;
        }

        // Check password confirmation
        if (!password.equals(confirmPassword)) {

            showError("Passwords do not match.");
            return;
        }

        // Check weekly study hours
        double weeklyHours;

        try {
            weeklyHours = Double.parseDouble(hoursText);

        } catch (NumberFormatException ex) {

            showError("Weekly study hours must be a number.");
            return;
        }

        if (!Double.isFinite(weeklyHours)
                || weeklyHours <= 0 || weeklyHours > 168) {

            showError(
                    "Weekly study hours must be greater than 0 and not more than 168."
            );

            return;
        }

        // Create User object
        User user = new User();

        user.setFullName(fullName);
        user.setEmail(email);
        user.setUsername(username);
        user.setWeeklyAvailableHours(weeklyHours);

        // Save user into database
        if (userCtrl.registerUser(user, password)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Registration successful! Please log in."
            );

            backToLogin();

        } else {

            showError(
                    "Registration failed. The username or email "
                    + "may already be in use."
            );
        }
    }

    // Display error message
    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Register",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // Return to Login page
    private void backToLogin() {

        new LoginView().setVisible(true);
        dispose();
    }

}
