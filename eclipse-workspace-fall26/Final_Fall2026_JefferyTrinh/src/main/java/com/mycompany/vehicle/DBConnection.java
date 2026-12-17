// Connect Java to MySQL
package com.mycompany.vehicle;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection
{
	private static final String URL = "jdbc:mysql://localhost:3306/vehicle_service_db";
	private static final String USER = "root";
	private static final String PASSWORD = "password";

	public static Connection getConnection() throws SQLException // returns a database conn. when class needs to execute SQL
	{
		return DriverManager.getConnection(URL, USER, PASSWORD);
	}
}