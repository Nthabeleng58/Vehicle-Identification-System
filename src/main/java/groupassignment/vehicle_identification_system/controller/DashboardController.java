package groupassignment.vehicle_identification_system.controller;

import groupassignment.vehicle_identification_system.dao.VehicleDAO;
import groupassignment.vehicle_identification_system.dao.UserDAO;
import groupassignment.vehicle_identification_system.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

public class DashboardController implements Initializable {

    private String currentUserRole;

    // Dashboard Stats
    @FXML private Label totalVehiclesLabel;
    @FXML private Label totalCustomersLabel;
    @FXML private Label activeCasesLabel;
    @FXML private Label totalViolationsLabel;
    @FXML private Label welcomeLabel;

    // Progress Components
    @FXML private ProgressBar systemProgressBar;
    @FXML private ProgressIndicator dbProgressIndicator;
    @FXML private Label loadPercentageLabel;
    @FXML private Label dbStatusLabel;
    @FXML private Label systemInfoLabel;
    @FXML private Label recordCountLabel;

    // Buttons
    @FXML private Button refreshButton;
    @FXML private Button generateReportButton;
    @FXML private Button logoutButton;
    @FXML private Button registerVehicleBtn;
    @FXML private Button submitQueryBtn;
    @FXML private Button fileViolationBtn;
    @FXML private Button addInsuranceBtn;
    @FXML private Button createUserBtn;
    @FXML private Button updateStatusBtn;
    @FXML private Button searchCaseBtn;

    // Main TabPane
    @FXML private TabPane mainTabPane;

    // Tabs
    @FXML private Tab workshopTab;
    @FXML private Tab policeTab;
    @FXML private Tab customerTab;
    @FXML private Tab insuranceTab;
    @FXML private Tab adminTab;
    @FXML private Tab paginationTab;

    // Pagination
    @FXML private Pagination pagination;

    // Workshop Fields
    @FXML private TextField regField, makeField, modelField, yearField, ownerField, phoneField, emailField;
    @FXML private TableView<Vehicle> workshopTable;
    @FXML private TableColumn<Vehicle, String> colReg, colMake, colModel, colOwner, colPhone, colEmail;
    @FXML private TableColumn<Vehicle, Integer> colYear;

    // Customer Fields
    @FXML private ComboBox<String> vehicleComboBox;
    @FXML private TextArea queryTextArea;
    @FXML private TableView<CustomerQueryDisplay> customerTable;
    @FXML private TableColumn<CustomerQueryDisplay, Integer> colQueryId;
    @FXML private TableColumn<CustomerQueryDisplay, String> colVehicleReg, colQueryText, colResponse;
    @FXML private TableColumn<CustomerQueryDisplay, String> colQueryDate;

    // Police Fields
    @FXML private ComboBox<String> policeVehicleCombo;
    @FXML private ComboBox<String> violationTypeCombo;
    @FXML private TextField fineAmountField;
    @FXML private TextField officerNameField;
    @FXML private TextArea violationDescArea;
    @FXML private TableView<PoliceCaseDisplay> policeTable;
    @FXML private TableColumn<PoliceCaseDisplay, Integer> colViolationId;
    @FXML private TableColumn<PoliceCaseDisplay, String> colCaseNumber;
    @FXML private TableColumn<PoliceCaseDisplay, String> colViolationVehicle;
    @FXML private TableColumn<PoliceCaseDisplay, String> colViolationType;
    @FXML private TableColumn<PoliceCaseDisplay, Double> colFineAmount;
    @FXML private TableColumn<PoliceCaseDisplay, String> colViolationStatus;
    @FXML private TableColumn<PoliceCaseDisplay, String> colOfficerName;

    // Police Management
    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private TextField searchCaseField;
    @FXML private ComboBox<String> updateStatusCombo;
    @FXML private TextArea caseRemarksArea;
    @FXML private Label selectedCaseLabel;

    // Police Stats
    @FXML private Label openCasesLabel;
    @FXML private Label pendingCasesLabel;
    @FXML private Label underInvestigationLabel;
    @FXML private Label closedCasesLabel;
    @FXML private Label resolvedCasesLabel;
    @FXML private Label totalCasesLabel;

    // Sidebar Stats
    @FXML private Label openCasesLabelSide;
    @FXML private Label pendingCasesLabelSide;
    @FXML private Label investigatingCasesLabelSide;
    @FXML private Label closedCasesLabelSide;

