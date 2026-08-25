package bloodlink.model;

import java.time.LocalDateTime;

/**
 * A patient's request for blood. Holds urgency (drives queue order) and,
 * once matched, the actual unit assigned to it.
 */
public class Patient extends Person {

    private static int counter = 1;

    private final BloodType bloodType;
    private final Urgency urgency;
    private final LocalDateTime requestTime;
    private RequestStatus status;
    private BloodUnit assignedUnit;

    public Patient(String name, String contactNumber, BloodType bloodType, Urgency urgency) {
        super("PT" + (counter++), name, contactNumber);
        this.bloodType = bloodType;
        this.urgency = urgency;
        this.requestTime = LocalDateTime.now();
        this.status = RequestStatus.PENDING;
        this.assignedUnit = null;
    }

    public BloodType getBloodType() {
        return bloodType;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public LocalDateTime getRequestTime() {
        return requestTime;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public BloodUnit getAssignedUnit() {
        return assignedUnit;
    }

    /** Called by RequestProcessor once a matching unit has been found. */
    public void fulfill(BloodUnit unit) {
        this.assignedUnit = unit;
        this.status = RequestStatus.FULFILLED;
    }

    @Override
    public String getSummary() {
        return String.format("Patient %s | %s | needs %s | %s | %s",
                getId(), getName(), bloodType, urgency, status);
    }
}
