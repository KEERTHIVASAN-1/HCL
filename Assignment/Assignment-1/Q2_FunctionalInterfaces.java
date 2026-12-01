import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;


public class Q2_FunctionalInterfaces {

    public static void main(String[] args) {
        // Predicate<T>: takes a value, returns true/false.
        Predicate<Q1_Students.Student> passed = s -> s.marks() >= 50;

        // Function<T,R>: takes a value, returns another value.
        Function<Q1_Students.Student, String> display =
                s -> s.id() + " " + s.name() + " -> " + s.marks();

        // Consumer<T>: takes a value, returns nothing (just does an action).
        Consumer<String> print = line -> System.out.println(line);

        System.out.println("Students who scored 50 or above:");
        Q1_Students.students().stream()
                .filter(passed)    // uses the Predicate
                .map(display)      // uses the Function
                .forEach(print);   // uses the Consumer
    }
}
