import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Question1 {
    // Class design/code quality: this small immutable model keeps records consistent.
    private static class Student {
        private final int id;
        private final String name;
        private final String department;
        private final int semester;
        private final int subject1;
        private final int subject2;
        private final int subject3;

        Student(int id, String name, String department, int semester,
                int subject1, int subject2, int subject3) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.semester = semester;
            this.subject1 = subject1;
            this.subject2 = subject2;
            this.subject3 = subject3;
        }

        int getTotalMarks() {
            return subject1 + subject2 + subject3;
        }

        double getPercentage() {
            return getTotalMarks() / 3.0;
        }

        String getDepartment() {
            return department;
        }

        @Override
        public String toString() {
            return id + " | " + name + " | " + department + " | Semester " + semester
                    + " | Marks: " + subject1 + ", " + subject2 + ", " + subject3
                    + " | Total: " + getTotalMarks();
        }
    }

    public static void main(String[] args) {
        // Immutable collection keeps the sample records fixed during analysis.
        List<Student> students = Collections.unmodifiableList(Arrays.asList(
                new Student(1, "Asha", "Computer Science", 3, 88, 91, 85),
                new Student(2, "Ben", "Mathematics", 3, 72, 78, 80),
                new Student(3, "Chen", "Computer Science", 3, 95, 89, 93),
                new Student(4, "Diya", "Physics", 3, 81, 76, 84),
                new Student(5, "Ethan", "Mathematics", 3, 68, 74, 70),
                new Student(6, "Fatima", "Computer Science", 3, 90, 87, 92),
                new Student(7, "Gabe", "Physics", 3, 77, 82, 79),
                new Student(8, "Hana", "Mathematics", 3, 86, 88, 83),
                new Student(9, "Ivan", "Physics", 3, 65, 71, 69),
                new Student(10, "Jia", "Computer Science", 3, 79, 84, 81)
        ));

        // Output includes all records and each requested analytics result.
        System.out.println("All students:");
        students.forEach(System.out::println);

        // Functional interface and lambda: select students scoring above 75%.
        Predicate<Student> above75Percent = student -> student.getPercentage() > 75;
        System.out.println("\nStudents above 75%:");
        students.stream().filter(above75Percent).forEach(System.out::println);

        // Streams API: calculate the average percentage with mapToDouble().
        double average = students.stream()
                .mapToDouble(Student::getPercentage)
                .average()
                .orElse(0.0);
        System.out.printf("\nAverage percentage: %.2f%%%n", average);

        // Optional handles an empty list; Comparator finds the highest total.
        Optional<Student> topper = students.stream()
                .max(Comparator.comparingInt(Student::getTotalMarks));
        System.out.println("Top student: " + topper.map(Student::toString).orElse("No students found"));

        // Collectors.groupingBy groups student records by department.
        Map<String, List<Student>> byDepartment = students.stream()
                .collect(Collectors.groupingBy(Student::getDepartment));
        System.out.println("\nStudents grouped by department:");
        byDepartment.forEach((department, group) ->
                System.out.println(department + ": " + group.size() + " students"));

        // Comparator sorts students from highest to lowest total marks.
        System.out.println("\nSorted by total marks:");
        students.stream()
                .sorted(Comparator.comparingInt(Student::getTotalMarks).reversed())
                .forEach(System.out::println);

        // CompletableFuture generates the department report asynchronously.
        CompletableFuture<String> report = CompletableFuture.supplyAsync(() ->
                byDepartment.entrySet().stream()
                        .map(entry -> {
                            double departmentAverage = entry.getValue().stream()
                                    .mapToDouble(Student::getPercentage)
                                    .average()
                                    .orElse(0.0);
                            return String.format("%s: %d students, average %.2f%%",
                                    entry.getKey(), entry.getValue().size(), departmentAverage);
                        })
                        .collect(Collectors.joining("\n")));

        System.out.println("\nDepartment performance report:");
        System.out.println(report.join());
    }
}
