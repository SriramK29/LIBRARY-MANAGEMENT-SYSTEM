import java.awt.*;
import javax.swing.*;

public class LibraryGUI extends JFrame {

    public LibraryGUI(User user) {
        setTitle("Library Dashboard - Welcome " + user.getUsername());
        setSize(500, 400);
        setLayout(null);
        getContentPane().setBackground(new Color(255, 250, 240));

        JLabel welcomeLabel = new JLabel("<html><b>Hello, " + user.getUsername() + "</b></html>");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setBounds(120, 20, 300, 30);
        add(welcomeLabel);

        JButton rentBookBtn = new JButton("📖 Rent Book");
        rentBookBtn.setBounds(150, 80, 200, 30);
        add(rentBookBtn);

        JButton returnBookBtn = new JButton("🔄 Return Book");
        returnBookBtn.setBounds(150, 120, 200, 30);
        add(returnBookBtn);

        JButton availableBooksBtn = new JButton("✅ Available Books");
        availableBooksBtn.setBounds(150, 160, 200, 30);
        add(availableBooksBtn);

        JButton myBooksBtn = new JButton("📚 My Rented Books");
        myBooksBtn.setBounds(150, 200, 200, 30);
        add(myBooksBtn);

        JButton logoutBtn = new JButton("🚪 Logout");
        logoutBtn.setBounds(150, 250, 200, 30);
        add(logoutBtn);

        // ✅ Button Actions
        rentBookBtn.addActionListener(e -> new RentBook(user));
        returnBookBtn.addActionListener(e -> new ReturnBook(user));
        myBooksBtn.addActionListener(e -> new UserBooks(user));
        availableBooksBtn.addActionListener(e -> new AvailableBooks());

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginPage();
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
