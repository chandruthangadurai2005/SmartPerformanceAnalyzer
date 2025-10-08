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
import javax.swing.JTextField;

public class AddMarksFrame extends JFrame {

    private JComboBox<String> studentCombo, subjectCombo;
    private JTextField marksField;
    private JButton submitButton;

    public AddMarksFrame() {
        setTitle("Add Marks");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new GridLayout(4, 2, 10, 10));

        studentCombo = new JComboBox<>();
        subjectCombo = new JComboBox<>();
        marksField = new JTextField();
        submitButton = new JButton("Submit");

        add(new JLabel("Select Student:"));
        add(studentCombo);
        add(new JLabel("Select Subject:"));
        add(subjectCombo);
        add(new JLabel("Marks:"));
        add(marksField);
        add(new JLabel());
        add(submitButton);

        loadStudents();
        loadSubjects();

        submitButton.addActionListener(e -> addMarks());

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

    private void addMarks() {
    if (studentCombo.getSelectedIndex() == -1 || subjectCombo.getSelectedIndex() == -1) {
        JOptionPane.showMessageDialog(this, "Select both student and subject!", "Input Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    String marksText = marksField.getText().trim();
    int marks;
    try {
        marks = Integer.parseInt(marksText);
        if (marks < 0 || marks > 100) {
            JOptionPane.showMessageDialog(this, "Marks must be between 0 and 100!", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Enter a valid numeric marks!", "Input Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int studentId = Integer.parseInt(studentCombo.getSelectedItem().toString().split(" - ")[0]);
    int subjectId = Integer.parseInt(subjectCombo.getSelectedItem().toString().split(" - ")[0]);

    try (Connection conn = DBConnection.getConnection()) {
        // Check if marks already exist
        String checkSql = "SELECT * FROM marks WHERE student_id = ? AND subject_id = ?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setInt(1, studentId);
        checkStmt.setInt(2, subjectId);
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            // Update existing marks using student_id + subject_id
            String updateSql = "UPDATE marks SET marks = ? WHERE student_id = ? AND subject_id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setInt(1, marks);
            updateStmt.setInt(2, studentId);
            updateStmt.setInt(3, subjectId);
            updateStmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Marks updated successfully!");
        } else {
            // Insert new marks
            String insertSql = "INSERT INTO marks (student_id, subject_id, marks) VALUES (?, ?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertSql);
            insertStmt.setInt(1, studentId);
            insertStmt.setInt(2, subjectId);
            insertStmt.setInt(3, marks);
            insertStmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Marks added successfully!");
        }

        marksField.setText("");

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Database error!", "Error", JOptionPane.ERROR_MESSAGE);
    }
}

}