    // Insurance Fields
    @FXML private ComboBox<String> insuranceVehicleCombo;
    @FXML private ComboBox<String> insuranceCompanyCombo;
    @FXML private TextField policyNumberField;
    @FXML private DatePicker expiryDatePicker;
    @FXML private TableView<InsuranceRecordDisplay> insuranceTable;
    @FXML private TableColumn<InsuranceRecordDisplay, Integer> colInsuranceId;
    @FXML private TableColumn<InsuranceRecordDisplay, String> colInsuranceVehicle, colInsuranceCompany, colPolicyNumber, colExpiryDate, colInsuranceStatus;

    // Admin Fields
    @FXML private TextField adminUsernameField;
    @FXML private PasswordField adminPasswordField;
    @FXML private ComboBox<String> adminRoleCombo;
    @FXML private TableView<AuthUser> adminUserTable;
    @FXML private TableColumn<AuthUser, Integer> colUserId;
    @FXML private TableColumn<AuthUser, String> colUsername, colUserRole;

    // Pie Chart
    @FXML private PieChart dashboardPieChart;

    private VehicleDAO vehicleDAO = new VehicleDAO();
    private UserDAO userDAO = new UserDAO();
    private ObservableList<Vehicle> vehicles = FXCollections.observableArrayList();
    private ObservableList<PoliceCaseDisplay> policeCases = FXCollections.observableArrayList();
    private ObservableList<CustomerQueryDisplay> customerQueries = FXCollections.observableArrayList();
    private ObservableList<InsuranceRecordDisplay> insuranceRecords = FXCollections.observableArrayList();
    private ObservableList<AuthUser> systemUsers = FXCollections.observableArrayList();

    private int nextQueryId = 4;
    private int nextInsuranceId = 4;
    private PoliceCaseDisplay selectedPoliceCase;

    private Connection getConnection() throws SQLException {
        return groupassignment.vehicle_identification_system.util.DBConnection.getConnection();
    }

