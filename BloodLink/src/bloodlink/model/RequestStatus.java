package bloodlink.model;

/** Lifecycle state of a Patient's blood request. */
public enum RequestStatus {
    PENDING("Pending"),
    FULFILLED("Fulfilled");

    private final String label;

    RequestStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
