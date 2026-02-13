package leisure;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core business logic for FLC booking management.
 * - No external DB required (in-memory lists).
 * - Capacity per lesson is 4.
 * - Members cannot make duplicate bookings for same lesson.
 * - Members cannot have time conflicts (same weekend + day + slot).
 * - Booking can be changed/cancelled before attending.
 * - Reviews only created when attending.
 */
public class BookingSystem {

    private final Map<Integer, Member> membersById = new LinkedHashMap<>();
    private final Map<Integer, Lesson> lessonsById = new LinkedHashMap<>();
    private final Map<Integer, Booking> bookingsById = new LinkedHashMap<>();
    private final List<Review> reviews = new ArrayList<>();

    private int nextMemberId = 1;
    private int nextLessonId = 1;
    private int nextBookingId = 1000;

    public BookingSystem() {
        seedMembers(10);
        seedTimetableForTwoMonths();
        seedSomeBookingsAndReviews(); // ensure >= 20 reviews exist for report demo
    }

    // ------------------ Seed data (required by coursework) ------------------

    private void seedMembers(int count) {
        for (int i = 1; i <= count; i++) {
            addMember("Member " + i);
        }
    }

    /**
     * Creates 8 weekends (48 lessons) across 2 months.
     * Month 5 => weekends 1-4, Month 6 => weekends 5-8.
     * 6 lessons each weekend (Sat/Sun x Morning/Afternoon/Evening).
     */
    private void seedTimetableForTwoMonths() {
        // Prices fixed per exercise across all times
        Map<String, Integer> priceByExercise = new LinkedHashMap<>();
        priceByExercise.put("Yoga", 10);
        priceByExercise.put("Zumba", 12);
        priceByExercise.put("Aquacise", 14);
        priceByExercise.put("Box Fit", 15);

        String[] rotation = priceByExercise.keySet().toArray(new String[0]);

        for (int weekend = 1; weekend <= 8; weekend++) {
            int month = (weekend <= 4) ? 5 : 6;

            // Assign exercises in a simple rotation so the timetable contains variety
            // 6 lessons per weekend
            String ex1 = rotation[(weekend * 0) % rotation.length];
            String ex2 = rotation[(weekend * 1) % rotation.length];
            String ex3 = rotation[(weekend * 2) % rotation.length];
            String ex4 = rotation[(weekend * 3) % rotation.length];

            // Saturday
            addLesson(ex1, month, weekend, Day.SATURDAY, TimeSlot.MORNING, priceByExercise.get(ex1));
            addLesson(ex2, month, weekend, Day.SATURDAY, TimeSlot.AFTERNOON, priceByExercise.get(ex2));
            addLesson(ex3, month, weekend, Day.SATURDAY, TimeSlot.EVENING, priceByExercise.get(ex3));

            // Sunday
            addLesson(ex2, month, weekend, Day.SUNDAY, TimeSlot.MORNING, priceByExercise.get(ex2));
            addLesson(ex4, month, weekend, Day.SUNDAY, TimeSlot.AFTERNOON, priceByExercise.get(ex4));
            addLesson(ex1, month, weekend, Day.SUNDAY, TimeSlot.EVENING, priceByExercise.get(ex1));
        }
    }

    private void seedSomeBookingsAndReviews() {
        // Create some attended bookings with reviews so reports have data (>= 20)
        Random rnd = new Random(42);
        List<Integer> memberIds = new ArrayList<>(membersById.keySet());
        List<Integer> lessonIds = new ArrayList<>(lessonsById.keySet());

        int createdReviews = 0;
        int attempts = 0;
        while (createdReviews < 22 && attempts < 2000) {
            attempts++;

            int memberId = memberIds.get(rnd.nextInt(memberIds.size()));
            int lessonId = lessonIds.get(rnd.nextInt(lessonIds.size()));

            Optional<Integer> bookingId = bookLesson(memberId, lessonId);
            if (!bookingId.isPresent()) continue;

            int rating = 1 + rnd.nextInt(5);
            String text = "Auto review " + (createdReviews + 1);
            boolean attended = attendLesson(bookingId.get(), text, rating);
            if (attended) createdReviews++;
        }
    }

