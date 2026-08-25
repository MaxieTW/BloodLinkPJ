package bloodlink.matching;

import bloodlink.bank.BloodBank;
import bloodlink.model.BloodUnit;
import bloodlink.model.Patient;

import java.util.List;

/**
 * Conservative matching: only the patient's exact blood type is considered,
 * no compatibility chart lookup at all. Mirrors real protocols used for
 * patients with a history of repeat transfusions, where minor antigen
 * mismatches (not captured by the basic ABO/Rh chart) are a bigger risk.
 */
public class StrictMatchStrategy implements MatchingStrategy {

    @Override
    public MatchResult findMatch(BloodBank bank, Patient patient) {
        List<BloodUnit> available = bank.getAvailableUnits(patient.getBloodType());
        if (available.isEmpty()) {
            return new MatchResult(patient, null, getName());
        }
        // getAvailableUnits() already returns FEFO order (earliest expiry first)
        return new MatchResult(patient, available.get(0), getName());
    }

    @Override
    public String getName() {
        return "Strict Match";
    }
}
