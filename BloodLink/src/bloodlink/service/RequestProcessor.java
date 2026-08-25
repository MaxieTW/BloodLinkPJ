package bloodlink.service;

import bloodlink.bank.BloodBank;
import bloodlink.matching.MatchResult;
import bloodlink.matching.MatchingStrategy;
import bloodlink.model.BloodUnit;
import bloodlink.model.Patient;
import bloodlink.model.UnitStatus;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Orchestrates one matching run: sorts pending requests by urgency
 * (Emergency > Urgent > Routine, then earliest submitted first), then
 * resolves them ONE AT A TIME against current stock. This ordering matters —
 * an earlier match changes what stock remains for the next request, which is
 * exactly the cross-request competition the system is meant to demonstrate.
 */
public class RequestProcessor {

    private final TransactionLogger logger;

    public RequestProcessor(TransactionLogger logger) {
        this.logger = logger;
    }

    public List<MatchResult> runMatching(BloodBank bank, MatchingStrategy strategy) {
        bank.refreshExpiry();

        List<Patient> queue = new ArrayList<>(bank.getPendingRequests());
        queue.sort(Comparator
                .comparingInt((Patient p) -> p.getUrgency().getPriority())
                .thenComparing(Patient::getRequestTime));

        List<MatchResult> results = new ArrayList<>();

        for (Patient patient : queue) {
            MatchResult result = strategy.findMatch(bank, patient);

            if (result.isMatched()) {
                BloodUnit unit = result.getUnit();
                unit.setStatus(UnitStatus.ISSUED);
                patient.fulfill(unit);
                logger.log(String.format(
                        "MATCHED | %s (%s, %s) -> Unit %s (%s, exp %s) | Strategy: %s",
                        patient.getName(), patient.getBloodType(), patient.getUrgency(),
                        unit.getUnitId(), unit.getBloodType(), unit.getExpiryDate(), strategy.getName()));
            } else {
                logger.log(String.format(
                        "NO MATCH | %s (%s, %s) | Reason: No compatible stock available | Strategy: %s",
                        patient.getName(), patient.getBloodType(), patient.getUrgency(), strategy.getName()));
            }

            results.add(result);
        }

        return results;
    }
}
