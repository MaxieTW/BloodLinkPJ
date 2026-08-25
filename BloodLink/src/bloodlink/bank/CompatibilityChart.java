package bloodlink.bank;

import bloodlink.model.BloodType;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Encodes the real ABO/Rh donor-recipient compatibility chart.
 * Direction used everywhere in this system: "which donor types can a
 * PATIENT of type X safely receive from" — since matching always starts
 * from a patient's request, not from a donor.
 *
 * O- is the universal donor (appears in every list).
 * AB+ is the universal recipient (its list contains all 8 types).
 */
public final class CompatibilityChart {

    private static final Map<BloodType, List<BloodType>> RECEIVE_FROM = new EnumMap<>(BloodType.class);

    static {
        RECEIVE_FROM.put(BloodType.O_NEGATIVE, list(BloodType.O_NEGATIVE));
        RECEIVE_FROM.put(BloodType.O_POSITIVE, list(BloodType.O_NEGATIVE, BloodType.O_POSITIVE));
        RECEIVE_FROM.put(BloodType.A_NEGATIVE, list(BloodType.O_NEGATIVE, BloodType.A_NEGATIVE));
        RECEIVE_FROM.put(BloodType.A_POSITIVE, list(
                BloodType.O_NEGATIVE, BloodType.O_POSITIVE, BloodType.A_NEGATIVE, BloodType.A_POSITIVE));
        RECEIVE_FROM.put(BloodType.B_NEGATIVE, list(BloodType.O_NEGATIVE, BloodType.B_NEGATIVE));
        RECEIVE_FROM.put(BloodType.B_POSITIVE, list(
                BloodType.O_NEGATIVE, BloodType.O_POSITIVE, BloodType.B_NEGATIVE, BloodType.B_POSITIVE));
        RECEIVE_FROM.put(BloodType.AB_NEGATIVE, list(
                BloodType.O_NEGATIVE, BloodType.A_NEGATIVE, BloodType.B_NEGATIVE, BloodType.AB_NEGATIVE));
        RECEIVE_FROM.put(BloodType.AB_POSITIVE, list(BloodType.values())); // universal recipient
    }

    private CompatibilityChart() {
        // static utility class, never instantiated
    }

    private static List<BloodType> list(BloodType... types) {
        return Collections.unmodifiableList(Arrays.asList(types));
    }

    /** All donor types that a patient of this type may safely receive, per the chart. */
    public static List<BloodType> getCompatibleDonorTypes(BloodType patientType) {
        return RECEIVE_FROM.get(patientType);
    }

    public static boolean isCompatible(BloodType donorType, BloodType patientType) {
        return RECEIVE_FROM.get(patientType).contains(donorType);
    }
}
