import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class TopPerformersFrame extends JFrame {

    public TopPerformersFrame() {
        setTitle("Top Performers");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTable table = new JTable();
        DefaultTableModel model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"Student", "Total Marks", "Average"});
        table.setModel(model);

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            String sql = """
                SELECT s.name, SUM(m.marks) AS total_marks, AVG(m.marks) AS avg_marks
                FROM students s
                JOIN marks m ON s.student_id = m.student_id
                GROUP BY s.student_id
                ORDER BY total_marks DESC
                LIMIT 5
            """;

            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                String name = rs.getString("name");
                int total = rs.getInt("total_marks");
                double avg = rs.getDouble("avg_marks");
                model.addRow(new Object[]{name, total, String.format("%.2f", avg)});
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading top performers.");
        }

        add(new JScrollPane(table), BorderLayout.CENTER);
        setVisible(true);
    }
}
