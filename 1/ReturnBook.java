import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class ReturnBook extends JFrame {
    public ReturnBook(User user) {
        setTitle("🔁 Return Book");
        setSize(400, 300);
        setLayout(new FlowLayout());

        JLabel label = new JLabel("Enter Book ID to Return:");
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(label);

        JTextField bookIdField = new JTextField(20);
        add(bookIdField);

        JButton returnBtn = new JButton("Return Book");
        add(returnBtn);

        JTextArea statusArea = new JTextArea(5, 30);
        statusArea.setEditable(false);
        add(new JScrollPane(statusArea));

        returnBtn.addActionListener(e -> {
            int bookId = Integer.parseInt(bookIdField.getText());
            try {
                Connection con = DBConnection.getConnection();
                PreparedStatement update = con.prepareStatement("UPDATE books SET available = TRUE WHERE id = ?");
                update.setInt(1, bookId);
                int rows = update.executeUpdate();

                if (rows > 0) {
                    PreparedStatement remove = con.prepareStatement(
                        "UPDATE rents SET return_date = NOW() WHERE book_id = ? AND user_id = ? AND return_date IS NULL"
                    );
                    remove.setInt(1, bookId);
                    remove.setInt(2, user.getId());
                    remove.executeUpdate();
                    statusArea.setText("✅ Book returned successfully!");
                } else {
                    statusArea.setText("❌ Invalid Book ID or already returned.");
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
