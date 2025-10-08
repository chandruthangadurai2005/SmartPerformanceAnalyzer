import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class AddSubjectFrame extends JFrame {

    private JTextField txtSubjectName;
    private JButton btnSave;

    public AddSubjectFrame() {
        setTitle("Add Subject");
        setSize(400, 150);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));

        panel.add(new JLabel("Subject Name:"));
        txtSubjectName = new JTextField();
        panel.add(txtSubjectName);

        btnSave = new JButton("Save");
        panel.add(new JLabel());
        panel.add(btnSave);

        add(panel);

        btnSave.addActionListener(e -> saveSubject());

        setVisible(true);
    }

    private void saveSubject() {
        String subjectName = txtSubjectName.getText().trim();

        if(subjectName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Subject name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sqlCheck = "SELECT COUNT(*) FROM subjects WHERE subject_name = ?";
        String sqlInsert = "INSERT INTO subjects (subject_name) VALUES (?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(sqlCheck);
             PreparedStatement insertStmt = conn.prepareStatement(sqlInsert)) {

            // ✅ Check duplicate
            checkStmt.setString(1, subjectName);
            ResultSet rs = checkStmt.executeQuery();
            if(rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this, "Subject already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ✅ Insert new subject
            insertStmt.setString(1, subjectName);
            insertStmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Subject added successfully!");
            dispose(); // Close form

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // For testing
    public static void main(String[] args) {
        new AddSubjectFrame();
    }
}
