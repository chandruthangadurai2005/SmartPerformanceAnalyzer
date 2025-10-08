import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class PassFailFrame extends JFrame {

    public PassFailFrame() {
        setTitle("Pass/Fail Count");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Overall pass/fail
            String overallSql = "SELECT " +
                    "SUM(CASE WHEN marks >= 35 THEN 1 ELSE 0 END) AS passed, " +
                    "SUM(CASE WHEN marks < 35 THEN 1 ELSE 0 END) AS failed " +
                    "FROM marks";
            ResultSet rs = stmt.executeQuery(overallSql);
            if (rs.next()) {
                textArea.append("Overall Pass: " + rs.getInt("passed") + "\n");
                textArea.append("Overall Fail: " + rs.getInt("failed") + "\n\n");
            }

            // Pass/fail per subject
            String subjectSql = "SELECT sub.subject_name, " +
                    "SUM(CASE WHEN m.marks >= 35 THEN 1 ELSE 0 END) AS passed, " +
                    "SUM(CASE WHEN m.marks < 35 THEN 1 ELSE 0 END) AS failed " +
                    "FROM marks m " +
                    "JOIN subjects sub ON m.subject_id = sub.subject_id " +
                    "GROUP BY m.subject_id";
            rs = stmt.executeQuery(subjectSql);
            while (rs.next()) {
                textArea.append(rs.getString("subject_name") +
                        " - Pass: " + rs.getInt("passed") +
                        ", Fail: " + rs.getInt("failed") + "\n");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading pass/fail data.");
        }

        add(new JScrollPane(textArea), BorderLayout.CENTER);
        setVisible(true);
    }
}
