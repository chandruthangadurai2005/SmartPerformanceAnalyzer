import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class ViewReportFrame extends JFrame {

    public ViewReportFrame() {
        setTitle("Student Marks Report");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JTable table = new JTable();
        DefaultTableModel model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"Student", "Subject", "Marks", "Grade", "Status", "Total", "Average"});
        table.setModel(model);

        // Center alignment for numeric columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(DefaultTableCellRenderer.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer); // Marks
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer); // Status
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer); // Total
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer); // Average

        // Custom renderer for Status column to color Fail/Pass
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table,
                                                           Object value,
                                                           boolean isSelected,
                                                           boolean hasFocus,
                                                           int row,
                                                           int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    if (value.toString().equalsIgnoreCase("Fail")) {
                        c.setForeground(Color.RED);
                    } else if (value.toString().equalsIgnoreCase("Pass")) {
                        c.setForeground(new Color(0, 128, 0)); // dark green
                    } else {
                        c.setForeground(Color.BLACK);
                    }
                }
                setHorizontalAlignment(CENTER);
                return c;
            }
        });

        try (Connection conn = DBConnection.getConnection()) {
            String sql = """
                SELECT s.student_id, s.name AS student_name, sub.subject_name, m.marks
                FROM marks m
                JOIN students s ON m.student_id = s.student_id
                JOIN subjects sub ON m.subject_id = sub.subject_id
                ORDER BY s.student_id
            """;

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            String currentStudent = "";
            int total = 0, count = 0;

            while (rs.next()) {
                String student = rs.getString("student_name");
                String subject = rs.getString("subject_name");
                int marks = rs.getInt("marks");
                String status = (marks >= 35) ? "Pass" : "Fail"; // Passing marks = 35
                String grade;

                // Grade calculation
                if (marks >= 90) grade = "A+";
                else if (marks >= 80) grade = "A";
                else if (marks >= 70) grade = "B";
                else if (marks >= 60) grade = "C";
                else if (marks >= 50) grade = "D";
                else grade = "F";

                if (!student.equals(currentStudent) && !currentStudent.isEmpty()) {
                    model.addRow(new Object[]{"", "", "", "", "", total, String.format("%.2f", (double) total / count)});
                    total = 0;
                    count = 0;
                }

                model.addRow(new Object[]{student, subject, marks, grade, status, "", ""});
                currentStudent = student;
                total += marks;
                count++;
            }

            if (count > 0) {
                model.addRow(new Object[]{"", "", "", "", "", total, String.format("%.2f", (double) total / count)});
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading student marks.");
        }

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ViewReportFrame::new);
    }
}
