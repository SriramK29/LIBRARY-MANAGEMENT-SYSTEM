import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class LoginPage extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginPage() {
        setTitle("User Login");
        setSize(400, 350);
        setLayout(null);
        getContentPane().setBackground(new Color(230, 240, 255));

        JLabel titleLabel = new JLabel("Library Login");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setBounds(120, 20, 200, 30);
        add(titleLabel);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 80, 100, 25);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(150, 80, 180, 25);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 120, 100, 25);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(150, 120, 180, 25);
        add(passwordField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(50, 170, 280, 30);
        add(loginBtn);

        JButton adminLoginBtn = new JButton("Admin Login");
        adminLoginBtn.setBounds(50, 210, 280, 30);
        add(adminLoginBtn);

        JButton registerBtn = new JButton("Register");
        registerBtn.setBounds(50, 250, 280, 30);
        add(registerBtn);

        // ✅ User login action
        loginBtn.addActionListener(e -> loginUser());

        // ✅ Admin login page
        adminLoginBtn.addActionListener(e -> {
            dispose();
            new AdminLogin(); // Open admin login page
        });

        // ✅ Register new user
        registerBtn.addActionListener(e -> {
            dispose();
            new RegisterPage(); // Open register page
        });

        setLocationRelativeTo(null);
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // ✅ Login user and redirect to main dashboard
    private void loginUser() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement stmt = con.prepareStatement(
                    "SELECT * FROM users WHERE username = ? AND password = ?");
            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int userId = rs.getInt("id");
                JOptionPane.showMessageDialog(this, "Login successful!");

                // Store the logged-in user globally
                LibraryApp.loggedInUser = new User(userId, username);

                dispose();
                new LibraryGUI(LibraryApp.loggedInUser);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error occurred.");
        }
    }
}

