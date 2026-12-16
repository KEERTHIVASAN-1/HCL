package com.hclhostel.day27;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
class Day27ApplicationTests {
    @Autowired
    private StudentRepository studentRepository;

    @Test
    @Transactional
    void initializesSampleStudentsAndTheirRoomRelationship() {
        assertEquals(3, studentRepository.count());
        assertEquals(
                "A-101",
                studentRepository.findByNameContainingIgnoreCase("asha",
                        PageRequest.of(0, 1))
                        .getContent().get(0).getRoom().getRoomNumber());
    }
}
