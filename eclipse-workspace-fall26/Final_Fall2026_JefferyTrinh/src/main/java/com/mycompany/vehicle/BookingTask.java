// Implements Runnable for background database operations
package com.mycompany.vehicle;

import java.util.List;
import java.util.function.Consumer;
import javafx.application.Platform;

public class BookingTask implements Runnable
{
	private BookingDAO dao;
	private ServiceBooking booking;
	private Consumer<List<ServiceBooking>> displayBookings;
	private Consumer<String> updateStatus;
	private Runnable finished;

	public BookingTask(BookingDAO dao, ServiceBooking booking,
			Consumer<String> updateStatus, Runnable finished)
	{
		this.dao = dao;
		this.booking = booking;
		this.updateStatus = updateStatus;
		this.finished = finished;
	}

	public BookingTask(BookingDAO dao,
			Consumer<List<ServiceBooking>> displayBookings,
			Consumer<String> updateStatus, Runnable finished)
	{
		this.dao = dao;
		this.displayBookings = displayBookings;
		this.updateStatus = updateStatus;
		this.finished = finished;
	}

	@Override
	public void run()
	{
		try
		{
			if(booking != null)
			{
				dao.saveBooking(booking);

				Platform.runLater(() ->
				{
					updateStatus.accept("Booking saved successfully!");
				});
			}
			else
			{
				List<ServiceBooking> bookings = dao.getBookings();

				Platform.runLater(() ->
				{
					displayBookings.accept(bookings);
					updateStatus.accept("Bookings loaded successfully!");
				});
			}
		}
		catch(Exception ex)
		{
			Platform.runLater(() ->
			{
				updateStatus.accept("Database error: " + ex.getMessage());
			});
		}
		finally
		{
			Platform.runLater(finished);
		}
	}
}