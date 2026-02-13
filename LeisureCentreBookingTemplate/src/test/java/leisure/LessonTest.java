package leisure;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LessonTest {

    @Test
    void capacityIsEnforced() {
        Lesson lesson = new Lesson(1, "Yoga", 5, 1, Day.SATURDAY, TimeSlot.MORNING, 10, 4);

        assertTrue(lesson.hasSpace());
        lesson.reserveSeat();
        lesson.reserveSeat();
        lesson.reserveSeat();
        lesson.reserveSeat();
        assertFalse(lesson.hasSpace());

        assertThrows(IllegalStateException.class, lesson::reserveSeat);
    }
}
