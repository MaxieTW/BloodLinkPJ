package bloodlink.matching;

import bloodlink.bank.BloodBank;
import bloodlink.model.Patient;

/**
 * Contract for "how do we pick a unit for this patient". BloodBank and
 * RequestProcessor never know or care which implementation is plugged in —
 * they just call findMatch(). Swapping StrictMatchStrategy for
 * CompatibilityMatchStrategy at runtime changes matching behavior without
 * changing a single line of calling code. This is the abstraction +
 * runtime-polymorphism requirement.
 */
public interface MatchingStrategy {

    MatchResult findMatch(BloodBank bank, Patient patient);

    String getName();
}
