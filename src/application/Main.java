package application;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class Main extends Application {

    private TextField customerIdField = new TextField();
    private TextField customerNameField = new TextField();
    private TextField phoneField = new TextField();
    private TextField vehicleRegField = new TextField();
    private ComboBox<String> makeBox = new ComboBox<>();
    private ComboBox<String> modelBox = new ComboBox<>();
    private ToggleGroup serviceGroup = new ToggleGroup();
    private DatePicker datePicker = new DatePicker();
    private ComboBox<String> timeBox = new ComboBox<>();

    private TableView<Booking> table = new TableView<>();
    private Label statusLabel = new Label("Ready.");
    private ObservableList<Booking> bookings = FXCollections.observableArrayList();

    private Map<String, String[]> carModels = new LinkedHashMap<>();

    @Override
    public void start(Stage stage) {

        carModels.put("Toyota", new String[]{"Corolla", "Camry", "RAV4", "Civic Hybrid"});
        carModels.put("Honda", new String[]{"Civic", "Accord", "CR-V", "Pilot"});
        carModels.put("Ford", new String[]{"F-150", "Escape", "Explorer", "Mustang"});
        carModels.put("Hyundai", new String[]{"Elantra", "Tucson", "Santa Fe", "Kona"});
        carModels.put("Nissan", new String[]{"Sentra", "Altima", "Rogue", "Kicks"});
        carModels.put("BMW", new String[]{"3 Series", "5 Series", "X3", "X5"});
        makeBox.getItems().addAll(carModels.keySet());
        makeBox.setPromptText("Select make");
        modelBox.setPromptText("Select model");
        makeBox.setOnAction(e -> {
            String make = makeBox.getValue();
            modelBox.getItems().clear();
            if (make != null) {
                modelBox.getItems().addAll(carModels.get(make));
            }
        });

        timeBox.getItems().addAll("09:00", "10:00", "11:00", "13:00", "14:00", "15:00", "16:00");
        timeBox.setPromptText("Select time");

        datePicker.setEditable(false);
        datePicker.setDayCellFactory(p -> new DateCell() {
            @Override
            public void updateItem(LocalDate d, boolean empty) {
                super.updateItem(d, empty);
                if (!empty && d != null
                    && (d.isBefore(LocalDate.now()) || d.getDayOfWeek() == DayOfWeek.SUNDAY)) {
                    setDisable(true);
                    setStyle("-fx-background-color: #eeeeee;");
                }
            }
        });

        phoneField.setPromptText("10 digits, e.g. 4165551234");
        vehicleRegField.setPromptText("e.g. ABCD123");
        customerIdField.setPromptText("e.g. C1001");

        // ---- Logo ----
        Circle circle = new Circle(28, Color.web("#1565C0"));
        Text logoText = new Text("VS");
        logoText.setFill(Color.WHITE);
        logoText.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        StackPane logo = new StackPane(circle, logoText);

        Label title = new Label("Vehicle Service Booking System");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        HBox header = new HBox(15, logo, title);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox top = new VBox(8, header, statusLabel);
        top.setPadding(new Insets(10, 15, 5, 15));

        // ---- Radio buttons ----
        HBox serviceBoxRadio = new HBox(15);
        String[] services = {"Oil Change", "Tire Service", "Brake Inspection", "General Maintenance"};
        for (String s : services) {
            RadioButton rb = new RadioButton(s);
            rb.setToggleGroup(serviceGroup);
            serviceBoxRadio.getChildren().add(rb);
        }

        // ---- Form ----
        GridPane form = new GridPane();
        form.setPadding(new Insets(15));
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Customer ID:"), 0, 0);
        form.add(customerIdField, 1, 0);
        form.add(new Label("Customer Name:"), 0, 1);
        form.add(customerNameField, 1, 1);
        form.add(new Label("Phone Number:"), 0, 2);
        form.add(phoneField, 1, 2);
        form.add(new Label("Registration (RC) No:"), 0, 3);
        form.add(vehicleRegField, 1, 3);
        form.add(new Label("Vehicle Make:"), 0, 4);
        form.add(makeBox, 1, 4);
        form.add(new Label("Vehicle Model:"), 0, 5);
        form.add(modelBox, 1, 5);
        form.add(new Label("Service Type:"), 0, 6);
        form.add(serviceBoxRadio, 1, 6);
        form.add(new Label("Appointment Date:"), 0, 7);
        form.add(datePicker, 1, 7);
        form.add(new Label("Appointment Time:"), 0, 8);
        form.add(timeBox, 1, 8);

        Button bookBtn = new Button("Book Service");
        Button viewBtn = new Button("View Bookings");
        Button clearBtn = new Button("Clear");
        form.add(new HBox(10, bookBtn, viewBtn, clearBtn), 1, 9);

        // ---- Table ----
        addColumn("ID", "bookingId", 50);
        addColumn("Cust ID", "customerId", 80);
        addColumn("Customer", "customerName", 120);
        addColumn("Phone", "phoneNumber", 100);
        addColumn("Reg (RC)", "vehicleRegistration", 90);
        addColumn("Vehicle", "vehicleModel", 130);
        addColumn("Service", "serviceType", 130);
        addColumn("Date", "appointmentDate", 90);
        addColumn("Time", "appointmentTime", 60);
        table.setItems(bookings);
        table.setPrefHeight(220);

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(form);
        root.setBottom(table);

        bookBtn.setOnAction(e -> handleBook());
        viewBtn.setOnAction(e -> viewBookings());
        clearBtn.setOnAction(e -> clearForm());

        stage.setTitle("Vehicle Service Booking System");
        stage.setScene(new Scene(root, 900, 760));
        stage.show();
    }

    private void addColumn(String title, String property, int width) {
        TableColumn<Booking, Object> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        col.setPrefWidth(width);
        table.getColumns().add(col);
    }

    private String normalizeReg(String text) {
        return text.trim().toUpperCase().replace(" ", "").replace("-", "");
    }

    private String validate() {
        String id = customerIdField.getText().trim();
        String name = customerNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String reg = normalizeReg(vehicleRegField.getText());

        if (id.isEmpty() || name.isEmpty() || phone.isEmpty() || reg.isEmpty()) {
            return "Please fill in all required fields.";
        }
        if (!id.matches("[A-Za-z0-9]{3,20}")) {
            return "Customer ID must be 3-20 letters/digits (no spaces).";
        }
        if (!name.matches("[A-Za-z][A-Za-z .'-]{1,49}")) {
            return "Name must be 2-50 letters (no digits).";
        }
        if (!phone.matches("[2-9]\\d{9}")) {
            return "Phone must be exactly 10 digits and not start with 0 or 1.";
        }
        if (!reg.matches("[A-Z0-9]{2,8}")) {
            return "Registration (RC) must be 2-8 letters/digits only.";
        }
        if (makeBox.getValue() == null || modelBox.getValue() == null) {
            return "Please select the vehicle make and model.";
        }
        if (serviceGroup.getSelectedToggle() == null) {
            return "Please select a service type.";
        }
        LocalDate date = datePicker.getValue();
        if (date == null) {
            return "Please select an appointment date.";
        }
        if (date.isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past.";
        }
        if (date.isAfter(LocalDate.now().plusDays(90))) {
            return "Bookings are only accepted up to 90 days ahead.";
        }
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return "The service centre is closed on Sundays.";
        }
        if (timeBox.getValue() == null) {
            return "Please select an appointment time.";
        }
        if (date.equals(LocalDate.now())
            && !LocalTime.parse(timeBox.getValue()).isAfter(LocalTime.now())) {
            return "That time has already passed today. Choose a later time.";
        }
        return null;
    }

    private void handleBook() {
        String error = validate();
        if (error != null) {
            statusLabel.setText(error);
            statusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            return;
        }

        RadioButton selected = (RadioButton) serviceGroup.getSelectedToggle();

        Booking booking = new Booking(
            customerIdField.getText().trim(),
            customerNameField.getText().trim(),
            Long.parseLong(phoneField.getText().trim()),
            normalizeReg(vehicleRegField.getText()),
            makeBox.getValue() + " " + modelBox.getValue(),
            selected.getText(),
            datePicker.getValue().toString(),
            timeBox.getValue());

        statusLabel.setText("Saving booking...");
        statusLabel.setStyle("-fx-text-fill: black;");

        Thread worker = new Thread(new BookingTask(booking, statusLabel, () -> clearForm()));
        worker.start();
    }

    private void clearForm() {
        customerIdField.clear();
        customerNameField.clear();
        phoneField.clear();
        vehicleRegField.clear();
        makeBox.setValue(null);
        modelBox.getItems().clear();
        modelBox.setValue(null);
        serviceGroup.selectToggle(null);
        datePicker.setValue(null);
        timeBox.setValue(null);
    }

    private void viewBookings() {
        statusLabel.setText("Loading bookings...");
        statusLabel.setStyle("-fx-text-fill: black;");

        Thread worker = new Thread(() -> {
            String sql = "SELECT booking_id, customer_id, customer_name, phone_number, "
                       + "vehicle_registration, vehicle_model, service_type, "
                       + "appointment_date, appointment_time "
                       + "FROM service_booking ORDER BY appointment_date, appointment_time";

            ObservableList<Booking> loaded = FXCollections.observableArrayList();

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Booking b = new Booking(
                        rs.getString("customer_id"),
                        rs.getString("customer_name"),
                        rs.getLong("phone_number"),
                        rs.getString("vehicle_registration"),
                        rs.getString("vehicle_model"),
                        rs.getString("service_type"),
                        rs.getDate("appointment_date").toString(),
                        rs.getString("appointment_time"));
                    b.setBookingId(rs.getInt("booking_id"));
                    loaded.add(b);
                }

                Platform.runLater(() -> {
                    bookings.setAll(loaded);
                    statusLabel.setText(loaded.size() + " booking(s) loaded.");
                    statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                });

            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Database error: " + ex.getMessage());
                    statusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                });
            }
        });

        worker.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}