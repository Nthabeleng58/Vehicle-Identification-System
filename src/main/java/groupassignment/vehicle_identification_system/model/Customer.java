package groupassignment.vehicle_identification_system.model;

public class Customer extends User {

    private String customerType;

    // Constructor without id (for new customers)
    public Customer(String name, String address, String phone, String email, String customerType) {
        super(0, name, address, phone, email);   // id = 0 for new records
        this.customerType = customerType;
    }

    // Constructor with id (for loading from database)
    public Customer(int id, String name, String address, String phone, String email, String customerType) {
        super(id, name, address, phone, email);
        this.customerType = customerType;
    }

    @Override
    public void displayInfo() {
        System.out.println("=== CUSTOMER INFO ===");
        System.out.println(getContactInfo());
        System.out.println("Customer Type: " + customerType);
        System.out.println("Role: Vehicle Owner");
    }

    public String getCustomerType() {
        return customerType;
    }
}