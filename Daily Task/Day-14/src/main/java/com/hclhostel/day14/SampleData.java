package com.hclhostel.day14;

import com.hclhostel.day14.HostelModel.Person;
import com.hclhostel.day14.HostelModel.Room;
import com.hclhostel.day14.HostelModel.Student;
import com.hclhostel.day14.HostelModel.Warden;

import java.util.List;

/**
 * Tiny in-memory data set used by every demo.
 * Kept small on purpose so the examples stay easy to follow.
 */
public final class SampleData {

    private SampleData() {
    }

    public static List<Room> rooms() {
        return List.of(
                new Room("A-101", "A", 2, 1),
                new Room("A-102", "A", 1, 1),
                new Room("B-201", "B", 3, 0),
                new Room("B-202", "B", 2, 2));
    }

    public static List<Person> people() {
        return List.of(
                new Student("S1", "Asha", "asha@campus.edu"),
                new Student("S2", "Ravi", "ravi@campus.edu"),
                new Warden("W1", "Priya", "Night"));
    }
}
