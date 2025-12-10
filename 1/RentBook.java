import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class RentBook extends JFrame {
    public RentBook(User user) {
        setTitle("📖 Rent a Book");
        setSize(400, 300);
        setLayout(new FlowLayout());

        JLabel label = new JLabel("Enter Book ID to Rent:");
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(label);

        JTextField bookIdField = new JTextField(20);
        add(bookIdField);

        JButton rentBtn = new JButton("Rent Book");
        add(rentBtn);

        JTextArea statusArea = new JTextArea(5, 30);
        statusArea.setEditable(false);
        add(new JScrollPane(statusArea));

        rentBtn.addActionListener(e -> {
            int bookId = Integer.parseInt(bookIdField.getText());
            try {
                Connection con = DBConnection.getConnection();
                PreparedStatement check = con.prepareStatement("SELECT available FROM books WHERE id = ?");
                check.setInt(1, bookId);
                ResultSet rs = check.executeQuery();
                if (rs.next() && rs.getBoolean("available")) {
                    PreparedStatement update = con.prepareStatement("UPDATE books SET available = FALSE WHERE id = ?");
                    update.setInt(1, bookId);
                    update.executeUpdate();

                    PreparedStatement insert = con.prepareStatement("INSERT INTO rents (user_id, book_id) VALUES (?, ?)");
                    insert.setInt(1, user.getId());
                    insert.setInt(2, bookId);
                    insert.executeUpdate();

                    statusArea.setText("✅ Book rented successfully!");
                } else {
                    statusArea.setText("❌ Book not available.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                statusArea.setText("⚠️ Error occurred.");
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }
}