    // ------------------ CRUD-like helpers ------------------

    public Member addMember(String name) {
        Member m = new Member(nextMemberId++, name);
        membersById.put(m.getId(), m);
        return m;
    }

    private Lesson addLesson(String exercise, int month, int weekendIndex, Day day, TimeSlot slot, int price) {
        Lesson lesson = new Lesson(nextLessonId++, exercise, month, weekendIndex, day, slot, price, 4);
        lessonsById.put(lesson.getId(), lesson);
        return lesson;
    }

    public Optional<Member> findMember(int memberId) {
        return Optional.ofNullable(membersById.get(memberId));
    }

    public Optional<Lesson> findLesson(int lessonId) {
        return Optional.ofNullable(lessonsById.get(lessonId));
    }

    public Optional<Booking> findBooking(int bookingId) {
        return Optional.ofNullable(bookingsById.get(bookingId));
    }

    public Collection<Member> getAllMembers() {
        return Collections.unmodifiableCollection(membersById.values());
    }

    public Collection<Lesson> getAllLessons() {
        return Collections.unmodifiableCollection(lessonsById.values());
    }

    public Collection<Booking> getAllBookings() {
        return Collections.unmodifiableCollection(bookingsById.values());
    }

    public List<Review> getAllReviews() {
        return Collections.unmodifiableList(reviews);
    }

    // ------------------ Timetable views ------------------

    public List<Lesson> getLessonsByDay(int month, Day day) {
        return lessonsById.values().stream()
                .filter(l -> l.getMonth() == month && l.getDay() == day)
                .sorted(Comparator.comparingInt(Lesson::getWeekendIndex)
                        .thenComparing(Lesson::getTimeSlot)
                        .thenComparing(Lesson::getExercise))
                .collect(Collectors.toList());
    }

    public List<Lesson> getLessonsByExercise(int month, String exercise) {
        String ex = exercise == null ? "" : exercise.trim().toLowerCase();
        return lessonsById.values().stream()
                .filter(l -> l.getMonth() == month && l.getExercise().toLowerCase().equals(ex))
                .sorted(Comparator.comparingInt(Lesson::getWeekendIndex)
                        .thenComparing(Lesson::getDay)
                        .thenComparing(Lesson::getTimeSlot))
                .collect(Collectors.toList());
    }

    // ------------------ Booking rules ------------------

    private boolean isActive(Booking b) {
        return b.getStatus() != BookingStatus.CANCELLED;
    }

    private boolean hasDuplicateBooking(int memberId, int lessonId) {
        return bookingsById.values().stream()
                .filter(this::isActive)
                .anyMatch(b -> b.getMemberId() == memberId && b.getLesson().getId() == lessonId);
    }

    private boolean hasTimeConflict(int memberId, Lesson candidateLesson, Integer ignoreBookingId) {
        for (Booking b : bookingsById.values()) {
            if (!isActive(b)) continue;
            if (b.getMemberId() != memberId) continue;
            if (ignoreBookingId != null && b.getId() == ignoreBookingId) continue;

            Lesson existing = b.getLesson();
            boolean sameSlot = existing.getWeekendIndex() == candidateLesson.getWeekendIndex()
                    && existing.getDay() == candidateLesson.getDay()
                    && existing.getTimeSlot() == candidateLesson.getTimeSlot();
            if (sameSlot) return true;
        }
        return false;
    }

    /**
     * Books a lesson for the member.
     * @return bookingId if successful, empty if unsuccessful.
     */
    public Optional<Integer> bookLesson(int memberId, int lessonId) {
        Member m = membersById.get(memberId);
        Lesson lesson = lessonsById.get(lessonId);
        if (m == null || lesson == null) return Optional.empty();

        if (hasDuplicateBooking(memberId, lessonId)) return Optional.empty();
        if (hasTimeConflict(memberId, lesson, null)) return Optional.empty();
        if (!lesson.hasSpace()) return Optional.empty();

        lesson.reserveSeat();
        Booking booking = new Booking(nextBookingId++, memberId, lesson);
        bookingsById.put(booking.getId(), booking);
        return Optional.of(booking.getId());
    }

