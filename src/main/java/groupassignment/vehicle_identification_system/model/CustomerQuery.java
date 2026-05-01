package groupassignment.vehicle_identification_system.model;

import java.time.LocalDate;

public class CustomerQuery {

    private int queryId;
    private int customerId;
    private int vehicleId;
    private LocalDate queryDate;
    private String queryText;
    private String responseText;

    public CustomerQuery(int queryId, int customerId, int vehicleId,
                         LocalDate queryDate, String queryText, String responseText) {
        this.queryId = queryId;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.queryDate = queryDate;
        this.queryText = queryText;
        this.responseText = responseText;
    }

    public int getQueryId() { return queryId; }
    public int getCustomerId() { return customerId; }
    public int getVehicleId() { return vehicleId; }
    public LocalDate getQueryDate() { return queryDate; }
    public String getQueryText() { return queryText; }
    public String getResponseText() { return responseText; }
}