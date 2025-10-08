import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Student Performance Analyzer");
        setSize(750, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        // Main container panel
        JPanel mainPanel = new JPanel();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setLayout(new BorderLayout(20, 20));

        // Title label
        JLabel titleLabel = new JLabel("Student Performance Analyzer", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Panels for sections
        JPanel studentPanel = createSectionPanel("Student Actions", new Color(173, 216, 230)); // Light Blue
        JPanel reportPanel = createSectionPanel("Reports", new Color(144, 238, 144)); // Light Green
        JPanel analyticsPanel = createSectionPanel("Analytics", new Color(255, 228, 181)); // Light Orange

        // Student Actions buttons
        JButton btnAddStudent = new JButton("Add Student");
        JButton btnAddMarks = new JButton("Add Marks");
        JButton btnAddSubject = new JButton("Add Subject");
        JButton btnStudentSummary = new JButton("Student Summary");
        JButton btnSubjectSummary = new JButton("Subject Summary");
        addButtonsToPanel(studentPanel, btnAddStudent, btnAddMarks, btnAddSubject, btnStudentSummary, btnSubjectSummary);

        // Reports buttons
        JButton btnViewReport = new JButton("View Report");
        JButton btnDeleteReport = new JButton("Delete Report");
        JButton btnSearchReport = new JButton("Search/Filter Reports");
        addButtonsToPanel(reportPanel, btnViewReport, btnDeleteReport, btnSearchReport);

        // Analytics buttons
        JButton btnWeakSubjects = new JButton("Weak Subjects");
        JButton btnTopPerformers = new JButton("Top Performers");
        JButton btnPassFail = new JButton("Pass/Fail Count");
        JButton btnGradeDist = new JButton("Grade Distribution");
        addButtonsToPanel(analyticsPanel, btnWeakSubjects, btnTopPerformers, btnPassFail, btnGradeDist);

        // Combine panels
        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 15, 15));
        centerPanel.add(studentPanel);
        centerPanel.add(reportPanel);
        centerPanel.add(analyticsPanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Add action listeners
        btnAddStudent.addActionListener(e -> new AddStudentFrame());
        btnAddMarks.addActionListener(e -> new AddMarksFrame());
        btnAddSubject.addActionListener(e -> new AddSubjectFrame());
        btnStudentSummary.addActionListener(e -> new StudentSummaryFrame());
        btnSubjectSummary.addActionListener(e -> new SubjectSummaryFrame());
        btnViewReport.addActionListener(e -> new ViewReportFrame());
        btnDeleteReport.addActionListener(e -> new DeleteReportFrame());
        btnSearchReport.addActionListener(e -> new SearchReportFrame());
        btnWeakSubjects.addActionListener(e -> new WeakSubjectsFrame());
        btnTopPerformers.addActionListener(e -> new TopPerformersFrame());
        btnPassFail.addActionListener(e -> new PassFailFrame());
        btnGradeDist.addActionListener(e -> new GradeDistributionFrame());

        // Add main panel
        add(mainPanel);
        setVisible(true);
    }

    // Helper to create a colored section panel with a title
    private JPanel createSectionPanel(String title, Color color) {
        JPanel panel = new JPanel();
        panel.setBackground(color);
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.setLayout(new GridLayout(0, 2, 10, 10)); // 2 columns
        return panel;
    }

    // Helper to add multiple buttons to a panel
    private void addButtonsToPanel(JPanel panel, JButton... buttons) {
        for (JButton btn : buttons) {
            btn.setFont(new Font("Arial", Font.PLAIN, 16));
            btn.setFocusPainted(false);
            panel.add(btn);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
