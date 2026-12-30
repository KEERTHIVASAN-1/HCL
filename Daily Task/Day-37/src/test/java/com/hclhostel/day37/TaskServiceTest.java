package com.hclhostel.day37;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
class TaskServiceTest {
    @Test void rejectsBlankTitle() {
        assertThrows(IllegalArgumentException.class, () -> new TaskService().create(" "));
    }
}
