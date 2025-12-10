import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class ViewLogins extends JFrame {
    public ViewLogins() {
        setTitle("User Login History");
        setSize(500, 400);
        setLayout(new BorderLayout());

        JTextArea area = new JTextArea();
        area.setEditable(false);
        JScrollPane scroll = new JScrollPane(area);

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement pst = con.prepareStatement(
                "SELECT u.username, l.login_time FROM logins l JOIN users u ON l.user_id = u.id ORDER BY l.login_time DESC"
            );
            ResultSet rs = pst.executeQuery();

            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(rs.getString("username"))
                  .append(" logged in at: ")
                  .append(rs.getTimestamp("login_time"))
                  .append("\n");
            }

            area.setText(sb.toString());

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        add(scroll, BorderLayout.CENTER);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
