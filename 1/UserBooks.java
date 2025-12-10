import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class UserBooks extends JFrame {
    public UserBooks(User user) {
        setTitle("📚 My Rented Books");
        setSize(500, 400);
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Books You've Rented", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        add(header, BorderLayout.NORTH);

        JTextArea textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
        textArea.setEditable(false);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        try {
            Connection con = DBConnection.getConnection();
            String query = "SELECT b.id, b.title, b.author, b.year FROM books b " +
                           "JOIN rents r ON b.id = r.book_id " +
                           "WHERE r.user_id = ? AND r.return_date IS NULL";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, user.getId());
            ResultSet rs = pst.executeQuery();

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-5s %-30s %-25s %-6s\n", "ID", "Title", "Author", "Year"));
            sb.append("--------------------------------------------------------------------------\n");
            while (rs.next()) {
                sb.append(String.format("%-5d %-30s %-25s %-6d\n",
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("year")));
            }
            textArea.setText(sb.toString());
        } catch (Exception ex) {
            ex.printStackTrace();
            textArea.setText("⚠️ Error loading your rented books.");
        }

        setLocationRelativeTo(null);
        setVisible(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }
}