    private void createPoliceCasesTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS police_cases (
                case_id SERIAL PRIMARY KEY,
                case_number VARCHAR(50) UNIQUE NOT NULL,
                vehicle_reg VARCHAR(50) NOT NULL,
                violation_type VARCHAR(100) NOT NULL,
                description TEXT,
                officer_name VARCHAR(100) NOT NULL,
                fine_amount DECIMAL(10,2),
                status VARCHAR(30) DEFAULT 'OPEN',
                opened_date DATE DEFAULT CURRENT_DATE,
                closed_date DATE,
                remarks TEXT
            )
            """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createInsuranceTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS insurance_records (
                id SERIAL PRIMARY KEY,
                vehicle_reg VARCHAR(50) NOT NULL,
                company VARCHAR(100) NOT NULL,
                policy_number VARCHAR(50) NOT NULL,
                expiry_date DATE NOT NULL,
                status VARCHAR(20) DEFAULT 'Active'
            )
            """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createCustomerQueriesTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS customer_queries (
                query_id SERIAL PRIMARY KEY,
                vehicle_reg VARCHAR(50) NOT NULL,
                query_text TEXT NOT NULL,
                response_text TEXT,
                query_date DATE DEFAULT CURRENT_DATE,
                status VARCHAR(20) DEFAULT 'Pending'
            )
            """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void setUserRole(String role) {
        this.currentUserRole = role;
        if (welcomeLabel != null) {
            welcomeLabel.setText("Welcome, " + role + "!");
        }
        applyRoleBasedAccess();
        if (role != null && role.equalsIgnoreCase("Police")) {
            loadPoliceCasesFromDatabase();
        }
    }

    private void applyRoleBasedAccess() {
        if (mainTabPane == null) return;
        mainTabPane.getTabs().clear();

        if (currentUserRole == null) return;

        switch(currentUserRole.toLowerCase()) {
            case "admin":
                if (workshopTab != null) mainTabPane.getTabs().add(workshopTab);
                if (policeTab != null) mainTabPane.getTabs().add(policeTab);
                if (customerTab != null) mainTabPane.getTabs().add(customerTab);
                if (insuranceTab != null) mainTabPane.getTabs().add(insuranceTab);
                if (adminTab != null) mainTabPane.getTabs().add(adminTab);
                if (paginationTab != null) mainTabPane.getTabs().add(paginationTab);
                break;
            case "police":
                if (policeTab != null) mainTabPane.getTabs().add(policeTab);
                if (paginationTab != null) mainTabPane.getTabs().add(paginationTab);
                break;
            case "customer":
                if (customerTab != null) mainTabPane.getTabs().add(customerTab);
                if (paginationTab != null) mainTabPane.getTabs().add(paginationTab);
                break;
            default:
                if (workshopTab != null) mainTabPane.getTabs().add(workshopTab);
                if (customerTab != null) mainTabPane.getTabs().add(customerTab);
                if (paginationTab != null) mainTabPane.getTabs().add(paginationTab);
                break;
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        createPoliceCasesTable();
        createInsuranceTable();
        createCustomerQueriesTable();
        setupTableColumns();
        setupComboBoxes();
        loadAllData();
        setupPoliceCaseManagement();
        setupPagination();
        setupPieChart();
        startBackgroundProgress();
        simulateDatabaseConnection();
        loadSampleData();

        // ========== FORCE DATA INTO TABLES - THIS WILL MAKE THEM DISPLAY ==========
        loadDataIntoPoliceTable();
        loadDataIntoInsuranceTable();
        loadDataIntoCustomerTable();
    }

    // ========== FORCE POLICE TABLE DATA ==========
    private void loadDataIntoPoliceTable() {
        policeCases.clear();
        policeCases.add(new PoliceCaseDisplay(1, "CASE-001", "ABC123", "Speeding", "85 in 55 zone", "Officer Smith", 1500, "OPEN", "2024-12-01", ""));
        policeCases.add(new PoliceCaseDisplay(2, "CASE-002", "XYZ789", "No Insurance", "No proof of insurance", "Officer Jones", 5000, "PENDING", "2024-12-02", ""));
        policeCases.add(new PoliceCaseDisplay(3, "CASE-003", "DEF456", "Red Light", "Ran red light", "Officer Brown", 350, "CLOSED", "2024-12-03", "Paid fine"));
        if (policeTable != null) {
            policeTable.setItems(policeCases);
            policeTable.refresh();
        }
        System.out.println("Police table loaded with " + policeCases.size() + " records");
    }

    // ========== FORCE INSURANCE TABLE DATA ==========
    private void loadDataIntoInsuranceTable() {
        insuranceRecords.clear();
        insuranceRecords.add(new InsuranceRecordDisplay(1, "ABC123", "Allianz", "POL-001", "2025-12-31", "Active"));
        insuranceRecords.add(new InsuranceRecordDisplay(2, "XYZ789", "Sanlam", "POL-002", "2024-11-30", "Expiring"));
        insuranceRecords.add(new InsuranceRecordDisplay(3, "DEF456", "Momentum", "POL-003", "2026-01-15", "Active"));
        if (insuranceTable != null) {
            insuranceTable.setItems(insuranceRecords);
            insuranceTable.refresh();
        }
        System.out.println("Insurance table loaded with " + insuranceRecords.size() + " records");
    }

    // ========== FORCE CUSTOMER TABLE DATA ==========
    private void loadDataIntoCustomerTable() {
        customerQueries.clear();
        customerQueries.add(new CustomerQueryDisplay(1, "ABC123", "2024-12-01", "When is my next service due?", "Service in 500km"));
        customerQueries.add(new CustomerQueryDisplay(2, "XYZ789", "2024-12-02", "How to update my info?", "Email sent"));
        customerQueries.add(new CustomerQueryDisplay(3, "DEF456", "2024-12-03", "Insurance help?", "Will call you"));
        if (customerTable != null) {
            customerTable.setItems(customerQueries);
            customerTable.refresh();
        }
        System.out.println("Customer table loaded with " + customerQueries.size() + " records");
    }

    private void setupPoliceCaseManagement() {
        if (statusFilterCombo != null) {
            statusFilterCombo.getItems().addAll("ALL", "OPEN", "PENDING", "UNDER_INVESTIGATION", "CLOSED", "RESOLVED");
            statusFilterCombo.setValue("ALL");
            statusFilterCombo.setOnAction(e -> filterPoliceCases());
        }

        if (searchCaseBtn != null) {
            searchCaseBtn.setOnAction(e -> filterPoliceCases());
        }

        if (updateStatusCombo != null) {
            updateStatusCombo.getItems().addAll("OPEN", "PENDING", "UNDER_INVESTIGATION", "CLOSED", "RESOLVED");
        }

        if (violationTypeCombo != null) {
            violationTypeCombo.getItems().addAll(
                    "Speeding", "Reckless Driving", "Drunk Driving",
                    "Driving Without License", "Expired Registration",
                    "No Insurance", "Illegal Parking", "Running Red Light",
                    "Using Phone While Driving", "Wrong Way Driving", "Hit and Run"
            );
        }
    }

    private void filterPoliceCases() {
        if (policeTable == null || statusFilterCombo == null) return;

        String filter = statusFilterCombo.getValue();
        String search = searchCaseField != null ? searchCaseField.getText().toLowerCase() : "";

        ObservableList<PoliceCaseDisplay> filtered = FXCollections.observableArrayList();

        for (PoliceCaseDisplay pc : policeCases) {
            boolean matchesFilter = filter.equals("ALL") || pc.getStatus().equals(filter);
            boolean matchesSearch = search.isEmpty() ||
                    pc.getCaseNumber().toLowerCase().contains(search) ||
                    pc.getVehicleReg().toLowerCase().contains(search) ||
                    pc.getViolationType().toLowerCase().contains(search);

            if (matchesFilter && matchesSearch) {
                filtered.add(pc);
            }
        }

        policeTable.setItems(filtered);
    }

    private void loadPoliceCasesFromDatabase() {
        String sql = "SELECT * FROM police_cases ORDER BY opened_date DESC";
        policeCases.clear();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                PoliceCaseDisplay pc = new PoliceCaseDisplay(
                        rs.getInt("case_id"),
                        rs.getString("case_number"),
                        rs.getString("vehicle_reg"),
                        rs.getString("violation_type"),
                        rs.getString("description"),
                        rs.getString("officer_name"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status"),
                        rs.getDate("opened_date") != null ? rs.getDate("opened_date").toLocalDate().toString() : "",
                        rs.getString("remarks")
                );
                policeCases.add(pc);
            }

            if (policeTable != null) policeTable.setItems(policeCases);
            updatePoliceStatistics();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updatePoliceStatistics() {
        int open = 0, pending = 0, investigating = 0, closed = 0, resolved = 0;

        for (PoliceCaseDisplay pc : policeCases) {
            switch(pc.getStatus()) {
                case "OPEN": open++; break;
                case "PENDING": pending++; break;
                case "UNDER_INVESTIGATION": investigating++; break;
                case "CLOSED": closed++; break;
                case "RESOLVED": resolved++; break;
            }
        }

        if (openCasesLabel != null) openCasesLabel.setText(String.valueOf(open));
        if (pendingCasesLabel != null) pendingCasesLabel.setText(String.valueOf(pending));
        if (underInvestigationLabel != null) underInvestigationLabel.setText(String.valueOf(investigating));
        if (closedCasesLabel != null) closedCasesLabel.setText(String.valueOf(closed));
        if (resolvedCasesLabel != null) resolvedCasesLabel.setText(String.valueOf(resolved));
        if (totalCasesLabel != null) totalCasesLabel.setText(String.valueOf(policeCases.size()));

        if (openCasesLabelSide != null) openCasesLabelSide.setText(String.valueOf(open));
        if (pendingCasesLabelSide != null) pendingCasesLabelSide.setText(String.valueOf(pending));
        if (investigatingCasesLabelSide != null) investigatingCasesLabelSide.setText(String.valueOf(investigating));
        if (closedCasesLabelSide != null) closedCasesLabelSide.setText(String.valueOf(closed + resolved));

        if (activeCasesLabel != null) activeCasesLabel.setText(String.valueOf(open + pending + investigating));
        if (totalViolationsLabel != null) totalViolationsLabel.setText(String.valueOf(policeCases.size()));
    }

    @FXML
    private void handleFileViolation() {
        try {
            String vehicle = policeVehicleCombo.getValue();
            String violationType = violationTypeCombo.getValue();
            String fineAmount = fineAmountField.getText().trim();
            String officerName = officerNameField.getText().trim();
            String description = violationDescArea.getText().trim();

            if (vehicle == null || vehicle.isEmpty()) {
                showAlert("Error", "Please select a vehicle!");
                return;
            }
            if (violationType == null || violationType.isEmpty()) {
                showAlert("Error", "Please select a violation type!");
                return;
            }
            if (fineAmount.isEmpty()) {
                showAlert("Error", "Please enter the fine amount!");
                return;
            }
            if (officerName.isEmpty()) {
                showAlert("Error", "Please enter the officer name!");
                return;
            }

            String regNumber = vehicle.split(" - ")[0];
            String caseNumber = "CASE-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                    "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

            String sql = """
                INSERT INTO police_cases (case_number, vehicle_reg, violation_type, description,
                officer_name, fine_amount, status)
                VALUES (?, ?, ?, ?, ?, ?, 'OPEN')
                """;

            try (Connection conn = getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, caseNumber);
                pstmt.setString(2, regNumber);
                pstmt.setString(3, violationType);
                pstmt.setString(4, description);
                pstmt.setString(5, officerName);
                pstmt.setDouble(6, Double.parseDouble(fineAmount));

                if (pstmt.executeUpdate() > 0) {
                    showAlert("Success", "Case " + caseNumber + " filed successfully!");
                    loadPoliceCasesFromDatabase();
                    clearPoliceForm();
                } else {
                    showAlert("Error", "Failed to file case!");
                }
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid fine amount (numbers only)!");
        } catch (Exception e) {
            showAlert("Error", "Failed to file violation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleUpdateCaseStatus() {
        if (selectedPoliceCase == null) {
            showAlert("Error", "Please select a case from the table!");
            return;
        }

        String newStatus = updateStatusCombo.getValue();
        String remarks = caseRemarksArea.getText();

        String sql = "UPDATE police_cases SET status = ?, remarks = ?, closed_date = ? WHERE case_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setString(2, remarks);
            if (newStatus.equals("CLOSED") || newStatus.equals("RESOLVED")) {
                pstmt.setDate(3, Date.valueOf(LocalDate.now()));
            } else {
                pstmt.setDate(3, null);
            }
            pstmt.setInt(4, selectedPoliceCase.getCaseId());

            if (pstmt.executeUpdate() > 0) {
                showAlert("Success", "Case status updated to: " + newStatus);
                loadPoliceCasesFromDatabase();
                selectedPoliceCase = null;
                if (selectedCaseLabel != null) selectedCaseLabel.setText("Selected Case: None");
                if (caseRemarksArea != null) caseRemarksArea.clear();
            } else {
                showAlert("Error", "Failed to update case status!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Database error: " + e.getMessage());
        }
    }

    @FXML
    private void handleSelectCase() {
        PoliceCaseDisplay selected = policeTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            selectedPoliceCase = selected;
            if (selectedCaseLabel != null) selectedCaseLabel.setText("Selected Case: " + selected.getCaseNumber());
            if (caseRemarksArea != null) caseRemarksArea.setText(selected.getRemarks() != null ? selected.getRemarks() : "");
            if (updateStatusCombo != null) updateStatusCombo.setValue(selected.getStatus());
        }
    }

    private void clearPoliceForm() {
        if (policeVehicleCombo != null) policeVehicleCombo.setValue(null);
        if (violationTypeCombo != null) violationTypeCombo.setValue(null);
        if (fineAmountField != null) fineAmountField.clear();
        if (officerNameField != null) officerNameField.clear();
        if (violationDescArea != null) violationDescArea.clear();
    }

    @FXML
    private void handleRegisterVehicle() {
        try {
            String reg = regField.getText().trim();
            String make = makeField.getText().trim();
            String model = modelField.getText().trim();
            String year = yearField.getText().trim();
            String owner = ownerField.getText().trim();
            String phone = phoneField != null ? phoneField.getText().trim() : "";
            String email = emailField != null ? emailField.getText().trim() : "";

            if (reg.isEmpty() || make.isEmpty() || model.isEmpty() || year.isEmpty() || owner.isEmpty()) {
                showAlert("Error", "Please fill all required fields!");
                return;
            }

            int yearInt;
            try {
                yearInt = Integer.parseInt(year);
            } catch (NumberFormatException e) {
                showAlert("Error", "Please enter a valid year!");
                return;
            }

            boolean success = vehicleDAO.saveFullVehicle(reg.toUpperCase(), make, model, yearInt, owner, phone, email);

            if (success) {
                showAlert("Success", "Vehicle registered successfully!");
                loadAllData();
                clearWorkshopFields();
            } else {
                showAlert("Error", "Failed to register vehicle!");
            }
        } catch (Exception e) {
            showAlert("Error", "An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSubmitQuery() {
        try {
            String vehicle = vehicleComboBox.getValue();
            String query = queryTextArea.getText().trim();

            if (vehicle == null || vehicle.isEmpty()) {
                showAlert("Error", "Please select a vehicle!");
                return;
            }
            if (query.isEmpty()) {
                showAlert("Error", "Please enter your query!");
                return;
            }

            CustomerQueryDisplay newQuery = new CustomerQueryDisplay(
                    nextQueryId++, vehicle, LocalDate.now().toString(), query, "Pending response"
            );

            customerQueries.add(0, newQuery);
            customerTable.setItems(customerQueries);
            customerTable.refresh();

            queryTextArea.clear();
            vehicleComboBox.setValue(null);

            showAlert("Success", "Your query has been submitted! Query ID: " + newQuery.getQueryId());
        } catch (Exception e) {
            showAlert("Error", "Failed to submit query: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddInsurance() {
        try {
            String vehicle = insuranceVehicleCombo.getValue();
            String company = insuranceCompanyCombo.getValue();
            String policyNumber = policyNumberField.getText().trim();
            LocalDate expiryDate = expiryDatePicker.getValue();

            if (vehicle == null || vehicle.isEmpty()) {
                showAlert("Error", "Please select a vehicle!");
                return;
            }
            if (company == null || company.isEmpty()) {
                showAlert("Error", "Please select an insurance company!");
                return;
            }
            if (policyNumber.isEmpty()) {
                showAlert("Error", "Please enter the policy number!");
                return;
            }
            if (expiryDate == null) {
                showAlert("Error", "Please select the expiry date!");
                return;
            }

            InsuranceRecordDisplay insurance = new InsuranceRecordDisplay(
                    nextInsuranceId++, vehicle, company, policyNumber, expiryDate.toString(),
                    expiryDate.isAfter(LocalDate.now()) ? "Active" : "Expired"
            );

            insuranceRecords.add(0, insurance);
            insuranceTable.setItems(insuranceRecords);
            insuranceTable.refresh();

            insuranceVehicleCombo.setValue(null);
            insuranceCompanyCombo.setValue(null);
            policyNumberField.clear();
            expiryDatePicker.setValue(null);

            showAlert("Success", "Insurance added successfully! Policy: " + policyNumber);
        } catch (Exception e) {
            showAlert("Error", "Failed to add insurance: " + e.getMessage());
        }
    }

    @FXML
    private void handleCreateUser() {
        try {
            String username = adminUsernameField.getText().trim();
            String password = adminPasswordField.getText().trim();
            String role = adminRoleCombo.getValue();

            if (username.isEmpty()) {
                showAlert("Error", "Please enter a username!");
                return;
            }
            if (password.isEmpty()) {
                showAlert("Error", "Please enter a password!");
                return;
            }
            if (role == null || role.isEmpty()) {
                showAlert("Error", "Please select a role!");
                return;
            }

            AuthUser newUser = new AuthUser(username, password, role);

            if (userDAO.registerUser(newUser)) {
                showAlert("Success", "User created successfully! Username: " + username);
                adminUsernameField.clear();
                adminPasswordField.clear();
                loadAllData();
            } else {
                showAlert("Error", "Username already exists or registration failed!");
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to create user: " + e.getMessage());
        }
    }

    private void setupTableColumns() {
        if (colReg != null) {
            colReg.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRegistrationNumber()));
            colMake.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getMake()));
            colModel.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getModel()));
            colYear.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getYear()));
            colOwner.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getOwnerName()));
            colPhone.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getPhone()));
            colEmail.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getEmail()));
        }

        if (colViolationId != null) {
            colViolationId.setCellValueFactory(new PropertyValueFactory<>("caseId"));
            colCaseNumber.setCellValueFactory(new PropertyValueFactory<>("caseNumber"));
            colViolationVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
            colViolationType.setCellValueFactory(new PropertyValueFactory<>("violationType"));
            colFineAmount.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
            colViolationStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
            colOfficerName.setCellValueFactory(new PropertyValueFactory<>("officerName"));

            colViolationStatus.setCellFactory(column -> new TableCell<PoliceCaseDisplay, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        switch(item) {
                            case "OPEN": setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;"); break;
                            case "PENDING": setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;"); break;
                            case "UNDER_INVESTIGATION": setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;"); break;
                            default: setStyle("");
                        }
                    }
                }
            });

            if (policeTable != null) {
                policeTable.setOnMouseClicked(event -> handleSelectCase());
            }
        }

        if (colInsuranceId != null) {
            colInsuranceId.setCellValueFactory(new PropertyValueFactory<>("id"));
            colInsuranceVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicle"));
            colInsuranceCompany.setCellValueFactory(new PropertyValueFactory<>("company"));
            colPolicyNumber.setCellValueFactory(new PropertyValueFactory<>("policyNumber"));
            colExpiryDate.setCellValueFactory(new PropertyValueFactory<>("expiryDateStr"));
            colInsuranceStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        }

        if (colUserId != null) {
            colUserId.setCellValueFactory(new PropertyValueFactory<>("userId"));
            colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
            colUserRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        }
    }

    private void setupComboBoxes() {
        if (insuranceCompanyCombo != null) {
            insuranceCompanyCombo.getItems().addAll(
                    "Allianz Insurance", "Sanlam", "Momentum", "Old Mutual", "Discovery", "OUTsurance"
            );
        }

        if (adminRoleCombo != null) {
            adminRoleCombo.getItems().addAll("Admin", "Police", "Customer", "Workshop");
            adminRoleCombo.setValue("Customer");
        }
    }

    private void loadAllData() {
        try {
            List<Vehicle> vehicleList = vehicleDAO.findAll();
            vehicles.setAll(vehicleList);
            if (workshopTable != null) workshopTable.setItems(vehicles);

            int vehicleCount = vehicleList.size();
            int customerCount = 3;

            if (totalVehiclesLabel != null) totalVehiclesLabel.setText(String.valueOf(vehicleCount));
            if (totalCustomersLabel != null) totalCustomersLabel.setText(String.valueOf(customerCount));
            if (recordCountLabel != null) recordCountLabel.setText("Vehicles: " + vehicleCount + " | Customers: " + customerCount);

            if (vehicleComboBox != null) vehicleComboBox.getItems().clear();
            if (policeVehicleCombo != null) policeVehicleCombo.getItems().clear();
            if (insuranceVehicleCombo != null) insuranceVehicleCombo.getItems().clear();

            for (Vehicle v : vehicleList) {
                String display = v.getRegistrationNumber() + " - " + v.getMake() + " " + v.getModel();
                if (vehicleComboBox != null) vehicleComboBox.getItems().add(display);
                if (policeVehicleCombo != null) policeVehicleCombo.getItems().add(display);
                if (insuranceVehicleCombo != null) insuranceVehicleCombo.getItems().add(display);
            }

            if (customerTable != null) customerTable.setItems(customerQueries);
            if (insuranceTable != null) insuranceTable.setItems(insuranceRecords);

            if (currentUserRole != null && currentUserRole.equalsIgnoreCase("Police")) {
                loadPoliceCasesFromDatabase();
            }

            updatePieChart(vehicleCount, customerCount, policeCases.size());

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load data: " + e.getMessage());
        }
    }

    private void updatePieChart(int vehicles, int customers, int violations) {
        if (dashboardPieChart != null) {
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                    new PieChart.Data("Vehicles (" + vehicles + ")", Math.max(vehicles, 1)),
                    new PieChart.Data("Customers (" + customers + ")", Math.max(customers, 1)),
                    new PieChart.Data("Cases (" + violations + ")", Math.max(violations, 1))
            );
            dashboardPieChart.setData(pieChartData);
            dashboardPieChart.setTitle("System Overview");
        }
    }

    private void loadSampleData() {
        if (customerQueries.isEmpty()) {
            // Data will be loaded by loadDataIntoCustomerTable
        }
        if (insuranceRecords.isEmpty()) {
            // Data will be loaded by loadDataIntoInsuranceTable
        }
        if (customerTable != null) customerTable.refresh();
        if (insuranceTable != null) insuranceTable.refresh();
    }

    private void setupPagination() {
        if (pagination != null) {
            pagination.setPageCount(5);
            pagination.setPageFactory(pageIndex -> {
                VBox box = new VBox(10);
                box.setPadding(new Insets(15));
                box.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10;");

                ScrollPane scrollPane = new ScrollPane();
                scrollPane.setFitToWidth(true);
                scrollPane.setPrefViewportHeight(350);

                VBox contentBox = new VBox(8);
                contentBox.setPadding(new Insets(10));

                for (int i = 1; i <= 25; i++) {
                    HBox recordBox = new HBox(15);
                    recordBox.setStyle("-fx-padding: 8; -fx-border-color: #dee2e6; -fx-background-color: white;");
                    Label text = new Label("Record " + (i + (pageIndex * 25)) + " - Sample Vehicle Data");
                    recordBox.getChildren().add(text);
                    contentBox.getChildren().add(recordBox);
                }

                scrollPane.setContent(contentBox);
                box.getChildren().add(scrollPane);
                return box;
            });
        }
    }

    private void setupPieChart() {
        if (dashboardPieChart != null) {
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                    new PieChart.Data("Vehicles", 4),
                    new PieChart.Data("Customers", 3),
                    new PieChart.Data("Cases", 0)
            );
            dashboardPieChart.setData(pieChartData);
            dashboardPieChart.setTitle("System Overview");
        }
    }

    private void startBackgroundProgress() {
        Thread progressThread = new Thread(() -> {
            double progress = 0.0;
            while (true) {
                final double currentProgress = progress;
                javafx.application.Platform.runLater(() -> {
                    if (systemProgressBar != null) systemProgressBar.setProgress(currentProgress);
                    if (loadPercentageLabel != null) loadPercentageLabel.setText(String.format("%.0f%%", currentProgress * 100));
                });
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    break;
                }
                progress += 0.02;
                if (progress > 1.0) progress = 0.0;
            }
        });
        progressThread.setDaemon(true);
        progressThread.start();
    }

    private void simulateDatabaseConnection() {
        if (dbProgressIndicator != null) dbProgressIndicator.setProgress(-1.0);
        if (dbStatusLabel != null) dbStatusLabel.setText("Connecting...");

        new Thread(() -> {
            try {
                Thread.sleep(1500);
                javafx.application.Platform.runLater(() -> {
                    if (dbProgressIndicator != null) dbProgressIndicator.setProgress(1.0);
                    if (dbStatusLabel != null) {
                        dbStatusLabel.setText("Connected!");
                        dbStatusLabel.setStyle("-fx-text-fill: #2ecc71;");
                    }
                    if (systemInfoLabel != null) systemInfoLabel.setText("PostgreSQL Active");
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void handleRefresh() {
        loadAllData();
        loadDataIntoPoliceTable();
        loadDataIntoInsuranceTable();
        loadDataIntoCustomerTable();
        if (customerTable != null) customerTable.refresh();
        if (insuranceTable != null) insuranceTable.refresh();
        if (workshopTable != null) workshopTable.refresh();
        if (currentUserRole != null && currentUserRole.equalsIgnoreCase("Police")) {
            loadPoliceCasesFromDatabase();
        }
        showAlert("Success", "All data refreshed successfully!");
    }

    @FXML
    private void handleGenerateReport() {
        StringBuilder report = new StringBuilder();
        report.append("VEHICLE IDENTIFICATION SYSTEM REPORT\n\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("Total Vehicles: ").append(totalVehiclesLabel.getText()).append("\n");
        report.append("Total Customers: ").append(totalCustomersLabel.getText()).append("\n");
        report.append("Active Cases: ").append(activeCasesLabel.getText()).append("\n");

        showAlert("Report Generated", report.toString());
    }

    @FXML
    private void handleAbout() {
        showAlert("About", "Vehicle Identification System v2.0\nDeveloped for Final Year Project");
    }

    @FXML
    private void handleExit() {
        Stage stage = (Stage) logoutButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleLogout() {
        try {
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/groupassignment/vehicle_identification_system/login.fxml"));
            stage.setScene(new Scene(loader.load(), 450, 450));
            stage.setTitle("Login");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to logout");
        }
    }

    private void clearWorkshopFields() {
        if (regField != null) regField.clear();
        if (makeField != null) makeField.clear();
        if (modelField != null) modelField.clear();
        if (yearField != null) yearField.clear();
        if (ownerField != null) ownerField.clear();
        if (phoneField != null) phoneField.clear();
        if (emailField != null) emailField.clear();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

// ==================== DISPLAY CLASSES ====================

class CustomerQueryDisplay {
    private int queryId;
    private String vehicleReg;
    private String queryDateStr;
    private String queryText;
    private String responseText;

    public CustomerQueryDisplay(int queryId, String vehicleReg, String queryDateStr, String queryText, String responseText) {
        this.queryId = queryId;
        this.vehicleReg = vehicleReg;
        this.queryDateStr = queryDateStr;
        this.queryText = queryText;
        this.responseText = responseText;
    }

    public int getQueryId() { return queryId; }
    public String getVehicleReg() { return vehicleReg; }
    public String getQueryDateStr() { return queryDateStr; }
    public String getQueryText() { return queryText; }
    public String getResponseText() { return responseText; }
}

class PoliceCaseDisplay {
    private int caseId;
    private String caseNumber;
    private String vehicleReg;
    private String violationType;
    private String description;
    private String officerName;
    private double fineAmount;
    private String status;
    private String openedDate;
    private String remarks;

    public PoliceCaseDisplay(int caseId, String caseNumber, String vehicleReg, String violationType,
                             String description, String officerName, double fineAmount,
                             String status, String openedDate, String remarks) {
        this.caseId = caseId;
        this.caseNumber = caseNumber;
        this.vehicleReg = vehicleReg;
        this.violationType = violationType;
        this.description = description;
        this.officerName = officerName;
        this.fineAmount = fineAmount;
        this.status = status;
        this.openedDate = openedDate;
        this.remarks = remarks;
    }

    public int getCaseId() { return caseId; }
    public String getCaseNumber() { return caseNumber; }
    public String getVehicleReg() { return vehicleReg; }
    public String getViolationType() { return violationType; }
    public String getDescription() { return description; }
    public String getOfficerName() { return officerName; }
    public double getFineAmount() { return fineAmount; }
    public String getStatus() { return status; }
    public String getOpenedDate() { return openedDate; }
    public String getRemarks() { return remarks; }
}

class InsuranceRecordDisplay {
    private int id;
    private String vehicle;
    private String company;
    private String policyNumber;
    private String expiryDateStr;
    private String status;

    public InsuranceRecordDisplay(int id, String vehicle, String company, String policyNumber, String expiryDateStr, String status) {
        this.id = id;
        this.vehicle = vehicle;
        this.company = company;
        this.policyNumber = policyNumber;
        this.expiryDateStr = expiryDateStr;
        this.status = status;
    }

    public int getId() { return id; }
    public String getVehicle() { return vehicle; }
    public String getCompany() { return company; }
    public String getPolicyNumber() { return policyNumber; }
    public String getExpiryDateStr() { return expiryDateStr; }
    public String getStatus() { return status; }
}