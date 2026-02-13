package leisure;

import java.util.Objects;

public class Lesson {
    private static final int MAX_CAPACITY = 4;
    private final int id;
    private final String exercise; // e.g. Yoga
    private final int month;       // e.g. 5 or 6
    private final int weekendIndex; // 1..8
    private final Day day;
    private final TimeSlot timeSlot;
    private final int price;
    private final int capacity;

    private int bookedCount; // includes booked/changed/attended (not cancelled)

    public Lesson(int id,
                  String exercise,
                  int month,
                  int weekendIndex,
                  Day day,
                  TimeSlot timeSlot,
                  int price,
                  int capacity) {

        if (exercise == null || exercise.trim().isEmpty()) throw new IllegalArgumentException("Exercise is required");
        if (month < 1 || month > 12) throw new IllegalArgumentException("Month must be 1-12");
        if (weekendIndex < 1) throw new IllegalArgumentException("Weekend index must be >= 1");
        if (price <= 0) throw new IllegalArgumentException("Price must be positive");
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");

        this.id = id;
        this.exercise = exercise.trim();
        this.month = month;
        this.weekendIndex = weekendIndex;
        this.day = Objects.requireNonNull(day);
        this.timeSlot = Objects.requireNonNull(timeSlot);
        this.price = price;
        this.capacity = MAX_CAPACITY;
        this.bookedCount = 0;
    }

    public int getId() { return id; }
    public String getExercise() { return exercise; }
    public int getMonth() { return month; }
    public int getWeekendIndex() { return weekendIndex; }
    public Day getDay() { return day; }
    public TimeSlot getTimeSlot() { return timeSlot; }
    public int getPrice() { return price; }
    public int getCapacity() { return capacity; }
    public int getBookedCount() { return bookedCount; }

    public boolean hasSpace() {
        return bookedCount < capacity;
    }

    public void reserveSeat() {
        if (!hasSpace()) throw new IllegalStateException("Lesson is full");
        bookedCount++;
    }

    public void releaseSeat() {
        if (bookedCount <= 0) return;
        bookedCount--;
    }

    public int incomeForAttendedCount(int attendedCount) {
        return attendedCount * price;
    }

    @Override
    public String toString() {
        return String.format(
                "Lesson #%d | M%d W%d | %s %s | %s | £%d | Booked %d/%d",
                id, month, weekendIndex, day, timeSlot, exercise, price, bookedCount, capacity
        );
    }
}
