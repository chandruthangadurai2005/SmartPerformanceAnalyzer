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

public class WeakSubjectsFrame extends JFrame {

    public WeakSubjectsFrame() {
        setTitle("Weak Subjects Report");
        setSize(700, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JTable table = new JTable();
        DefaultTableModel model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"Student Name", "Subject", "Marks"});
        table.setModel(model);

        try (Connection conn = DBConnection.getConnection()) {
            // Change threshold to 40, 50, etc. if needed
            String sql = """
                SELECT s.name, sub.subject_name, m.marks
                FROM marks m
                JOIN students s ON m.student_id = s.student_id
                JOIN subjects sub ON m.subject_id = sub.subject_id
                WHERE m.marks < 50
            """;

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String studentName = rs.getString("name");
                String subjectName = rs.getString("subject_name");
                int marks = rs.getInt("marks");

                model.addRow(new Object[]{studentName, subjectName, marks});
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading weak subjects.");
        }

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }
}
