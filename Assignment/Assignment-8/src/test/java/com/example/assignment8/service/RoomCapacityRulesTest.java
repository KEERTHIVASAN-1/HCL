package com.example.assignment8.service;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomCapacityRulesTest {

    private static boolean suiteStarted;
    private List<Integer> testInputs;

    @BeforeAll
    static void startSuite() {
        suiteStarted = true;
    }

    @BeforeEach
    void createFreshInputs() {
        testInputs = new ArrayList<>();
    }

    @AfterEach
    void clearInputs() {
        testInputs.clear();
    }

    @AfterAll
    static void finishSuite() {
        suiteStarted = false;
    }

    @Test
    void lifecycleHooksPrepareFreshTestData() {
        testInputs.add(2);

        assertTrue(suiteStarted);
        assertEquals(List.of(2), testInputs);
    }

    @ParameterizedTest
    @CsvSource({
            "0, 2, 4, false",
            "2, 2, 2, false",
            "2, 4, 2, true",
            "3, 5, 2, true"
    })
    void canAllocateHandlesMultipleCapacityCases(
            int occupied,
            int capacity,
            int requestedBeds,
            boolean expected
    ) {
        assertEquals(
                expected,
                RoomCapacityRules.canAllocate(occupied, capacity, requestedBeds)
        );
    }
}
