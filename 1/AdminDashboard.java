import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(700, 550);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 245, 255));

        JLabel titleLabel = new JLabel("Welcome Admin");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setBounds(230, 20, 300, 30);
        add(titleLabel);

        JButton viewLoginsBtn = new JButton("View Login Details");
        viewLoginsBtn.setBounds(230, 80, 200, 40);
        add(viewLoginsBtn);

        JButton viewRentedBooksBtn = new JButton("View Rented Books");
        viewRentedBooksBtn.setBounds(230, 140, 200, 40);
        add(viewRentedBooksBtn);

        JButton deleteBookBtn = new JButton("Delete Book by ID");
        deleteBookBtn.setBounds(230, 200, 200, 40);
        add(deleteBookBtn);

        JButton addBookBtn = new JButton("Add New Book");
        addBookBtn.setBounds(230, 260, 200, 40);
        add(addBookBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(230, 320, 200, 40);
        add(logoutBtn);

        viewLoginsBtn.addActionListener(e -> showLoginDetails());
        viewRentedBooksBtn.addActionListener(e -> showRentedBooks());

        deleteBookBtn.addActionListener(e -> {
            String bookIdStr = JOptionPane.showInputDialog(this, "Enter Book ID to delete:");
            if (bookIdStr != null && !bookIdStr.isEmpty()) {
                try {
                    int bookId = Integer.parseInt(bookIdStr);
                    deleteBook(bookId);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid ID format!");
                }
            }
        });

        addBookBtn.addActionListener(e -> openAddBookForm());

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginPage();
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void showLoginDetails() {
        JTextArea textArea = new JTextArea();
        textArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        textArea.setEditable(false);

        try {
            Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, username FROM users");

            StringBuilder sb = new StringBuilder();
            sb.append("User ID\tUsername\n");
            sb.append("-------\t--------\n");

            while (rs.next()) {
                sb.append(rs.getInt("id")).append("\t").append(rs.getString("username")).append("\n");
            }

            textArea.setText(sb.toString());
            JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "User Logins", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading login details.");
        }
    }

   private void showRentedBooks() {
    JTextArea textArea = new JTextArea();
    textArea.setFont(new Font("Consolas", Font.PLAIN, 14));
    textArea.setEditable(false);

    try {
        Connection con = DBConnection.getConnection();
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery(
            "SELECT rents.user_id, users.username, books.id AS book_id, books.title " +
            "FROM rents " +
            "JOIN users ON rents.user_id = users.id " +
            "JOIN books ON rents.book_id = books.id " +
            "WHERE books.available = FALSE"
        );

        StringBuilder sb = new StringBuilder();
        sb.append("User ID\tUsername\tBook ID\tBook Title\n");
        sb.append("-------\t--------\t-------\t----------\n");

        while (rs.next()) {
            sb.append(rs.getInt("user_id")).append("\t")
              .append(rs.getString("username")).append("\t")
              .append(rs.getInt("book_id")).append("\t")
              .append(rs.getString("title")).append("\n");
        }

        textArea.setText(sb.toString());
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Rented Books", JOptionPane.INFORMATION_MESSAGE);

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading rented books.");
    }
}

    private void deleteBook(int bookId) {
        try {
            Connection con = DBConnection.getConnection();

            // Delete from rents table first to avoid FK error
            PreparedStatement deleteRents = con.prepareStatement("DELETE FROM rents WHERE book_id = ?");
            deleteRents.setInt(1, bookId);
            deleteRents.executeUpdate();

            PreparedStatement deleteBook = con.prepareStatement("DELETE FROM books WHERE id = ?");
            deleteBook.setInt(1, bookId);

            int rows = deleteBook.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Book deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Book ID not found.");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting book.");
        }
    }

    private void openAddBookForm() {
        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField imageField = new JTextField();
        JTextField yearField = new JTextField();

        String[] options = {"Yes", "No"};
        JComboBox<String> availableBox = new JComboBox<>(options);

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Book Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Author:"));
        panel.add(authorField);
        panel.add(new JLabel("Image File Name (e.g., book1.jpg):"));
        panel.add(imageField);
        panel.add(new JLabel("Year (e.g., 2022):"));
        panel.add(yearField);
        panel.add(new JLabel("Available:"));
        panel.add(availableBox);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Book", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String title = titleField.getText();
            String author = authorField.getText();
            String image = imageField.getText();
            String yearText = yearField.getText();
            boolean available = availableBox.getSelectedItem().equals("Yes");

            try {
                int year = Integer.parseInt(yearText);

                Connection con = DBConnection.getConnection();
                PreparedStatement pst = con.prepareStatement("INSERT INTO books (title, author, image, year, available) VALUES (?, ?, ?, ?, ?)");
                pst.setString(1, title);
                pst.setString(2, author);
                pst.setString(3, image);
                pst.setInt(4, year);
                pst.setBoolean(5, available);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Book added successfully!");

            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Please enter a valid year.");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error adding book.");
            }
        }
    }
}
