// Implements Runnable for background database operations
package com.mycompany.vehicle;

import java.util.List;
import java.util.function.Consumer;
import javafx.application.Platform;

public class BookingTask implements Runnable
{
    private BookingDAO dao; // Handles database operations
    private ServiceBooking booking; // Booking to save
    private Consumer<List<ServiceBooking>> displayBookings; // Updates booking table
    private Consumer<String> updateStatus; // Updates status message
    private Runnable finished; // Runs when database operation finishes

    // Constructor used when saving a booking
    public BookingTask(BookingDAO dao, ServiceBooking booking,
            Consumer<String> updateStatus, Runnable finished)
    {
        this.dao = dao;
        this.booking = booking;
        this.updateStatus = updateStatus;
        this.finished = finished;
    }

    // Constructor used when retrieving bookings
    public BookingTask(BookingDAO dao,
            Consumer<List<ServiceBooking>> displayBookings,
            Consumer<String> updateStatus, Runnable finished)
    {
        this.dao = dao;
        this.displayBookings = displayBookings;
        this.updateStatus = updateStatus;
        this.finished = finished;
    }

    // Executes database operations on a background thread
    @Override
    public void run()
    {
        try
        {
            // If a booking exists, save it
            if(booking != null)
            {
                dao.saveBooking(booking);

                // Updates JavaFX status safely
                Platform.runLater(() ->
                {
                    updateStatus.accept("Booking saved successfully!");
                });
            }
            else
            {
                // Otherwise, retrieve existing bookings
                List<ServiceBooking> bookings = dao.getBookings();

                // Updates JavaFX table and status safely
                Platform.runLater(() ->
                {
                    displayBookings.accept(bookings);
                    updateStatus.accept("Bookings loaded successfully!");
                });
            }
        }
        catch(Exception ex)
        {
            // Displays database errors without crashing the application
            Platform.runLater(() ->
            {
                updateStatus.accept("Database error: " + ex.getMessage());
            });
        }
        finally
        {
            // Re-enables buttons when the operation finishes
            Platform.runLater(finished);
        }
    }
}
