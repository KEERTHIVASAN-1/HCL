package com.hclhostel.day14;

import com.hclhostel.day14.HostelModel.Person;

import java.time.Duration;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * 3. Optional & Date/Time
 *    - Optional: an explicit, safe way to say "a value may be missing"
 *      instead of returning null.
 *    - java.time: the modern, immutable, thread-safe date/time API.
 */
public final class OptionalDateTime {

    private OptionalDateTime() {
    }

    public static void run() {
        System.out.println("\n=== 3. Optional & Date/Time ===");
        List<Person> people = SampleData.people();

        // A finder returns Optional instead of a possibly-null value.
        Optional<Person> found = findByName(people, "Ravi");
        System.out.println("Found id      : " + found.map(Person::id).orElse("not found"));

        // Never call get() blindly. Chain with map/orElse for a safe default.
        String fallback = findByName(people, "Zoya").map(Person::name).orElse("Guest");
        System.out.println("Fallback name : " + fallback);

        // ifPresent runs the code only when a value exists.
        findByName(people, "Asha").ifPresent(p -> System.out.println("Present       : " + p.name()));

        // orElseThrow fails fast at a boundary (e.g. an API or service input).
        Person warden = findByName(people, "Priya")
                .orElseThrow(() -> new IllegalArgumentException("Warden not found"));
        System.out.println("Found warden  : " + warden.name());

        // ---- java.time ----
        LocalDate checkIn = LocalDate.of(2026, 7, 1);
        LocalDate checkOut = checkIn.plusDays(30);
        System.out.println("Check-in      : " + checkIn);
        System.out.println("Check-out     : " + checkOut);

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        Period period = Period.between(checkIn, checkOut);
        System.out.println("Nights        : " + nights + " (Period " + period + ")");

        Duration stay = Duration.ofDays(nights);
        System.out.println("Stay hours    : " + stay.toHours());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
        System.out.println("Formatted     : " + checkOut.format(formatter));
    }

    // Returning Optional makes "no match" impossible to ignore by accident.
    private static Optional<Person> findByName(List<Person> people, String name) {
        return people.stream()
                .filter(person -> person.name().equalsIgnoreCase(name))
                .findFirst();
    }
}
