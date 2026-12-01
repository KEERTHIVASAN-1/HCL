package com.hclhostel.day14;

import com.hclhostel.day14.HostelModel.Room;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * 1. Functional Programming
 *    - Lambda expressions
 *    - The four core functional interfaces: Predicate, Function, Consumer, Supplier
 *    - Method references (ClassName::method)
 */
public final class LambdaBasics {

    private LambdaBasics() {
    }

    public static void run() {
        System.out.println("\n=== 1. Lambda Expressions & Functional Interfaces ===");
        List<Room> rooms = SampleData.rooms();

        // Predicate<T>: T -> boolean   (used for filtering / testing)
        Predicate<Room> hasSpace = room -> room.freeBeds() > 0;
        System.out.println("A-101 has space? " + hasSpace.test(rooms.get(0)));

        // Function<T,R>: T -> R   (used for transforming one value into another)
        Function<Room, String> label = room -> room.number() + " (" + room.freeBeds() + " free)";
        System.out.println("Label: " + label.apply(rooms.get(0)));

        // Consumer<T>: T -> void   (used to do something with a value, e.g. print)
        Consumer<Room> printer = room -> System.out.println("  * " + label.apply(room));
        rooms.forEach(printer);

        // Supplier<T>: () -> T   (used to produce a value on demand, e.g. a default)
        Supplier<Room> spareRoom = () -> new Room("Z-999", "Z", 2, 0);
        System.out.println("Spare room: " + spareRoom.get().number());

        // ---- Method references: a shorter lambda when you only call one method ----
        Function<Room, Integer> freeBeds = Room::freeBeds;          // instance method of the argument
        Function<Room, String> number = Room::number;
        Consumer<Room> byValue = System.out::println;               // method on a fixed instance

        System.out.println("Free beds via method ref: " + freeBeds.apply(rooms.get(0)));
        System.out.print("Room numbers: ");
        rooms.stream().map(number).forEach(r -> System.out.print(r + " "));
        System.out.println();
        byValue.accept(rooms.get(2));
    }
}
