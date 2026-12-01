import java.util.List;
import java.util.Optional;


public class Q4_OptionalSearch {

    // Return Optional instead of null, so the caller must deal with "not found".
    static Optional<Q1_Students.Student> findById(List<Q1_Students.Student> students, String id) {
        return students.stream()
                .filter(s -> s.id().equalsIgnoreCase(id))
                .findFirst();
    }

    public static void main(String[] args) {
        List<Q1_Students.Student> students = Q1_Students.students();

        // Case 1: the id exists -> ifPresent runs only when a value is there.
        findById(students, "S05")
                .ifPresent(s -> System.out.println("Found    : " + s.name() + " (" + s.marks() + ")"));

        // Case 2: the id does not exist -> orElse gives a safe fallback (no NullPointerException).
        String name = findById(students, "S99")
                .map(Q1_Students.Student::name)
                .orElse("Not found");
        System.out.println("Search S99: " + name);

        // Case 3: the value must exist -> orElseThrow fails fast.
        Q1_Students.Student s = findById(students, "S01")
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        System.out.println("S01 name  : " + s.name());
    }
}
