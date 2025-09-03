import java.io.*;
import java.nio.file.*;
import java.util.*;

public class GradeManager {
    private List<Student> students;
    private final String dataFilePath;

    public GradeManager(String dataFilePath) {
        this.students = new ArrayList<>();
        this.dataFilePath = dataFilePath;
    }

    public boolean addStudent(String id, String name) {
        if (getStudentById(id) != null) return false;
        students.add(new Student(id, name));
        return true;
    }

    public Student getStudentById(String id) {
        for (Student s : students) if (s.getId().equals(id)) return s;
        return null;
    }

    public boolean addGradeToStudent(String id, int grade) {
        Student s = getStudentById(id);
        if (s == null) return false;
        s.addGrade(grade);
        return true;
    }

    public void displaySummaryReport() {
        System.out.println("-------------------------------------------------------------");
        System.out.printf("%-8s | %-20s | %-7s | %-7s | %-7s | %-10s%n",
                "ID", "Name", "Avg", "High", "Low", "Count");
        System.out.println("-------------------------------------------------------------");
        for (Student s : students) {
            System.out.printf("%-8s | %-20s | %-7.2f | %-7d | %-7d | %-10d%n",
                    s.getId(),
                    s.getName(),
                    s.getAverage(),
                    s.getHighest(),
                    s.getLowest(),
                    s.getGrades().size());
        }
        System.out.println("-------------------------------------------------------------");
    }

    public void saveToFile() throws IOException {
        Path p = Paths.get(dataFilePath);
        try (BufferedWriter bw = Files.newBufferedWriter(p)) {
            for (Student s : students) {
                bw.write(s.toCSVLine());
                bw.newLine();
            }
        }
    }

    public void loadFromFile() throws IOException {
        students.clear();
        Path p = Paths.get(dataFilePath);
        if (!Files.exists(p)) return;
        try (BufferedReader br = Files.newBufferedReader(p)) {
            String line;
            while ((line = br.readLine()) != null) {
                Student s = Student.fromCSVLine(line);
                if (s != null) students.add(s);
            }
        }
    }

    public List<Student> getStudents() {
        return students;
    }
}
