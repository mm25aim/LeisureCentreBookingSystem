package leisure;

public enum Day {
    SATURDAY,
    SUNDAY;

    public static Day fromInput(String input) {
        if (input == null) throw new IllegalArgumentException("Day cannot be null");
        String s = input.trim().toLowerCase();
        if (s.startsWith("sat")) return SATURDAY;
        if (s.startsWith("sun")) return SUNDAY;
        throw new IllegalArgumentException("Day must be Saturday or Sunday");
    }
}
