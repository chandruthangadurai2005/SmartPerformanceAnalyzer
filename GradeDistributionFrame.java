import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class GradeDistributionFrame extends JFrame {

    public GradeDistributionFrame() {
        setTitle("Grade Distribution");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            String sql = """
                SELECT sub.subject_name,
                       SUM(CASE WHEN marks >= 85 THEN 1 ELSE 0 END) AS gradeA,
                       SUM(CASE WHEN marks >= 70 AND marks < 85 THEN 1 ELSE 0 END) AS gradeB,
                       SUM(CASE WHEN marks >= 50 AND marks < 70 THEN 1 ELSE 0 END) AS gradeC,
                       SUM(CASE WHEN marks < 50 THEN 1 ELSE 0 END) AS gradeF
                FROM marks m
                JOIN subjects sub ON m.subject_id = sub.subject_id
                GROUP BY m.subject_id
            """;

            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                textArea.append(rs.getString("subject_name") +
                        " - A: " + rs.getInt("gradeA") +
                        ", B: " + rs.getInt("gradeB") +
                        ", C: " + rs.getInt("gradeC") +
                        ", F: " + rs.getInt("gradeF") + "\n");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading grade distribution.");
        }

        add(new JScrollPane(textArea), BorderLayout.CENTER);
        setVisible(true);
    }
}
