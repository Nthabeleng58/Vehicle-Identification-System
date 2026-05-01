package groupassignment.vehicle_identification_system.model;

import java.time.LocalDate;

public class PoliceReport {

    private int reportId;
    private int vehicleId;
    private LocalDate reportDate;
    private String reportType;
    private String description;
    private String officerName;

    public PoliceReport(int reportId, int vehicleId, LocalDate reportDate,
                        String reportType, String description, String officerName) {
        this.reportId = reportId;
        this.vehicleId = vehicleId;
        this.reportDate = reportDate;
        this.reportType = reportType;
        this.description = description;
        this.officerName = officerName;
    }

    public int getReportId() { return reportId; }
    public int getVehicleId() { return vehicleId; }
    public LocalDate getReportDate() { return reportDate; }
    public String getReportType() { return reportType; }
    public String getDescription() { return description; }
    public String getOfficerName() { return officerName; }
}