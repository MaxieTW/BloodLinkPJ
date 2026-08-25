package bloodlink.gui;

import bloodlink.bank.BloodBank;
import bloodlink.matching.CompatibilityMatchStrategy;
import bloodlink.matching.MatchResult;
import bloodlink.matching.MatchingStrategy;
import bloodlink.matching.StrictMatchStrategy;
import bloodlink.model.*;
import bloodlink.service.RequestProcessor;
import bloodlink.service.TransactionLogger;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Main application window. Wires together BloodBank (data), RequestProcessor
 * (logic) and TransactionLogger (persistence) behind a dashboard: stock on
 * the left, requests on the right, a strategy toggle + Run button up top,
 * and a live transaction log at the bottom.
 */
public class BloodLinkGUI extends JFrame {

    private final BloodBank bank = new BloodBank();
    private final TransactionLogger logger = new TransactionLogger("data/transactions.log");
    private final RequestProcessor processor = new RequestProcessor(logger);

    private final MatchingStrategy strictStrategy = new StrictMatchStrategy();
    private final MatchingStrategy compatibilityStrategy = new CompatibilityMatchStrategy();
    private MatchingStrategy currentStrategy = compatibilityStrategy;

    private DefaultTableModel stockModel;
    private DefaultTableModel requestModel;
    private JTextArea outputLog;

    private static final int WASTE_RISK_DAYS = 5;

