package bloodlink.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A single physical unit of donated blood. This is the object FEFO and
 * compatibility matching actually compete over.
 */
public class BloodUnit {

    private static int counter = 1000;

    private final String unitId;
    private final BloodType bloodType;
    private final Donor donor; // may be null for manually-entered stock
    private final LocalDate collectionDate;
    private final LocalDate expiryDate;
    private UnitStatus status;

    public BloodUnit(BloodType bloodType, Donor donor, LocalDate expiryDate) {
        this.unitId = "U" + (counter++);
        this.bloodType = bloodType;
        this.donor = donor;
        this.collectionDate = LocalDate.now();
        this.expiryDate = expiryDate;
        this.status = UnitStatus.AVAILABLE;
    }

    public String getUnitId() {
        return unitId;
    }

    public BloodType getBloodType() {
        return bloodType;
    }

    public Donor getDonor() {
        return donor;
    }

    public LocalDate getCollectionDate() {
        return collectionDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public UnitStatus getStatus() {
        return status;
    }

    public void setStatus(UnitStatus status) {
        this.status = status;
    }

    public long daysUntilExpiry() {
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    public boolean isExpired() {
        return daysUntilExpiry() < 0;
    }

    public boolean isNearExpiry(int thresholdDays) {
        long d = daysUntilExpiry();
        return d >= 0 && d <= thresholdDays;
    }

    @Override
    public String toString() {
        String donorName = (donor != null) ? donor.getName() : "Manual Stock";
        return String.format("%s | %s | Exp: %s (%dd left) | %s | Donor: %s",
                unitId, bloodType, expiryDate, daysUntilExpiry(), status, donorName);
    }
}
