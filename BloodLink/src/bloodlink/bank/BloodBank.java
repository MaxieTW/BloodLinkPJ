package bloodlink.bank;

import bloodlink.model.BloodType;
import bloodlink.model.BloodUnit;
import bloodlink.model.Patient;
import bloodlink.model.RequestStatus;
import bloodlink.model.UnitStatus;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Central data holder: stock (grouped by BloodType) and the full list of
 * patient requests ever submitted. Matching strategies read from this class
 * but never mutate BloodType keys directly — they only ever remove/issue
 * whole BloodUnit objects that this class hands them.
 */
public class BloodBank {

    private final Map<BloodType, List<BloodUnit>> inventory;
    private final List<Patient> allRequests;

    public BloodBank() {
        inventory = new EnumMap<>(BloodType.class);
        for (BloodType type : BloodType.values()) {
            inventory.put(type, new ArrayList<>());
        }
        allRequests = new ArrayList<>();
    }

    public void addUnit(BloodUnit unit) {
        inventory.get(unit.getBloodType()).add(unit);
    }

    public void addRequest(Patient patient) {
        allRequests.add(patient);
    }

    public List<Patient> getAllRequests() {
        return allRequests;
    }

    public List<Patient> getPendingRequests() {
        return allRequests.stream()
                .filter(p -> p.getStatus() == RequestStatus.PENDING)
                .collect(Collectors.toList());
    }

    /**
     * Flips any AVAILABLE unit that has passed its expiry date to EXPIRED.
     * Call this before every matching run and before refreshing the dashboard,
     * so expired stock never gets silently issued to a patient.
     */
    public void refreshExpiry() {
        for (List<BloodUnit> units : inventory.values()) {
            for (BloodUnit u : units) {
                if (u.getStatus() == UnitStatus.AVAILABLE && u.isExpired()) {
                    u.setStatus(UnitStatus.EXPIRED);
                }
            }
        }
    }

    /** Available units of one exact type, oldest-expiry-first (FEFO order). */
    public List<BloodUnit> getAvailableUnits(BloodType type) {
        return inventory.get(type).stream()
                .filter(u -> u.getStatus() == UnitStatus.AVAILABLE)
                .sorted(Comparator.comparing(BloodUnit::getExpiryDate).thenComparing(BloodUnit::getUnitId))
                .collect(Collectors.toList());
    }

    /** Available units merged across several compatible types, still FEFO-ordered overall. */
    public List<BloodUnit> getAvailableUnits(List<BloodType> types) {
        List<BloodUnit> result = new ArrayList<>();
        for (BloodType t : types) {
            result.addAll(getAvailableUnits(t));
        }
        result.sort(Comparator.comparing(BloodUnit::getExpiryDate).thenComparing(BloodUnit::getUnitId));
        return result;
    }

    public List<BloodUnit> getAllUnits(BloodType type) {
        return inventory.get(type);
    }

    public Map<BloodType, List<BloodUnit>> getInventory() {
        return inventory;
    }

    /** Count of AVAILABLE units per type — used for the stock dashboard. */
    public Map<BloodType, Integer> getStockSummary() {
        Map<BloodType, Integer> summary = new EnumMap<>(BloodType.class);
        for (BloodType type : BloodType.values()) {
            long count = inventory.get(type).stream()
                    .filter(u -> u.getStatus() == UnitStatus.AVAILABLE)
                    .count();
            summary.put(type, (int) count);
        }
        return summary;
    }

    /** Available units within N days of expiring — the waste-risk list. */
    public List<BloodUnit> getExpiringSoon(int thresholdDays) {
        List<BloodUnit> result = new ArrayList<>();
        for (List<BloodUnit> units : inventory.values()) {
            for (BloodUnit u : units) {
                if (u.getStatus() == UnitStatus.AVAILABLE && u.isNearExpiry(thresholdDays)) {
                    result.add(u);
                }
            }
        }
        result.sort(Comparator.comparing(BloodUnit::getExpiryDate));
        return result;
    }
}
