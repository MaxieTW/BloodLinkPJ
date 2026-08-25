package bloodlink.model;

/**
 * Request urgency. Lower priority number = handled first.
 * Emergency (1) > Urgent (2) > Routine (3).
 */
public enum Urgency {
    EMERGENCY(1, "Emergency"),
    URGENT(2, "Urgent"),
    ROUTINE(3, "Routine");

    private final int priority;
    private final String label;

    Urgency(int priority, String label) {
        this.priority = priority;
        this.label = label;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public String toString() {
        return label;
    }
}
