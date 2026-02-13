package leisure;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MainApp {

    private static final Scanner SC = new Scanner(System.in);

    public static void main(String[] args) {
        BookingSystem system = new BookingSystem();

        System.out.println("=== Furzefield Leisure Centre Booking System ===");
        System.out.println("Pre-registered members (10):");
        system.getAllMembers().forEach(m -> System.out.println("  " + m));

        while (true) {
            System.out.println("\nMenu:");
            System.out.println("1) Book a group exercise lesson");
            System.out.println("2) Change or cancel a booking");
            System.out.println("3) Attend a lesson (write review + rating)");
            System.out.println("4) Monthly lesson report");
            System.out.println("5) Monthly champion exercise type report");
            System.out.println("0) Exit");
            int option = readInt("Choose: ");

            switch (option) {
                case 1:
                    handleBooking(system);
                    break;
                case 2:
                    handleChangeOrCancel(system);
                    break;
                case 3:
                    handleAttend(system);
                    break;
                case 4:
                    handleMonthlyLessonReport(system);
                    break;
                case 5:
                    handleMonthlyChampionReport(system);
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void handleBooking(BookingSystem system) {
        int memberId = readInt("Enter member ID: ");
        if (!system.findMember(memberId).isPresent()) {
            System.out.println("Member not found.");
            return;
        }

        int month = readInt("Enter month number (5 for May, 6 for June): ");
        System.out.println("How would you like to view the timetable?");
        System.out.println("1) By day (Saturday/Sunday)");
        System.out.println("2) By exercise name");
        int viewOption = readInt("Choose: ");

        List<Lesson> options;
        if (viewOption == 1) {
            String dayStr = readLine("Enter day (Saturday/Sunday): ");
            Day day;
            try {
                day = Day.fromInput(dayStr);
            } catch (Exception ex) {
                System.out.println("Invalid day.");
                return;
            }
            options = system.getLessonsByDay(month, day);
        } else if (viewOption == 2) {
            String exercise = readLine("Enter exercise name (Yoga/Zumba/Aquacise/Box Fit): ");
            options = system.getLessonsByExercise(month, exercise);
        } else {
            System.out.println("Invalid option.");
            return;
        }

        if (options.isEmpty()) {
            System.out.println("No lessons found for your selection.");
            return;
        }

        System.out.println("\nAvailable lessons:");
        for (Lesson l : options) System.out.println("  " + l);

        int lessonId = readInt("Enter lesson ID to book: ");

        Optional<Integer> bookingId = system.bookLesson(memberId, lessonId);
        if (bookingId.isPresent()) {
            System.out.println("Booking successful! Your booking ID is: " + bookingId.get());
        } else {
            System.out.println("Booking failed: lesson full / duplicate booking / time conflict / invalid IDs.");

        }
    }
    private static String readNonEmptyString(String prompt) {
        while (true) {
            String s = readLine(prompt).trim();
            if (!s.isEmpty()) return s;
            System.out.println("Input cannot be empty. Try again.");
        }
    }


    private static void handleChangeOrCancel(BookingSystem system) {
        int bookingId = readInt("Enter booking ID: ");
        Optional<Booking> b = system.findBooking(bookingId);
        if (!b.isPresent()) {
            System.out.println("Booking not found.");
            return;
        }

        System.out.println("Booking found: " + b.get());
        System.out.println("1) Change booking");
        System.out.println("2) Cancel booking");
        int option = readInt("Choose: ");

        if (option == 1) {
            int newLessonId = readInt("Enter new lesson ID: ");
            boolean ok = system.changeBooking(bookingId, newLessonId);
            System.out.println(ok ? "Booking changed successfully!" : "Change failed (full/conflict/duplicate/status).");
        } else if (option == 2) {
            boolean ok = system.cancelBooking(bookingId);
            System.out.println(ok ? "Booking cancelled successfully!" : "Cancel failed (already cancelled/attended).");
        } else {
            System.out.println("Invalid option.");
        }
    }

    private static void handleAttend(BookingSystem system) {
        int bookingId = readInt("Enter booking ID to attend: ");
        Optional<Booking> b = system.findBooking(bookingId);
        if (!b.isPresent()) {
            System.out.println("Booking not found.");
            return;
        }

        String reviewText = readNonEmptyString("Write a short review: ");
        int rating = readInt("Rating (1-5): ");
        try {
            boolean ok = system.attendLesson(bookingId, reviewText, rating);
            System.out.println(ok ? "Attendance recorded. Thanks for your review!" : "Attend failed (status/IDs).");
        } catch (Exception ex) {
            System.out.println("Invalid rating. Must be 1-5.");
        }
    }

    private static void handleMonthlyLessonReport(BookingSystem system) {
        int month = readInt("Enter month number (5 or 6): ");
        system.printMonthlyLessonReport(month);
    }

    private static void handleMonthlyChampionReport(BookingSystem system) {
        int month = readInt("Enter month number (5 or 6): ");
        system.printMonthlyChampionExerciseReport(month);
    }

    // ------------------ Input helpers ------------------

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = SC.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SC.nextLine();
    }
}
