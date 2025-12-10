import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class AvailableBooks extends JFrame {
    public AvailableBooks() {
        setTitle("Available Books");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel booksPanel = new JPanel(new GridLayout(0, 2, 20, 20));
        booksPanel.setBackground(Color.WHITE);
        booksPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        try {
            Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM books WHERE available = TRUE AND image IS NOT NULL");

            while (rs.next()) {
                int id = rs.getInt("id");
                String title = rs.getString("title");
                String author = rs.getString("author");
                int year = rs.getInt("year");
                String image = rs.getString("image");

                JPanel bookPanel = new JPanel();
                bookPanel.setLayout(new BorderLayout());
                bookPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                bookPanel.setBackground(Color.WHITE);

                // Load image from local path
                ImageIcon bookIcon = new ImageIcon("images/" + image);
                Image scaledImage = bookIcon.getImage().getScaledInstance(150, 200, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                imageLabel.setHorizontalAlignment(JLabel.CENTER);
                bookPanel.add(imageLabel, BorderLayout.NORTH);

                // Book details with large font
                JLabel info = new JLabel("<html><div style='text-align: center;'>" +
                        "<b>ID: " + id + "</b><br/>" +
                        title + "<br/>" +
                        "By " + author + "<br/>" +
                        "(" + year + ")" +
                        "</div></html>");
                info.setHorizontalAlignment(JLabel.CENTER);
                info.setFont(new Font("SansSerif", Font.PLAIN, 16));
                bookPanel.add(info, BorderLayout.CENTER);

                booksPanel.add(bookPanel);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JLabel errorLabel = new JLabel("Error loading available books.");
            errorLabel.setFont(new Font("Arial", Font.BOLD, 16));
            booksPanel.add(errorLabel);
        }

        // Scrollable
        JScrollPane scrollPane = new JScrollPane(booksPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane);

        setVisible(true);
    }
}
