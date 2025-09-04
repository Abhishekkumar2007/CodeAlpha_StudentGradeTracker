import java.awt.*;
import java.io.IOException;
import javax.swing.*;

public class MainGUI {
    private static final String DATA_FILE = "students.csv";
    private GradeManager gm;
    private JTextArea output;

    public MainGUI() {
        gm = new GradeManager(DATA_FILE);
        try {
            gm.loadFromFile();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Couldn't load existing data, starting fresh.");
        }

        // Frame setup
        JFrame frame = new JFrame("Student Grade Tracker - GUI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(650, 450);
        frame.setLayout(new BorderLayout());

        // Text area for output
        output = new JTextArea();
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(output);

        // Button panel
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 1, 5, 5));

        JButton addStudentBtn = new JButton("Add Student");
        JButton addGradeBtn = new JButton("Add Grade");
        JButton reportBtn = new JButton("Show Report");
        JButton saveBtn = new JButton("Save Data");

        panel.add(addStudentBtn);
        panel.add(addGradeBtn);
        panel.add(reportBtn);
        panel.add(saveBtn);

        // Button actions
        addStudentBtn.addActionListener(e -> addStudent());
        addGradeBtn.addActionListener(e -> addGrade());
        reportBtn.addActionListener(e -> showReport());
        saveBtn.addActionListener(e -> saveData());

        frame.add(panel, BorderLayout.WEST);
        frame.add(scroll, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private void addStudent() {
        String id = JOptionPane.showInputDialog("Enter Student ID:");
        String name = JOptionPane.showInputDialog("Enter Student Name:");
        if (id != null && name != null && !id.trim().isEmpty() && !name.trim().isEmpty()) {
            if (!gm.addStudent(id.trim(), name.trim())) {
                JOptionPane.showMessageDialog(null, "Student with this ID already exists!");
            } else {
                JOptionPane.showMessageDialog(null, "Student added.");
            }
        }
    }

    private void addGrade() {
        String id = JOptionPane.showInputDialog("Enter Student ID:");
        if (id != null && !id.trim().isEmpty()) {
            Student s = gm.getStudentById(id.trim());
            if (s == null) {
                JOptionPane.showMessageDialog(null, "Student not found.");
            } else {
                String gradeStr = JOptionPane.showInputDialog("Enter Grade:");
                try {
                    int grade = Integer.parseInt(gradeStr.trim());
                    if (grade < 0) throw new NumberFormatException();
                    gm.addGradeToStudent(id.trim(), grade);
                    JOptionPane.showMessageDialog(null, "Grade added for " + s.getName());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Invalid grade.");
                }
            }
        }
    }

    private void showReport() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-8s %-20s %-7s %-7s %-7s %-7s%n",
                "ID", "Name", "Avg", "High", "Low", "Count"));
        for (Student s : gm.getStudents()) {
            sb.append(String.format("%-8s %-20s %-7.2f %-7d %-7d %-7d%n",
                    s.getId(), s.getName(), s.getAverage(),
                    s.getHighest(), s.getLowest(), s.getGrades().size()));
        }
        output.setText(sb.toString());
    }

    private void saveData() {
        try {
            gm.saveToFile();
            JOptionPane.showMessageDialog(null, "Data saved.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving data.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainGUI::new);
    }
}
