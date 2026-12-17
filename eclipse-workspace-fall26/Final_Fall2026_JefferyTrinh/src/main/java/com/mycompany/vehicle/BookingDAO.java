// Uses JDBC to insert and retrieve bookings
package com.mycompany.vehicle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO
{
	public void saveBooking(ServiceBooking booking) throws SQLException // to save a booking
	{
		String sql = "INSERT INTO service_booking "
				+ "(customer_id, customer_name, phone_number, "
				+ "vehicle_registration, vehicle_model, service_type, "
				+ "appointment_date, appointment_time) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

		try(Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql))
		{
			ps.setString(1, booking.getCustomerId());
			ps.setString(2, booking.getCustomerName());
			ps.setString(3, booking.getPhoneNumber());
			ps.setString(4, booking.getVehicleRegistration());
			ps.setString(5, booking.getVehicleModel());
			ps.setString(6, booking.getServiceType());
			ps.setDate(7, Date.valueOf(booking.getAppointmentDate()));
			ps.setString(8, booking.getAppointmentTime());

			ps.executeUpdate();
		}
	}

	public List<ServiceBooking> getBookings() throws SQLException // to retrieve saved bookings
	{
		List<ServiceBooking> bookings = new ArrayList<>();

		String sql = "SELECT * FROM service_booking ORDER BY booking_id DESC";
		
		try(Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery())
		{
			while(rs.next())
			{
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

		return bookings;
	}
}