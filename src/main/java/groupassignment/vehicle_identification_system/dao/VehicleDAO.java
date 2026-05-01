package groupassignment.vehicle_identification_system.dao;

import groupassignment.vehicle_identification_system.model.User;
import groupassignment.vehicle_identification_system.model.Vehicle;
import groupassignment.vehicle_identification_system.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {

    // LOAD ALL VEHICLES
    public List<Vehicle> findAll() {
        List<Vehicle> vehicles = new ArrayList<>();

        String sql = "SELECT v.vehicle_id, v.registration_number, v.make, v.model, v.year, " +
                "c.name AS owner_name, c.phone, c.email " +
                "FROM vehicle v JOIN customer c ON v.owner_id = c.customer_id";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                User owner = new User(
                        0,
                        rs.getString("owner_name"),
                        "",
                        rs.getString("phone"),
                        rs.getString("email")
                ) {
                    @Override
                    public void displayInfo() {
                        System.out.println("Owner: " + getName());
                    }
                };

                Vehicle vehicle = new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year"),
                        owner
                );

                vehicles.add(vehicle);
            }

            System.out.println("✅ Loaded " + vehicles.size() + " vehicles.");

        } catch (Exception e) {
            System.err.println("❌ Error loading vehicles: " + e.getMessage());
            e.printStackTrace();
        }

        return vehicles;
    }

    // SAVE FULL VEHICLE
    public boolean saveFullVehicle(String reg, String make, String model,
                                   int year, String ownerName, String phone, String email) {

        String insertCustomer = "INSERT INTO customer(name, address, phone, email) VALUES (?, ?, ?, ?) RETURNING customer_id";
        String insertVehicle = "INSERT INTO vehicle(registration_number, make, model, year, owner_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            int ownerId;

            // Insert new Customer
            try (PreparedStatement ps1 = conn.prepareStatement(insertCustomer)) {
                ps1.setString(1, ownerName);
                ps1.setString(2, "");
                ps1.setString(3, phone != null ? phone : "");
                ps1.setString(4, email != null ? email : "");

                ResultSet rs = ps1.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    return false;
                }

                ownerId = rs.getInt("customer_id");
            }

            // Insert Vehicle linked to this customer
            try (PreparedStatement ps2 = conn.prepareStatement(insertVehicle)) {
                ps2.setString(1, reg);
                ps2.setString(2, make != null ? make : "Unknown");
                ps2.setString(3, model != null ? model : "Unknown");
                ps2.setInt(4, year);
                ps2.setInt(5, ownerId);

                ps2.executeUpdate();
            }

            conn.commit();
            System.out.println("✅ Vehicle saved with Phone: " + phone + " | Email: " + email);
            return true;

        } catch (Exception e) {
            System.err.println("❌ Error saving vehicle: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}