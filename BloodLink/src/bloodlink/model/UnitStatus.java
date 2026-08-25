package bloodlink.model;

/** Lifecycle state of a single BloodUnit. */
public enum UnitStatus {
    AVAILABLE("Available"),
    ISSUED("Issued"),
    EXPIRED("Expired");

    private final String label;

    UnitStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