    public BloodLinkGUI() {
        setTitle("BloodLink \u2014 SDG 3: Compatibility & Expiry-Aware Blood Allocation");
        setSize(1150, 740);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        add(buildTopPanel(), BorderLayout.NORTH);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildStockPanel(), buildRequestPanel());
        centerSplit.setResizeWeight(0.5);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, centerSplit, buildOutputPanel());
        mainSplit.setResizeWeight(0.62);
        add(mainSplit, BorderLayout.CENTER);

        seedSampleData();
        refreshStockTable();
        refreshRequestTable();
    }

    // ---------------------------------------------------------------- UI

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JLabel title = new JLabel("BloodLink");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel subtitle = new JLabel("  SDG 3 \u2014 Good Health & Well-being");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel titleBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleBox.add(title);
        titleBox.add(subtitle);
        panel.add(titleBox, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        JRadioButton strictRadio = new JRadioButton("Strict Match");
        JRadioButton compatRadio = new JRadioButton("Compatibility Match (FEFO)", true);
        ButtonGroup group = new ButtonGroup();
        group.add(strictRadio);
        group.add(compatRadio);

        strictRadio.addActionListener(e -> currentStrategy = strictStrategy);
        compatRadio.addActionListener(e -> currentStrategy = compatibilityStrategy);

        JButton runButton = new JButton("Run Matching");
        runButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        runButton.addActionListener(e -> runMatching());

        controls.add(strictRadio);
        controls.add(compatRadio);
        controls.add(runButton);

        panel.add(controls, BorderLayout.EAST);
        return panel;
    }

    private JPanel buildStockPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Blood Stock"));

        stockModel = new DefaultTableModel(new String[]{"Type", "Available Units", "Nearest Expiry", "Waste-Risk"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(stockModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton addStockButton = new JButton("Register Donation (Add Stock)");
        addStockButton.addActionListener(e -> showAddDonorDialog());
        panel.add(addStockButton, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildRequestPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Patient Requests"));

        requestModel = new DefaultTableModel(new String[]{"ID", "Name", "Type", "Urgency", "Status", "Assigned Unit"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(requestModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton addRequestButton = new JButton("New Patient Request");
        addRequestButton.addActionListener(e -> showAddPatientDialog());
        panel.add(addRequestButton, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Transaction Log"));

        outputLog = new JTextArea();
        outputLog.setEditable(false);
        outputLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        panel.add(new JScrollPane(outputLog), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

        JButton viewFileButton = new JButton("View Saved Log File");
        viewFileButton.addActionListener(e -> {
            List<String> lines = logger.readAll();
            JTextArea area = new JTextArea(String.join("\n", lines));
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane scroll = new JScrollPane(area);
            scroll.setPreferredSize(new Dimension(650, 400));
            JOptionPane.showMessageDialog(this, scroll, "data/transactions.log", JOptionPane.PLAIN_MESSAGE);
        });

        JButton wasteButton = new JButton("Waste-Risk Report");
        wasteButton.addActionListener(e -> {
            bank.refreshExpiry();
            List<BloodUnit> risky = bank.getExpiringSoon(WASTE_RISK_DAYS);
            StringBuilder sb = new StringBuilder();
            if (risky.isEmpty()) {
                sb.append("No available units within ").append(WASTE_RISK_DAYS).append(" days of expiry.");
            } else {
                for (BloodUnit u : risky) {
                    sb.append(u.toString()).append("\n");
                }
            }
            JTextArea area = new JTextArea(sb.toString());
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane scroll = new JScrollPane(area);
            scroll.setPreferredSize(new Dimension(600, 300));
            JOptionPane.showMessageDialog(this, scroll, "Units Nearing Expiry (Waste-Risk)", JOptionPane.WARNING_MESSAGE);
        });

        buttons.add(viewFileButton);
        buttons.add(wasteButton);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    // ------------------------------------------------------------ actions

    private void runMatching() {
        List<MatchResult> results = processor.runMatching(bank, currentStrategy);

        if (results.isEmpty()) {
            outputLog.append("No pending requests to process.\n");
        } else {
            outputLog.append("=== Running matching with: " + currentStrategy.getName() + " ===\n");
            for (MatchResult r : results) {
                Patient p = r.getPatient();
                if (r.isMatched()) {
                    BloodUnit u = r.getUnit();
                    outputLog.append(String.format("  MATCHED  %s (%s, %s) -> Unit %s [%s, exp %s]%n",
                            p.getName(), p.getBloodType(), p.getUrgency(), u.getUnitId(), u.getBloodType(), u.getExpiryDate()));
                } else {
                    outputLog.append(String.format("  NO MATCH %s (%s, %s) -> no compatible stock available%n",
                            p.getName(), p.getBloodType(), p.getUrgency()));
                }
            }
            outputLog.append("\n");
        }
        outputLog.setCaretPosition(outputLog.getDocument().getLength());

        refreshStockTable();
        refreshRequestTable();
    }

    private void showAddDonorDialog() {
        JTextField nameField = new JTextField();
        JComboBox<BloodType> typeCombo = new JComboBox<>(BloodType.values());
        JSpinner expirySpinner = new JSpinner(new SpinnerNumberModel(30, 1, 90, 1));

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Donor Name:"));
        form.add(nameField);
        form.add(new JLabel("Blood Type:"));
        form.add(typeCombo);
        form.add(new JLabel("Days Until Expiry:"));
        form.add(expirySpinner);

        int result = JOptionPane.showConfirmDialog(this, form, "Register Donation",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) name = "Anonymous Donor";
            BloodType type = (BloodType) typeCombo.getSelectedItem();
            int days = (Integer) expirySpinner.getValue();

            Donor donor = new Donor(name, "N/A", type);
            BloodUnit unit = donor.donateBlood(LocalDate.now().plusDays(days));
            bank.addUnit(unit);

            outputLog.append(String.format("Stock added: %s donated by %s, unit %s, expires %s%n",
                    type, donor.getName(), unit.getUnitId(), unit.getExpiryDate()));
            refreshStockTable();
        }
    }

    private void showAddPatientDialog() {
        JTextField nameField = new JTextField();
        JComboBox<BloodType> typeCombo = new JComboBox<>(BloodType.values());
        JComboBox<Urgency> urgencyCombo = new JComboBox<>(Urgency.values());

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Patient Name:"));
        form.add(nameField);
        form.add(new JLabel("Blood Type Needed:"));
        form.add(typeCombo);
        form.add(new JLabel("Urgency:"));
        form.add(urgencyCombo);

        int result = JOptionPane.showConfirmDialog(this, form, "New Patient Request",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) name = "Unnamed Patient";
            BloodType type = (BloodType) typeCombo.getSelectedItem();
            Urgency urgency = (Urgency) urgencyCombo.getSelectedItem();

            Patient patient = new Patient(name, "N/A", type, urgency);
            bank.addRequest(patient);

            outputLog.append(String.format("Request added: %s needs %s (%s)%n", name, type, urgency));
            refreshRequestTable();
        }
    }

    // ------------------------------------------------------------- tables

    private void refreshStockTable() {
        bank.refreshExpiry();
        stockModel.setRowCount(0);
        for (BloodType type : BloodType.values()) {
            List<BloodUnit> available = bank.getAvailableUnits(type);
            String nearest = available.isEmpty()
                    ? "-"
                    : available.get(0).getExpiryDate() + " (" + available.get(0).daysUntilExpiry() + "d)";
            boolean wasteRisk = !available.isEmpty() && available.get(0).isNearExpiry(WASTE_RISK_DAYS);
            stockModel.addRow(new Object[]{type.toString(), available.size(), nearest, wasteRisk ? "YES" : ""});
        }
    }

    private void refreshRequestTable() {
        requestModel.setRowCount(0);
        for (Patient p : bank.getAllRequests()) {
            String assigned = (p.getAssignedUnit() != null) ? p.getAssignedUnit().getUnitId() : "-";
            requestModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getBloodType().toString(),
                    p.getUrgency().toString(), p.getStatus().toString(), assigned});
        }
    }

    // --------------------------------------------------------- demo data

    /**
     * Pre-loads the exact scenario used to design this system, so the demo
     * has a guaranteed, known-good story to walk through:
     * O- (1 unit expiring in 2 days, 1 in 30 days), A+ (5 units), B+ (1 unit).
     * Patient A needs A+ (Emergency), Patient B needs AB+ (Urgent), Patient C needs B+ (Routine).
     */
    private void seedSampleData() {
        Donor d1 = new Donor("Amir Hafiz", "N/A", BloodType.O_NEGATIVE);
        bank.addUnit(d1.donateBlood(LocalDate.now().plusDays(2)));

        Donor d2 = new Donor("Siti Nabila", "N/A", BloodType.O_NEGATIVE);
        bank.addUnit(d2.donateBlood(LocalDate.now().plusDays(30)));

        int[] aPlusExpiries = {20, 15, 25, 10, 40};
        for (int i = 0; i < aPlusExpiries.length; i++) {
            Donor d = new Donor("A+ Donor " + (i + 1), "N/A", BloodType.A_POSITIVE);
            bank.addUnit(d.donateBlood(LocalDate.now().plusDays(aPlusExpiries[i])));
        }

        Donor d3 = new Donor("Wei Ming", "N/A", BloodType.B_POSITIVE);
        bank.addUnit(d3.donateBlood(LocalDate.now().plusDays(12)));

        bank.addRequest(new Patient("Patient A", "N/A", BloodType.A_POSITIVE, Urgency.EMERGENCY));
        bank.addRequest(new Patient("Patient B", "N/A", BloodType.AB_POSITIVE, Urgency.URGENT));
        bank.addRequest(new Patient("Patient C", "N/A", BloodType.B_POSITIVE, Urgency.ROUTINE));
    }
}
