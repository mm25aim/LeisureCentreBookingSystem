package leisure;

public enum TimeSlot {
    MORNING,
    AFTERNOON,
    EVENING;

    public static TimeSlot fromMenu(int n) {
        switch (n) {
            case 1: return MORNING;
            case 2: return AFTERNOON;
            case 3: return EVENING;
            default: throw new IllegalArgumentException("Time slot must be 1-3");
        }
    }
}
