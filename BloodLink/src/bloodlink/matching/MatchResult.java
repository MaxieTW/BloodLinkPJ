package bloodlink.matching;

import bloodlink.model.BloodUnit;
import bloodlink.model.Patient;

/** Outcome of trying to match one patient against current stock. unit is null if no match was found. */
public class MatchResult {

    private final Patient patient;
    private final BloodUnit unit;
    private final String strategyName;

    public MatchResult(Patient patient, BloodUnit unit, String strategyName) {
        this.patient = patient;
        this.unit = unit;
        this.strategyName = strategyName;
    }

    public Patient getPatient() {
        return patient;
    }

    public BloodUnit getUnit() {
        return unit;
    }

    public boolean isMatched() {
        return unit != null;
    }

    public String getStrategyName() {
        return strategyName;
    }
}
