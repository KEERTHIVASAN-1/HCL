package com.hclhostel.day14;

import com.hclhostel.day14.HostelModel.Room;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * 2. Streams API
 *    - Stream creation
 *    - Intermediate operations (lazy) and terminal operations (trigger the work)
 *    - Collectors API
 *    - Parallel streams awareness
 */
public final class StreamBasics {

    private StreamBasics() {
    }

    public static void run() {
        System.out.println("\n=== 2. Streams API ===");
        List<Room> rooms = SampleData.rooms();

        // ---- Stream creation ----
        System.out.println("From a list  : " + rooms.stream().count());
        System.out.println("From values  : " + Stream.of("A-101", "B-201").count());
        System.out.println("From a range : " + IntStream.rangeClosed(1, 3).sum());

        // ---- Intermediate (lazy) + terminal (eager) operations ----
        // Nothing runs until the terminal 'collect' is called.
        List<String> available = rooms.stream()      // source
                .filter(Room::hasSpace)              // intermediate
                .map(Room::number)                   // intermediate
                .sorted()                            // intermediate
                .collect(Collectors.toList());       // terminal
        System.out.println("Available rooms: " + available);

        long fullRooms = rooms.stream().filter(r -> !r.hasSpace()).count();
        System.out.println("Full rooms     : " + fullRooms);

        int totalFree = rooms.stream().mapToInt(Room::freeBeds).sum();
        System.out.println("Total free beds: " + totalFree);

        boolean anyFull = rooms.stream().anyMatch(r -> !r.hasSpace());
        System.out.println("Any full room? : " + anyFull);

        // findFirst returns an Optional (see OptionalDateTime for the full story).
        String firstFree = rooms.stream().filter(Room::hasSpace).map(Room::number).findFirst().orElse("none");
        System.out.println("First available: " + firstFree);

        // ---- Collectors API ----
        Map<String, List<String>> byBlock = rooms.stream()
                .collect(Collectors.groupingBy(Room::block,
                        Collectors.mapping(Room::number, Collectors.toList())));
        System.out.println("Grouped by block: " + byBlock);

        Map<Boolean, List<Room>> partition = rooms.stream()
                .collect(Collectors.partitioningBy(Room::hasSpace));
        System.out.println("Has space / full: " + partition.get(true).size() + " / " + partition.get(false).size());

        String joined = rooms.stream().map(Room::number).collect(Collectors.joining(", "));
        System.out.println("Joined numbers  : " + joined);

        // ---- Parallel streams awareness ----
        // Same result, but the work is split across CPU cores using a shared pool.
        // Use ONLY for large, CPU-heavy, independent jobs with no shared mutable state.
        // For small lists (like ours) a normal sequential stream is faster.
        int parallelFree = rooms.parallelStream().mapToInt(Room::freeBeds).sum();
        System.out.println("Parallel free beds: " + parallelFree);
    }
}
