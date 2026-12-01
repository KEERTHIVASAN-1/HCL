package com.hclhostel.day14;

/**
 * Hostel domain model kept in one file so the whole picture is easy to read.
 *
 * Concepts shown here:
 *  - Sealed interface (Java 17): only the listed types may implement Person.
 *  - Records (Java 16): immutable data holders; constructor, getters,
 *    toString(), equals() and hashCode() are generated automatically.
 *  - Compact constructor: validation runs before the fields are assigned.
 */
public final class HostelModel {

    private HostelModel() {
    }

    // Sealed hierarchy: the compiler knows Person can ONLY be a Student or a Warden.
    // That is what makes the pattern-matching switch in ModernJavaFeatures exhaustive.
    public sealed interface Person permits Student, Warden {
        String id();

        String name();
    }

    // A record replaces ~40 lines of boilerplate for a simple immutable value.
    public record Student(String id, String name, String email) implements Person {
    }

    public record Warden(String id, String name, String shift) implements Person {
    }

    public record Room(String number, String block, int capacity, int occupied) {

        // Compact constructor: validate, then the record assigns the fields itself.
        public Room {
            if (capacity <= 0) {
                throw new IllegalArgumentException("capacity must be greater than zero");
            }
            if (occupied < 0 || occupied > capacity) {
                throw new IllegalArgumentException("occupied must be between 0 and capacity");
            }
        }

        public int freeBeds() {
            return capacity - occupied;
        }

        public boolean hasSpace() {
            return freeBeds() > 0;
        }
    }
}
