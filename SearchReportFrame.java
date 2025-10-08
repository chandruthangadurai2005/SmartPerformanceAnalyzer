import java.awt.BorderLayout;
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
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class SearchReportFrame extends JFrame {

    private JTextField txtStudent, txtSubject, txtMinMarks, txtMaxMarks;
    private JButton btnSearch;
    private JTable table;

    public SearchReportFrame() {
        setTitle("Search / Filter Reports");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel filterPanel = new JPanel(new GridLayout(2, 5, 10, 10));
        filterPanel.add(new JLabel("Student Name:"));
        txtStudent = new JTextField();
        filterPanel.add(txtStudent);

        filterPanel.add(new JLabel("Subject:"));
        txtSubject = new JTextField();
        filterPanel.add(txtSubject);

        filterPanel.add(new JLabel("Min Marks:"));
        txtMinMarks = new JTextField();
        filterPanel.add(txtMinMarks);

        filterPanel.add(new JLabel("Max Marks:"));
        txtMaxMarks = new JTextField();
        filterPanel.add(txtMaxMarks);

        btnSearch = new JButton("Search");
        filterPanel.add(btnSearch);

        add(filterPanel, BorderLayout.NORTH);

        table = new JTable();
        DefaultTableModel model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"Student", "Subject", "Marks"});
        table.setModel(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSearch.addActionListener(e -> searchReports(model));

        setVisible(true);
    }

    private void searchReports(DefaultTableModel model) {
        model.setRowCount(0); // Clear previous results

        String student = txtStudent.getText().trim();
        String subject = txtSubject.getText().trim();
        String minMarks = txtMinMarks.getText().trim();
        String maxMarks = txtMaxMarks.getText().trim();

        String sql = "SELECT s.name AS student_name, sub.subject_name, m.marks " +
                     "FROM marks m " +
                     "JOIN students s ON m.student_id = s.student_id " +
                     "JOIN subjects sub ON m.subject_id = sub.subject_id " +
                     "WHERE 1=1";

        if(!student.isEmpty()) sql += " AND s.name LIKE ?";
        if(!subject.isEmpty()) sql += " AND sub.subject_name LIKE ?";
        if(!minMarks.isEmpty()) sql += " AND m.marks >= ?";
        if(!maxMarks.isEmpty()) sql += " AND m.marks <= ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int index = 1;
            if(!student.isEmpty()) ps.setString(index++, "%" + student + "%");
            if(!subject.isEmpty()) ps.setString(index++, "%" + subject + "%");
            if(!minMarks.isEmpty()) ps.setInt(index++, Integer.parseInt(minMarks));
            if(!maxMarks.isEmpty()) ps.setInt(index++, Integer.parseInt(maxMarks));

            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("student_name"),
                        rs.getString("subject_name"),
                        rs.getInt("marks")
                });
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching data", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new SearchReportFrame();
    }
}
