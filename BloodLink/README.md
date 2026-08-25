# BloodLink

**SDG 3 — Good Health & Well-being**
Java Swing application that simulates urgency-ranked, compatibility-aware, expiry-driven blood allocation for a blood bank.

## The problem

Blood expires (~42 days) and donor-recipient compatibility isn't 1-to-1 — it's a chart. Real blood banks lose usable stock when allocation ignores both facts at once: giving every patient their exact blood type wastes near-expiry stock of *other* compatible types that could have been used instead. BloodLink allocates against both constraints simultaneously.

## How it works

1. Patient requests are sorted by urgency: **Emergency > Urgent > Routine**, earliest-submitted first within a tier.
2. Requests are resolved **one at a time**, in that order, against current stock — an earlier match changes what's available for the next request.
3. For each request, the active **matching strategy** decides which unit gets issued:
   - **Strict Match** — exact blood type only.
   - **Compatibility Match (FEFO)** — checks every donor type the patient can safely receive (per the ABO/Rh chart), then issues whichever compatible unit is closest to expiring, even if it's not the patient's own type.
4. Every match/no-match decision is appended to `data/transactions.log`.

## Requirements

- **JDK 11 or newer** (uses only `javax.swing` + `java.time` + `java.nio.file` — no external libraries).
- Check you have it: `java -version` and `javac -version` in a terminal. If `javac` is missing, install a full JDK (not just a JRE) — e.g. [Adoptium Temurin](https://adoptium.net/).

## How to run (2 commands)

From inside the `BloodLink` folder:

```bash
# 1. Compile everything into an "out" folder
javac -d out $(find src -name "*.java")

# 2. Run it
java -cp out bloodlink.Main
```

**Windows (PowerShell), if `find` isn't available:**
```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java -Path src).FullName
java -cp out bloodlink.Main
```

**Or in an IDE (IntelliJ / Eclipse / VS Code):** open the `BloodLink` folder as a project with `src` marked as the source root, then run `bloodlink.Main`.

The app opens with sample data already loaded (see "Demo script" below) so you have something to show immediately — you don't need to type anything in to start demoing.

## Project structure

```
BloodLink/
├── src/bloodlink/
│   ├── Main.java                       entry point
│   ├── model/                          domain objects
│   │   ├── Person.java                 abstract superclass (inheritance root)
│   │   ├── Donor.java                  extends Person
│   │   ├── Patient.java                extends Person
│   │   ├── BloodUnit.java              a single physical unit of blood
│   │   ├── BloodType.java              enum, 8 types
│   │   ├── Urgency.java                enum, Emergency/Urgent/Routine
│   │   ├── UnitStatus.java             enum, Available/Issued/Expired
│   │   └── RequestStatus.java          enum, Pending/Fulfilled
│   ├── bank/
│   │   ├── BloodBank.java              inventory + request storage
│   │   └── CompatibilityChart.java     static ABO/Rh compatibility table
│   ├── matching/
│   │   ├── MatchingStrategy.java       interface (abstraction)
│   │   ├── StrictMatchStrategy.java    exact-type-only implementation
│   │   ├── CompatibilityMatchStrategy.java  chart + FEFO implementation
│   │   └── MatchResult.java            outcome of one match attempt
│   ├── service/
│   │   ├── RequestProcessor.java       sorts + runs the matching batch
│   │   └── TransactionLogger.java      file I/O (write + read the log)
│   └── gui/
│       └── BloodLinkGUI.java           Swing dashboard
├── data/transactions.log               created automatically at runtime
└── README.md
```

## OOP requirement mapping (for your report)

| Requirement | Where |
|---|---|
| 6–8+ classes | 8 model classes + BloodBank, CompatibilityChart, 2 strategies, RequestProcessor, TransactionLogger, GUI = 15 |
| Encapsulation | All fields `private`/`protected` with getters/setters across every class |
| Inheritance | `Person` (abstract) → `Donor`, `Patient` |
| Polymorphism | `MatchingStrategy strategy` reference in `RequestProcessor` calls `strategy.findMatch(...)` — behavior changes at runtime depending on whether a `StrictMatchStrategy` or `CompatibilityMatchStrategy` is plugged in. Also `Person.getSummary()` overridden differently by `Donor`/`Patient`. |
| Abstraction | `Person` abstract class; `MatchingStrategy` interface |
| Collections | `EnumMap<BloodType, List<BloodUnit>>` in `BloodBank`, `List<Patient>`, `List<MatchResult>`, sorting via `Comparator` |
| File I/O | `TransactionLogger` — appends on every match/no-match, reads back on demand via the "View Saved Log File" button |
| Decision-making / loops | Urgency sort + comparator, FEFO selection loop, expiry checks, waste-risk threshold checks |

## Demo script (matches the pre-loaded sample data)

The app seeds this exact scenario on startup so it's repeatable in front of your lecturer:

- **Stock:** O- ×2 (one expiring in 2 days, one in 30), A+ ×5 (mixed expiries), B+ ×1
- **Requests:** Patient A needs A+ (Emergency), Patient B needs AB+ (Urgent), Patient C needs B+ (Routine)

Suggested flow:
1. Point out the Stock and Request tables as-is — explain the scenario.
2. Make sure **Compatibility Match (FEFO)** is selected (it's the default), click **Run Matching**.
3. Walk through the log output live:
   - Patient A (Emergency) goes first, takes an A+ unit directly.
   - Patient B (Urgent, AB+) — explain AB+ is the universal recipient — watch it get issued the **O- unit expiring in 2 days**, not fresh A+ or the other O- unit, because FEFO picks the soonest-to-expire compatible unit across *all* types.
   - Patient C (Routine) goes last, takes the B+ unit.
4. Click **Waste-Risk Report** to show the near-expiry flag mechanism.
5. Add a new patient request live (**New Patient Request** button) to show the system isn't hardcoded.
6. Switch to **Strict Match**, add the same patient again, click **Run Matching** — show the difference: strict mode won't cross-match, so a request with no exact-type stock will show "NO MATCH" even when compatible stock exists. This is your polymorphism payoff moment.
7. Click **View Saved Log File** to show the persisted audit trail on disk.

## Pushing to GitHub (for your submission)

```bash
cd BloodLink
git init
git add .
git commit -m "BloodLink: SDG3 blood allocation system"
git branch -M main
git remote add origin <your-empty-github-repo-url>
git push -u origin main
```

## Known limitations (state these in your report's Discussion section — naming them scores better than hiding them)

- Whole-unit blood only; no plasma/platelet subtyping.
- In-memory + file log only — no database, no login/multi-user (not required at this scope).
- No partial-unit splitting; each request consumes exactly one whole unit.
- Same-tier tie-breaking uses submission timestamp only, not clinical severity scoring.
