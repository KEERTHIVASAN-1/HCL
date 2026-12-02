
public class Q5_ReportAndGrades {

    // Switch expression (Java 14+): it returns a value and uses the arrow form.
    static String grade(int marks) {
        return switch (marks / 10) {
            case 9, 10 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> "D";
            case 5 -> "E";
            default -> "F";
        };
    }

    public static void main(String[] args) {
        StringBuilder rows = new StringBuilder();
        for (Q1_Students.Student s : Q1_Students.students()) {
            rows.append(String.format("%-6s %-8s %4d   %s%n",
                    s.id(), s.name(), s.marks(), grade(s.marks())));
        }

        // Text block (Java 15+): a readable multi-line string, no \n or escaping.
        String report = """
                ==============================
                 HOSTEL STUDENT MARKS REPORT
                ==============================
                 ID     NAME     MARKS  GRADE
                ------------------------------
                %s==============================""".formatted(rows);

        System.out.println(report);
    }
}
