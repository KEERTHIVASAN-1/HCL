package com.hclhostel.day14;

/**
 * Runnable entry point that demonstrates each Day 14 topic in order.
 *
 * Run with:
 *   mvn -q clean package
 *   java -jar target/day14-modern-java-1.0.0.jar
 */
public final class Day14Main {

    private Day14Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Day 14: Modern Java (Hostel Management) ===");
        LambdaBasics.run();
        StreamBasics.run();
        OptionalDateTime.run();
        ConcurrencyBasics.run();
        ModernJavaFeatures.run();
        System.out.println("\nAll demos finished.");
    }
}
