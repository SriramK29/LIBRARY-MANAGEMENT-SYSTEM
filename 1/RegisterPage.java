import java.sql.*;
import javax.swing.*;

public class RegisterPage extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;
    JButton registerButton;

    public RegisterPage() {
        setTitle("Register");
        setSize(300, 200);
        setLayout(null);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(20, 30, 80, 25);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(100, 30, 150, 25);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(20, 70, 80, 25);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(100, 70, 150, 25);
        add(passwordField);

        registerButton = new JButton("Register");
        registerButton.setBounds(90, 110, 100, 25);
        add(registerButton);

        registerButton.addActionListener(e -> registerUser());

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    private void registerUser() {
    String username = usernameField.getText();
    String password = new String(passwordField.getPassword());

    try {
        Connection con = DBConnection.getConnection();
        PreparedStatement check = con.prepareStatement("SELECT * FROM users WHERE username=?");
        check.setString(1, username);
        ResultSet rs = check.executeQuery();

        if (rs.next()) {
            JOptionPane.showMessageDialog(this, "Username already exists!");
        } else {
            PreparedStatement pst = con.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)");
            pst.setString(1, username);
            pst.setString(2, password);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.");
            dispose();  // ✅ Close Register Page
            new LoginPage();  // ✅ Open Login Page
        }
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error registering user.");
    }
}
}
