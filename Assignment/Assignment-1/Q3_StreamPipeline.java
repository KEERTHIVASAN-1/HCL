
public class Q3_StreamPipeline {

    public static void main(String[] args) {
        var students = Q1_Students.students();

        // filter (intermediate) + count (terminal)
        long passedCount = students.stream()
                .filter(s -> s.marks() >= 50)
                .count();

        // mapToInt (intermediate) + max (terminal). max() returns OptionalInt.
        int highest = students.stream()
                .mapToInt(Q1_Students.Student::marks)
                .max()
                .orElse(0);

        // mapToInt + average (terminal). average() returns OptionalDouble.
        double average = students.stream()
                .mapToInt(Q1_Students.Student::marks)
                .average()
                .orElse(0.0);

        System.out.println("Passed students: " + passedCount);
        System.out.println("Highest mark   : " + highest);
        System.out.printf("Average mark   : %.2f%n", average);
    }
}
