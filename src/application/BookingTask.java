package application;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.application.Platform;
import javafx.scene.control.Label;

public class BookingTask implements Runnable {

    private static final int BAYS_PER_SLOT = 2;

    private final Booking booking;
    private final Label statusLabel;
    private final Runnable onSuccess;

    public BookingTask(Booking booking, Label statusLabel, Runnable onSuccess) {
        this.booking = booking;
        this.statusLabel = statusLabel;
        this.onSuccess = onSuccess;
    }

    @Override
    public void run() {
        String slotSql = "SELECT COUNT(*) FROM service_booking "
                       + "WHERE appointment_date = ? AND appointment_time = ?";
        String dupSql = "SELECT COUNT(*) FROM service_booking "
                      + "WHERE vehicle_registration = ? AND appointment_date = ?";
        String insertSql = "INSERT INTO service_booking "
                + "(customer_id, customer_name, phone_number, vehicle_registration, "
                + " vehicle_model, service_type, appointment_date, appointment_time) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            if (count(conn, slotSql, booking.getAppointmentDate(),
                      booking.getAppointmentTime()) >= BAYS_PER_SLOT) {
                showMessage("That time slot is full. Please choose another time.", false);
                return;
            }

            if (count(conn, dupSql, booking.getVehicleRegistration(),
                      booking.getAppointmentDate()) > 0) {
                showMessage("This vehicle already has a booking on that date.", false);
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, booking.getCustomerId());
                ps.setString(2, booking.getCustomerName());
                ps.setLong(3, booking.getPhoneNumber());
                ps.setString(4, booking.getVehicleRegistration());
                ps.setString(5, booking.getVehicleModel());
                ps.setString(6, booking.getServiceType());
                ps.setDate(7, java.sql.Date.valueOf(booking.getAppointmentDate()));
                ps.setString(8, booking.getAppointmentTime());
                ps.executeUpdate();
            }

            showMessage("Booking confirmed for " + booking.getAppointmentDate()
                        + " at " + booking.getAppointmentTime() + ".", true);
            Platform.runLater(onSuccess);

        } catch (SQLException ex) {
            showMessage("Database error: " + ex.getMessage(), false);
        } catch (Exception ex) {
            showMessage("Unexpected error: " + ex.getMessage(), false);
        }
    }

    private int count(Connection conn, String sql, String p1, String p2) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p1);
            ps.setString(2, p2);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void showMessage(String text, boolean success) {
        Platform.runLater(() -> {
            statusLabel.setText(text);
            statusLabel.setStyle(success
                ? "-fx-text-fill: green; -fx-font-weight: bold;"
                : "-fx-text-fill: red; -fx-font-weight: bold;");
        });
    }
}