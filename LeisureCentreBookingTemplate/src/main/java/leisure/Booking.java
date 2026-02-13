package leisure;

import java.util.Optional;
//
public class Booking {
    private final int id;
    private final int memberId;
    private Lesson lesson;
    private BookingStatus status;
    private Review review; // set when attended

    public Booking(int id, int memberId, Lesson lesson) {
        this.id = id;
        this.memberId = memberId;
        this.lesson = lesson;
        this.status = BookingStatus.BOOKED;
    }

    public int getId() { return id; }
    public int getMemberId() { return memberId; }
    public Lesson getLesson() { return lesson; }
    public BookingStatus getStatus() { return status; }
    public Optional<Review> getReview() { return Optional.ofNullable(review); }

    public void changeLesson(Lesson newLesson) {
        this.lesson = newLesson;
        this.status = BookingStatus.CHANGED;
    }

    public void cancel() {
        this.status = BookingStatus.CANCELLED;
    }

    public void attend(Review review) {
        this.review = review;
        this.status = BookingStatus.ATTENDED;
    }

    @Override
    public String toString() {
        return String.format("Booking #%d | Member %d | Lesson %d | %s",
                id, memberId, lesson.getId(), status);
    }
}
