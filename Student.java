import java.util.*;
import java.util.stream.Collectors;

public class Student {
    private String id;
    private String name;
    private List<Integer> grades;

    public Student(String id, String name) {
        this.id = id.trim();
        this.name = name.trim();
        this.grades = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public List<Integer> getGrades() { return grades; }

    public void addGrade(int g) {
        if (g < 0) throw new IllegalArgumentException("Grade must be non-negative");
        grades.add(g);
    }

    public double getAverage() {
        if (grades.isEmpty()) return 0.0;
        double sum = 0;
        for (int g : grades) sum += g;
        return sum / grades.size();
    }

    public int getHighest() {
        if (grades.isEmpty()) return 0;
        return Collections.max(grades);
    }

    public int getLowest() {
        if (grades.isEmpty()) return 0;
        return Collections.min(grades);
    }

    public String toCSVLine() {
        String gradePart = grades.stream()
                .map(Object::toString)
                .collect(Collectors.joining("|"));
        return String.format("%s,%s,%s", escapeComma(id), escapeComma(name), gradePart);
    }

    public static Student fromCSVLine(String line) {
        String[] parts = splitFirstTwoCommas(line);
        if (parts == null) return null;
        String id = unescapeComma(parts[0]);
        String name = unescapeComma(parts[1]);
        String gradePart = parts[2];
        Student s = new Student(id, name);
        if (gradePart != null && !gradePart.trim().isEmpty()) {
            String[] gs = gradePart.split("\n");
            for (String g : gs) {
                try {
                    s.addGrade(Integer.parseInt(g.trim()));
                } catch (NumberFormatException ignored) {}
            }
        }
        return s;
    }

    private static String escapeComma(String s) {
        return s.replace(",", "%2C");
    }
    private static String unescapeComma(String s) {
        return s.replace("%2C", ",");
    }

    private static String[] splitFirstTwoCommas(String line) {
        int first = line.indexOf(',');
        if (first == -1) return null;
        int second = line.indexOf(',', first + 1);
        if (second == -1) {
            String id = line.substring(0, first);
            String name = line.substring(first + 1);
            return new String[]{id, name, ""};
        }
        String id = line.substring(0, first);
        String name = line.substring(first + 1, second);
        String rest = line.substring(second + 1);
        return new String[]{id, name, rest};
    }
}
