package bloodlink.matching;

import bloodlink.bank.BloodBank;
import bloodlink.bank.CompatibilityChart;
import bloodlink.model.BloodType;
import bloodlink.model.BloodUnit;
import bloodlink.model.Patient;

import java.util.List;

/**
 * Broader matching: pulls every donor type the patient can safely receive
 * (per CompatibilityChart), merges all available units across those types,
 * and issues whichever one is closest to expiring — even if that means
 * using a different type than the patient's own, to avoid wasting stock
 * that's about to be thrown out.
 */
public class CompatibilityMatchStrategy implements MatchingStrategy {

    @Override
    public MatchResult findMatch(BloodBank bank, Patient patient) {
        List<BloodType> compatibleTypes = CompatibilityChart.getCompatibleDonorTypes(patient.getBloodType());
        List<BloodUnit> available = bank.getAvailableUnits(compatibleTypes);
        if (available.isEmpty()) {
            return new MatchResult(patient, null, getName());
        }
        // getAvailableUnits(List<BloodType>) merges + sorts FEFO across all compatible types
        return new MatchResult(patient, available.get(0), getName());
    }

    @Override
    public String getName() {
        return "Compatibility Match (FEFO)";
    }
}
