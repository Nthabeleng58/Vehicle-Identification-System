package groupassignment.vehicle_identification_system.model;

public abstract class User {

    protected int id;
    protected String name;
    protected String address;
    protected String phone;
    protected String email;

    // Constructor
    public User(int id, String name, String address, String phone, String email) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.email = email;
    }

    // Abstract method
    public abstract void displayInfo();

    public String getContactInfo() {
        return "Name: " + name + " | Phone: " + phone + " | Email: " + email;
    }

    // ✅ GETTERS (ALL REQUIRED)
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {   //
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }
}