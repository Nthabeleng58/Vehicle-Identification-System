package groupassignment.vehicle_identification_system.controller;

import groupassignment.vehicle_identification_system.dao.VehicleDAO;
import groupassignment.vehicle_identification_system.model.Vehicle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class VehicleController {

    @FXML
    private TableView<Vehicle> vehicleTable;

    @FXML
    private TableColumn<Vehicle, Integer> idColumn;
    @FXML
    private TableColumn<Vehicle, String> registrationColumn;
    @FXML
    private TableColumn<Vehicle, String> makeColumn;
    @FXML
    private TableColumn<Vehicle, String> modelColumn;
    @FXML
    private TableColumn<Vehicle, Integer> yearColumn;

    private final VehicleDAO dao = new VehicleDAO();

    @FXML
    public void initialize() {
        // Setup Table Columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        registrationColumn.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        makeColumn.setCellValueFactory(new PropertyValueFactory<>("make"));
        modelColumn.setCellValueFactory(new PropertyValueFactory<>("model"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("year"));

        // Load data from DAO
        ObservableList<Vehicle> vehicles = FXCollections.observableArrayList(dao.findAll());

        vehicleTable.setItems(vehicles);

        System.out.println("✅ Vehicle Table loaded with " + vehicles.size() + " records.");
    }
}