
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

public class LoginView extends JFrame {

    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);

    private final JButton btnLogin = new JButton("Login");
    private final JButton btnRegister = new JButton("Register");

    private final UserCtrl userCtrl = new UserCtrl();

    public LoginView() {

        setTitle("Smart Study Planner - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(380, 280);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel
        JPanel panel = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        // Title
        JLabel lblTitle = new JLabel(
                "Smart Study Planner",
                SwingConstants.CENTER
        );

        lblTitle.setFont(lblTitle.getFont().deriveFont(18f));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        panel.add(lblTitle, gbc);

        // Username
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;

        panel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;

        panel.add(txtUsername, gbc);

        // Password
        gbc.gridy = 2;
        gbc.gridx = 0;

        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;

        panel.add(txtPassword, gbc);

        // Login Button
        gbc.gridy = 3;
        gbc.gridx = 0;

        panel.add(btnLogin, gbc);

        // Register Button
        gbc.gridx = 1;

        panel.add(btnRegister, gbc);

        add(panel);

        // Pressing Enter also triggers Login
        getRootPane().setDefaultButton(btnLogin);

        // Login Button Action
        btnLogin.addActionListener(e -> handleLogin());

        // Register Button Action
        btnRegister.addActionListener(e -> handleRegister());
    }

    // Handle Login
    private void handleLogin() {

        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your username and password."
            );

            return;
        }

        if (userCtrl.loginUser(username, password)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Login successful!"
            );

            // MainMenu will be opened here later.

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            txtPassword.setText("");
        }
    }

    // Handle Register
    private void handleRegister() {

        // RegisterView will be opened here later.

        JOptionPane.showMessageDialog(
                this,
                "Register page coming soon."
        );
    }

}
