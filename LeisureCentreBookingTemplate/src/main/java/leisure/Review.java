package leisure;

public class Review {
    private final int bookingId;
    private final int lessonId;
    private final int memberId;
    private final String text;
    private final int rating; // 1..5

    public Review(int bookingId, int lessonId, int memberId, String text, int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }

        this.bookingId = bookingId;
        this.lessonId = lessonId;
        this.memberId = memberId;
        this.text = (text == null) ? "" : text.trim();
        this.rating = rating;
    }

    public int getBookingId() { return bookingId; }
    public int getLessonId() { return lessonId; }
    public int getMemberId() { return memberId; }
    public String getText() { return text; }
    public int getRating() { return rating; }
}
