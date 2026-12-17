// Uses JDBC to insert and retrieve bookings
package com.mycompany.vehicle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO
{
	// Saves a new booking to the database
	public void saveBooking(ServiceBooking booking) throws SQLException
	{
		// SQL statement with placeholders for booking information
		String sql = "INSERT INTO service_booking "
				+ "(customer_id, customer_name, phone_number, "
				+ "vehicle_registration, vehicle_model, service_type, "
				+ "appointment_date, appointment_time) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

		// Opens database connection and closes resources automatically
		try(Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql))
		{
			// Sets values for each SQL placeholder
			ps.setString(1, booking.getCustomerId());
			ps.setString(2, booking.getCustomerName());
			ps.setString(3, booking.getPhoneNumber());
			ps.setString(4, booking.getVehicleRegistration());
			ps.setString(5, booking.getVehicleModel());
			ps.setString(6, booking.getServiceType());
			ps.setDate(7, Date.valueOf(booking.getAppointmentDate()));
			ps.setString(8, booking.getAppointmentTime());

			// Executes INSERT to save the booking
			ps.executeUpdate();
		}
	}

	// Retrieves all saved bookings from the database
	public List<ServiceBooking> getBookings() throws SQLException
	{
		// List to store retrieved bookings
		List<ServiceBooking> bookings = new ArrayList<>();

		// Gets bookings ordered by newest booking ID
		String sql = "SELECT * FROM service_booking ORDER BY booking_id DESC";

		// Opens connection and executes SELECT
		try(Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery())
		{
			// Loops through each database record
			while(rs.next())
			{
				// Creates a ServiceBooking object from each record
				bookings.add(new ServiceBooking(
						rs.getInt("booking_id"),
						rs.getString("customer_id"),
						rs.getString("customer_name"),
						rs.getString("phone_number"),
						rs.getString("vehicle_registration"),
						rs.getString("vehicle_model"),
						rs.getString("service_type"),
						rs.getDate("appointment_date").toLocalDate(),
						rs.getString("appointment_time")
						));
			}
		}

		// Returns the bookings to be displayed
		return bookings;
	}
}