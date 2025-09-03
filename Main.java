import java.io.IOException;
import java.util.Scanner;

public class Main {
    private static final String DATA_FILE = "students.csv";

    public static void main(String[] args) {
        GradeManager gm = new GradeManager(DATA_FILE);
        try {
            gm.loadFromFile();
        } catch (IOException e) {
            System.out.println("Warning: Couldn't load existing data. Starting fresh.");
        }

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Student Grade Tracker ===");
            System.out.println("1. Add new student");
            System.out.println("2. Add grade for student");
            System.out.println("3. Show summary report");
            System.out.println("4. Save data");
            System.out.println("5. Exit (auto-save)");
            System.out.print("Choose option: ");
            String opt = sc.nextLine().trim();
            try {
                switch (opt) {
                    case "1":
                        System.out.print("Enter Student ID: ");
                        String id = sc.nextLine().trim();
                        System.out.print("Enter Student Name: ");
                        String name = sc.nextLine().trim();
                        if (id.isEmpty() || name.isEmpty()) {
                            System.out.println("ID and Name cannot be empty.");
                        } else if (!gm.addStudent(id, name)) {
                            System.out.println("Student with this ID already exists.");
                        } else {
                            System.out.println("Student added.");
                        }
                        break;
                    case "2":
                        System.out.print("Enter Student ID: ");
                        String sid = sc.nextLine().trim();
                        Student s = gm.getStudentById(sid);
                        if (s == null) {
                            System.out.println("Student not found.");
                            break;
                        }
                        System.out.print("Enter grade (integer): ");
                        String gStr = sc.nextLine().trim();
                        try {
                            int g = Integer.parseInt(gStr);
                            if (g < 0) {
                                System.out.println("Grade must be non-negative.");
                                break;
                            }
                            gm.addGradeToStudent(sid, g);
                            System.out.println("Grade added for " + s.getName());
                        } catch (NumberFormatException ex) {
                            System.out.println("Invalid grade input.");
                        }
                        break;
                    case "3":
                        gm.displaySummaryReport();
                        break;
                    case "4":
                        try {
                            gm.saveToFile();
                            System.out.println("Data saved to " + DATA_FILE);
                        } catch (IOException e) {
                            System.out.println("Error saving data: " + e.getMessage());
                        }
                        break;
                    case "5":
                        try {
                            gm.saveToFile();
                            System.out.println("Data saved. Exiting.");
                        } catch (IOException e) {
                            System.out.println("Error saving data on exit: " + e.getMessage());
                        }
                        sc.close();
                        return;
                    default:
                        System.out.println("Invalid option. Try again.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
}
