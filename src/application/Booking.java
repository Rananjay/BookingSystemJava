package application;

public class Booking {

    private int bookingId;
    private String customerId;
    private String customerName;
    private long phoneNumber;
    private String vehicleRegistration;
    private String vehicleModel;
    private String serviceType;
    private String appointmentDate;
    private String appointmentTime;

    public Booking(String customerId, String customerName, long phoneNumber,
                   String vehicleRegistration, String vehicleModel,
                   String serviceType, String appointmentDate, String appointmentTime) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.vehicleRegistration = vehicleRegistration;
        this.vehicleModel = vehicleModel;
        this.serviceType = serviceType;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public long getPhoneNumber() { return phoneNumber; }
    public String getVehicleRegistration() { return vehicleRegistration; }
    public String getVehicleModel() { return vehicleModel; }
    public String getServiceType() { return serviceType; }
    public String getAppointmentDate() { return appointmentDate; }
    public String getAppointmentTime() { return appointmentTime; }
}