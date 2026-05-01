package groupassignment.vehicle_identification_system.model;

public class Vehicle {
    private int vehicleId;
    private String registrationNumber;
    private String make;
    private String model;
    private int year;
    private User owner;

    public Vehicle(int vehicleId, String registrationNumber, String make,
                   String model, int year, User owner) {
        this.vehicleId = vehicleId;
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
        this.year = year;
        this.owner = owner;
    }

    public int getVehicleId() { return vehicleId; }
    public String getRegistrationNumber() { return registrationNumber; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public User getOwner() { return owner; }

    // Helper getters for TableView
    public String getOwnerName() { return owner != null ? owner.getName() : ""; }
    public String getPhone() { return owner != null ? owner.getPhone() : ""; }
    public String getEmail() { return owner != null ? owner.getEmail() : ""; }
}