import java.util.List;

public class Q1_Students {

    // A record is a short, immutable data holder. Java gives us the constructor,
    // accessors (id(), name(), marks()), toString(), equals() and hashCode() for free.
    public record Student(String id, String name, int marks) {
    }

    // 12 students (more than the required ten).
    public static List<Student> students() {
        return List.of(
                new Student("S01", "Asha", 88),
                new Student("S02", "Ravi", 45),
                new Student("S03", "Meena", 72),
                new Student("S04", "Kiran", 51),
                new Student("S05", "Divya", 95),
                new Student("S06", "Arjun", 38),
                new Student("S07", "Sneha", 67),
                new Student("S08", "Vikram", 49),
                new Student("S09", "Priya", 81),
                new Student("S10", "Rahul", 60),
                new Student("S11", "Neha", 29),
                new Student("S12", "Karthik", 74));
    }

    public static void main(String[] args) {
        List<Student> students = students();
        System.out.println("Total students: " + students.size());
        for (Student s : students) {
            System.out.println(s);
        }
    }
}
