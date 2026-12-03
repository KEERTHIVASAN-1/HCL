import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

public class Day13Main {
    private static final Map<String, String> STUDENTS = Map.of(
            "S101", "Asha",
            "S102", "Ravi");

    public static void main(String[] args) {
        System.out.println("Student: " + findStudentName("S101").orElse("Not found"));
        System.out.println("Missing: " + findStudentName("S999").orElse("Not found"));

        LocalDate checkIn = LocalDate.of(2026, 10, 22);
        LocalDate checkOut = checkIn.plusDays(7);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        System.out.println("Check-in: " + checkIn.format(formatter));
        System.out.println("Check-out: " + checkOut.format(formatter));
    }

    private static Optional<String> findStudentName(String studentId) {
        return Optional.ofNullable(STUDENTS.get(studentId));
    }
}