    /**
     * Change an existing booking to a new lesson (keeps booking ID).
     */
    public boolean changeBooking(int bookingId, int newLessonId) {
        Booking booking = bookingsById.get(bookingId);
        Lesson newLesson = lessonsById.get(newLessonId);
        if (booking == null || newLesson == null) return false;

        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.ATTENDED) return false;

        int memberId = booking.getMemberId();

        if (hasDuplicateBooking(memberId, newLessonId)) return false;
        if (hasTimeConflict(memberId, newLesson, bookingId)) return false;
        if (!newLesson.hasSpace()) return false;

        // update counts
        booking.getLesson().releaseSeat();
        newLesson.reserveSeat();

        booking.changeLesson(newLesson);
        return true;
    }

    public boolean cancelBooking(int bookingId) {
        Booking booking = bookingsById.get(bookingId);
        if (booking == null) return false;

        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.ATTENDED) return false;

        booking.getLesson().releaseSeat();
        booking.cancel();
        return true;
    }

    public boolean attendLesson(int bookingId, String reviewText, int rating) {
        Booking booking = bookingsById.get(bookingId);
        if (booking == null) return false;

        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.ATTENDED) return false;

        Review review = new Review(bookingId, booking.getLesson().getId(), booking.getMemberId(), reviewText, rating);
        booking.attend(review);
        reviews.add(review);
        return true;
    }

    // ------------------ Reports ------------------

    public double getAverageRatingForLesson(int lessonId, int month) {
        List<Review> rs = reviews.stream()
                .filter(r -> r.getLessonId() == lessonId)
                .collect(Collectors.toList());
        if (rs.isEmpty()) return 0.0;
        int total = rs.stream().mapToInt(Review::getRating).sum();
        return ((double) total) / rs.size();
    }

    public int getAttendedCountForLesson(int lessonId) {
        int count = 0;
        for (Booking b : bookingsById.values()) {
            if (b.getLesson().getId() == lessonId && b.getStatus() == BookingStatus.ATTENDED) count++;
        }
        return count;
    }

    public void printMonthlyLessonReport(int month) {
        System.out.println("\n===== Monthly Lesson Report (Month " + month + ") =====");
        List<Lesson> lessonsInMonth = lessonsById.values().stream()
                .filter(l -> l.getMonth() == month)
                .sorted(Comparator.comparingInt(Lesson::getWeekendIndex)
                        .thenComparing(Lesson::getDay)
                        .thenComparing(Lesson::getTimeSlot))
                .collect(Collectors.toList());

        for (Lesson l : lessonsInMonth) {
            int attended = getAttendedCountForLesson(l.getId());
            double avg = getAverageRatingForLesson(l.getId(), month);
            System.out.printf(
                    "Lesson #%d | W%d %s %s | %-10s | Attended: %d | Avg Rating: %.2f\n",
                    l.getId(), l.getWeekendIndex(), l.getDay(), l.getTimeSlot(), l.getExercise(), attended, avg
            );
        }
    }

    public void printMonthlyChampionExerciseReport(int month) {
        System.out.println("\n===== Monthly Champion Exercise Report (Month " + month + ") =====");

        // Income per exercise type (attended only)
        Map<String, Integer> incomeByExercise = new LinkedHashMap<>();

        for (Booking b : bookingsById.values()) {
            if (b.getStatus() != BookingStatus.ATTENDED) continue;
            Lesson l = b.getLesson();
            if (l.getMonth() != month) continue;

            incomeByExercise.put(l.getExercise(), incomeByExercise.getOrDefault(l.getExercise(), 0) + l.getPrice());
        }

        if (incomeByExercise.isEmpty()) {
            System.out.println("No attended lessons found for this month.");
            return;
        }

        // print all incomes
        int max = -1;
        String champion = null;
        for (Map.Entry<String, Integer> e : incomeByExercise.entrySet()) {
            System.out.printf("%-10s : £%d\n", e.getKey(), e.getValue());
            if (e.getValue() > max) {
                max = e.getValue();
                champion = e.getKey();
            }
        }

        System.out.println("\nChampion exercise type: " + champion + " (£" + max + ")");
    }
}
