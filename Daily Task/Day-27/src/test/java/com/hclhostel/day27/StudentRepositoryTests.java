package com.hclhostel.day27;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@DataJpaTest
class StudentRepositoryTests {
    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void derivesRoomQueryAndAppliesPaginationAndSorting() {
        Room room = roomRepository.save(new Room("A-101"));
        studentRepository.save(new Student("Zara", "zara@example.test", room));
        studentRepository.save(new Student("Asha", "asha@example.test", room));

        Page<Student> firstPage = studentRepository.findByRoom_Id(
                room.getId(), PageRequest.of(0, 1, Sort.by("name").ascending()));

        assertEquals(2, firstPage.getTotalElements());
        assertEquals(1, firstPage.getContent().size());
        assertEquals("Asha", firstPage.getContent().get(0).getName());
    }
}
