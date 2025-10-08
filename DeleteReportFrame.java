import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

public class DeleteReportFrame extends JFrame {

    private JComboBox<String> studentCombo, subjectCombo;
    private JButton btnDelete;

    public DeleteReportFrame() {
        setTitle("Delete Student Report");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(3, 2, 10, 10));

        studentCombo = new JComboBox<>();
        subjectCombo = new JComboBox<>();
        btnDelete = new JButton("Delete");

        add(new JLabel("Select Student:"));
        add(studentCombo);
        add(new JLabel("Select Subject:"));
        add(subjectCombo);
        add(new JLabel());
        add(btnDelete);

        loadStudents();
        loadSubjects();

        btnDelete.addActionListener(e -> deleteReport());

        setVisible(true);
    }

    private void loadStudents() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT student_id, name FROM students")) {
            while (rs.next()) {
                studentCombo.addItem(rs.getInt("student_id") + " - " + rs.getString("name"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadSubjects() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT subject_id, subject_name FROM subjects")) {
            while (rs.next()) {
                subjectCombo.addItem(rs.getInt("subject_id") + " - " + rs.getString("subject_name"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void deleteReport() {
        if (studentCombo.getSelectedIndex() == -1 || subjectCombo.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Select both student and subject!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int studentId = Integer.parseInt(studentCombo.getSelectedItem().toString().split(" - ")[0]);
        int subjectId = Integer.parseInt(subjectCombo.getSelectedItem().toString().split(" - ")[0]);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this report?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM marks WHERE student_id = ? AND subject_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, studentId);
            stmt.setInt(2, subjectId);

            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "Report deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "No report found for this student & subject.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
