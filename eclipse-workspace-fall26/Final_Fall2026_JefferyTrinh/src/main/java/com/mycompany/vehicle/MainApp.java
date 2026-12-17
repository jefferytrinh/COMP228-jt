// JavaFX interface, form, buttons and TableView
package com.mycompany.vehicle;

import java.time.LocalDate;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application
{
	// Provides database access for booking operations
	private BookingDAO dao = new BookingDAO();

	// Stores customer and vehicle form input
	private TextField txtCustomerId = new TextField();
	private TextField txtCustomerName = new TextField();
	private TextField txtPhone = new TextField();
	private TextField txtRegistration = new TextField();
	private TextField txtModel = new TextField();

	// Stores service, date, and time selections
	private ComboBox<String> cboService = new ComboBox<>();
	private DatePicker dpDate = new DatePicker();
	private ComboBox<String> cboTime = new ComboBox<>();

	// Displays bookings and status messages
	private TableView<ServiceBooking> table = new TableView<>();
	private Label lblStatus = new Label("Ready");

	// Creates the two action buttons
	private Button btnBook = new Button("Book Service");
	private Button btnView = new Button("View Bookings");

	@Override
	public void start(Stage stage)
	{
		// Creates the main window layout and padding
		BorderPane root = new BorderPane();
		root.setPadding(new Insets(15));

		// Creates and styles the application title
		Label title = new Label("Vehicle Service Booking System");
		title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
		root.setTop(title);

		// Creates the grid layout for the booking form
		GridPane form = new GridPane();
		form.setHgap(10);
		form.setVgap(10);
		form.setPadding(new Insets(15));

		// Adds service choices to the service selector
		cboService.getItems().addAll(
				"Oil Change",
				"Tire Service",
				"Brake Inspection",
				"General Maintenance"
				);

		// Adds available appointment times
		cboTime.getItems().addAll(
				"09:00", "10:00", "11:00",
				"12:00", "13:00", "14:00",
				"15:00", "16:00"
				);

		// Adds labels and fields to the form grid
		form.add(new Label("Customer ID:"), 0, 0);
		form.add(txtCustomerId, 1, 0);

		form.add(new Label("Customer Name:"), 0, 1);
		form.add(txtCustomerName, 1, 1);

		form.add(new Label("Phone Number:"), 0, 2);
		form.add(txtPhone, 1, 2);

		form.add(new Label("Vehicle Registration:"), 0, 3);
		form.add(txtRegistration, 1, 3);

		form.add(new Label("Vehicle Make and Model:"), 0, 4);
		form.add(txtModel, 1, 4);

		form.add(new Label("Service Type:"), 0, 5);
		form.add(cboService, 1, 5);

		form.add(new Label("Appointment Date:"), 0, 6);
		form.add(dpDate, 1, 6);

		form.add(new Label("Appointment Time:"), 0, 7);
		form.add(cboTime, 1, 7);

		// Displays both buttons beside each other
		HBox buttons = new HBox(10, btnBook, btnView);
		form.add(buttons, 1, 8);
		root.setLeft(form);

		// Defines the booking table columns
		TableColumn<ServiceBooking, Integer> colId =
				new TableColumn<>("Booking ID");
		colId.setCellValueFactory(data ->
		new ReadOnlyObjectWrapper<>(data.getValue().getBookingId()));

		TableColumn<ServiceBooking, String> colCustomer =
				new TableColumn<>("Customer");
		colCustomer.setCellValueFactory(data ->
		new ReadOnlyObjectWrapper<>(data.getValue().getCustomerName()));

		TableColumn<ServiceBooking, String> colPhone =
				new TableColumn<>("Phone");
		colPhone.setCellValueFactory(data ->
		new ReadOnlyObjectWrapper<>(data.getValue().getPhoneNumber()));

		TableColumn<ServiceBooking, String> colVehicle =
				new TableColumn<>("Vehicle");
		colVehicle.setCellValueFactory(data ->
		new ReadOnlyObjectWrapper<>(data.getValue().getVehicleModel()));

		TableColumn<ServiceBooking, String> colRegistration =
				new TableColumn<>("Registration");
		colRegistration.setCellValueFactory(data ->
		new ReadOnlyObjectWrapper<>(data.getValue().getVehicleRegistration()));

		TableColumn<ServiceBooking, String> colService =
				new TableColumn<>("Service");
		colService.setCellValueFactory(data ->
		new ReadOnlyObjectWrapper<>(data.getValue().getServiceType()));

		TableColumn<ServiceBooking, LocalDate> colDate =
				new TableColumn<>("Date");
		colDate.setCellValueFactory(data ->
		new ReadOnlyObjectWrapper<>(data.getValue().getAppointmentDate()));

		TableColumn<ServiceBooking, String> colTime =
				new TableColumn<>("Time");
		colTime.setCellValueFactory(data ->
		new ReadOnlyObjectWrapper<>(data.getValue().getAppointmentTime()));

		TableColumn<ServiceBooking, String> colCustomerId =
				new TableColumn<>("ID Customer");
		colCustomerId.setCellValueFactory(data ->
		new ReadOnlyObjectWrapper<>(data.getValue().getCustomerId()));

		// Adds all columns to the table
		table.getColumns().add(colId);
		table.getColumns().add(colCustomerId);
		table.getColumns().add(colCustomer);
		table.getColumns().add(colPhone);
		table.getColumns().add(colRegistration);
		table.getColumns().add(colVehicle);
		table.getColumns().add(colService);
		table.getColumns().add(colDate);
		table.getColumns().add(colTime);

		// Uses fixed column widths instead of automatic resizing
		table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

		// Places the table and status label in the main layout
		root.setCenter(table);
		root.setBottom(lblStatus);

		// Connects buttons to their action methods
		btnBook.setOnAction(e -> bookService());
		btnView.setOnAction(e -> viewBookings());

		// Creates and displays the application window
		Scene scene = new Scene(root, 1250, 600);
		stage.setTitle("Vehicle Service Booking System");
		stage.setScene(scene);
		stage.show();
	}

	private boolean validateInput()
	{
		// Checks for missing required text fields
		if(txtCustomerId.getText().trim().isEmpty()
				|| txtCustomerName.getText().trim().isEmpty()
				|| txtPhone.getText().trim().isEmpty()
				|| txtRegistration.getText().trim().isEmpty()
				|| txtModel.getText().trim().isEmpty())
		{
			lblStatus.setText("Please complete all required fields.");
			return false;
		}

		// Checks text fields against maximum lengths
		if(txtCustomerId.getText().trim().length() > 20
				|| txtCustomerName.getText().trim().length() > 100
				|| txtModel.getText().trim().length() > 100)
		{
			lblStatus.setText("One or more fields are too long.");
			return false;
		}

		// Validates the phone number format
		if(!txtPhone.getText().trim().matches("[0-9+() -]{7,20}"))
		{
			lblStatus.setText("Invalid phone number.");
			return false;
		}

		// Validates the vehicle registration format
		if(!txtRegistration.getText().trim().matches("[A-Za-z0-9 -]{2,20}"))
		{
			lblStatus.setText("Invalid vehicle registration.");
			return false;
		}

		// Requires a selected service
		if(cboService.getValue() == null)
		{
			lblStatus.setText("Please select a service.");
			return false;
		}

		// Requires an appointment date
		if(dpDate.getValue() == null)
		{
			lblStatus.setText("Please select an appointment date.");
			return false;
		}

		// Rejects past appointment dates
		if(dpDate.getValue().isBefore(LocalDate.now()))
		{
			lblStatus.setText("Appointment date cannot be in the past.");
			return false;
		}

		// Requires a selected appointment time
		if(cboTime.getValue() == null)
		{
			lblStatus.setText("Please select an appointment time.");
			return false;
		}

		return true;
	}

	// Enables or disables both buttons during database work
	private void setBusy(boolean busy)
	{
		btnBook.setDisable(busy);
		btnView.setDisable(busy);
	}

	private void bookService()
	{
		// Stops booking if form validation fails
		if(!validateInput())
			return;

		// Builds a booking object from the form values
		ServiceBooking booking = new ServiceBooking(
				0,
				txtCustomerId.getText().trim(),
				txtCustomerName.getText().trim(),
				txtPhone.getText().trim(),
				txtRegistration.getText().trim(),
				txtModel.getText().trim(),
				cboService.getValue(),
				dpDate.getValue(),
				cboTime.getValue()
				);

		// Prevents repeated actions while saving
		setBusy(true);
		lblStatus.setText("Saving booking...");

		// Runs the database insert in a background task
		BookingTask task = new BookingTask(
				dao,
				booking,
				message -> lblStatus.setText(message),
				() -> setBusy(false)
				);

		Thread thread = new Thread(task);
		thread.setDaemon(true);
		thread.start();
	}

	private void viewBookings()
	{
		// Prevents repeated actions while loading
		setBusy(true);
		lblStatus.setText("Loading bookings...");

		// Loads bookings and places them in the table
		BookingTask task = new BookingTask(
				dao,
				bookings -> table.getItems().setAll(bookings),
				message -> lblStatus.setText(message),
				() -> setBusy(false)
				);

		Thread thread = new Thread(task);
		thread.setDaemon(true);
		thread.start();
	}

	// Launches the JavaFX application
	public static void main(String[] args)
	{
		launch(args);
	}
}