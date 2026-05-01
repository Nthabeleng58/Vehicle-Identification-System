package groupassignment.vehicle_identification_system.model;

import java.time.LocalDate;

public class ServiceRecord {

    private int serviceId;
    private int vehicleId;
    private LocalDate serviceDate;
    private String serviceType;
    private String description;
    private double cost;

    public ServiceRecord(int serviceId, int vehicleId, LocalDate serviceDate,
                         String serviceType, String description, double cost) {
        this.serviceId = serviceId;
        this.vehicleId = vehicleId;
        this.serviceDate = serviceDate;
        this.serviceType = serviceType;
        this.description = description;
        this.cost = cost;
    }

    public int getServiceId() { return serviceId; }
    public int getVehicleId() { return vehicleId; }
    public LocalDate getServiceDate() { return serviceDate; }
    public String getServiceType() { return serviceType; }
    public String getDescription() { return description; }
    public double getCost() { return cost; }
}