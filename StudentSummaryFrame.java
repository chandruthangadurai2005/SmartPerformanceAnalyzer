import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class StudentSummaryFrame extends JFrame {

    public StudentSummaryFrame() {
        setTitle("Student Performance Summary");
        setSize(700, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JTable table = new JTable();
        DefaultTableModel model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"Student Name", "Total", "Average", "Highest", "Lowest"});
        table.setModel(model);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = """
                SELECT 
                    s.name,
                    SUM(m.marks) AS total,
                    AVG(m.marks) AS average,
                    MAX(m.marks) AS highest,
                    MIN(m.marks) AS lowest
                FROM marks m
                JOIN students s ON m.student_id = s.student_id
                GROUP BY s.name
            """;

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String name = rs.getString("name");
                int total = rs.getInt("total");
                double avg = rs.getDouble("average");
                int high = rs.getInt("highest");
                int low = rs.getInt("lowest");

                model.addRow(new Object[]{name, total, String.format("%.2f", avg), high, low});
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading student summary.");
        }

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }
}
