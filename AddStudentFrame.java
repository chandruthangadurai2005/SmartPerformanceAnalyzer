import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.regex.Pattern;

public class AddStudentFrame extends JFrame {

    private JTextField txtName, txtEmail;
    private JButton btnSave;

    public AddStudentFrame() {
        setTitle("Add Student");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));

        panel.add(new JLabel("Name:"));
        txtName = new JTextField();
        panel.add(txtName);

        panel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        panel.add(txtEmail);

        btnSave = new JButton("Save");
        panel.add(btnSave);

        add(panel);

        // Save button action
        btnSave.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveStudent();
            }
        });

        setVisible(true);
    }

    private void saveStudent() {
    String name = txtName.getText().trim();
    String email = txtEmail.getText().trim();

    if(name.isEmpty() || email.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Name and Email are required", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // ✅ Validate email format
    String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
    if(!Pattern.matches(emailRegex, email)) {
        JOptionPane.showMessageDialog(this, "Enter a valid email address", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    String sqlCheck = "SELECT COUNT(*) FROM students WHERE email = ?";
    String sqlInsert = "INSERT INTO students (name, email) VALUES (?, ?)";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement checkStmt = conn.prepareStatement(sqlCheck);
         PreparedStatement insertStmt = conn.prepareStatement(sqlInsert)) {

        // ✅ Check for duplicate email
        checkStmt.setString(1, email);
        var rs = checkStmt.executeQuery();
        if(rs.next() && rs.getInt(1) > 0) {
            JOptionPane.showMessageDialog(this, "Email already exists!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ✅ Insert new student
        insertStmt.setString(1, name);
        insertStmt.setString(2, email);
        insertStmt.executeUpdate();

        JOptionPane.showMessageDialog(this, "Student added successfully!");
        dispose(); // Close the form

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}


    // For testing purpose
    public static void main(String[] args) {
        new AddStudentFrame();
    }
}
