package com.hclhostel.day27;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SampleData {
    @Bean
    ApplicationRunner seedDatabase(RoomRepository roomRepository) {
        return args -> {
            if (roomRepository.count() > 0) {
                return;
            }

            Room firstRoom = new Room("A-101");
            firstRoom.addStudent(new Student("Asha Kumar", "asha@example.test", firstRoom));
            firstRoom.addStudent(new Student("Ravi Das", "ravi@example.test", firstRoom));

            Room secondRoom = new Room("B-202");
            secondRoom.addStudent(new Student("Mira Sen", "mira@example.test", secondRoom));

            roomRepository.save(firstRoom);
            roomRepository.save(secondRoom);
        };
    }
}
