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

public class SubjectSummaryFrame extends JFrame {

    public SubjectSummaryFrame() {
        setTitle("Subject Performance Summary");
        setSize(700, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JTable table = new JTable();
        DefaultTableModel model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"Subject", "Total Marks", "Average", "Highest", "Lowest"});
        table.setModel(model);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = """
                SELECT 
                    sub.subject_name,
                    SUM(m.marks) AS total,
                    AVG(m.marks) AS average,
                    MAX(m.marks) AS highest,
                    MIN(m.marks) AS lowest
                FROM marks m
                JOIN subjects sub ON m.subject_id = sub.subject_id
                GROUP BY sub.subject_name
            """;

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String subject = rs.getString("subject_name");
                int total = rs.getInt("total");
                double avg = rs.getDouble("average");
                int high = rs.getInt("highest");
                int low = rs.getInt("lowest");

                model.addRow(new Object[]{subject, total, String.format("%.2f", avg), high, low});
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading subject summary.");
        }

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }
}
