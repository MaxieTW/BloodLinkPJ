package bloodlink.model;

import java.time.LocalDate;

/**
 * A blood donor. A Donor's job in this system is to DONATE — donateBlood()
 * is what actually creates a BloodUnit and adds it to circulation, so this
 * class does real work rather than just existing to satisfy "inheritance".
 */
public class Donor extends Person {

    private static int counter = 1;

    private final BloodType bloodType;
    private int totalDonations;
    private LocalDate lastDonationDate;

    public Donor(String name, String contactNumber, BloodType bloodType) {
        super("D" + (counter++), name, contactNumber);
        this.bloodType = bloodType;
        this.totalDonations = 0;
        this.lastDonationDate = null;
    }

    public BloodType getBloodType() {
        return bloodType;
    }

    public int getTotalDonations() {
        return totalDonations;
    }

    public LocalDate getLastDonationDate() {
        return lastDonationDate;
    }

    /** Registers a donation and returns the new unit that now needs to go into BloodBank stock. */
    public BloodUnit donateBlood(LocalDate expiryDate) {
        this.totalDonations++;
        this.lastDonationDate = LocalDate.now();
        return new BloodUnit(this.bloodType, this, expiryDate);
    }

    @Override
    public String getSummary() {
        return String.format("Donor %s | %s | %s | Total donations: %d",
                getId(), getName(), bloodType, totalDonations);
    }
}
