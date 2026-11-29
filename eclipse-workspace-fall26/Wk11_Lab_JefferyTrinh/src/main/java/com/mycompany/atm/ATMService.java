package com.mycompany.atm;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ATMService
{
	public Account login(String accountNumber, String pin) throws Exception
	{
		String sql = "SELECT * FROM accounts " + "WHERE account_number=? " + "AND pin_hash=?";

		try(
				Connection conn = DBConnection.getConnection();

				PreparedStatement ps = conn.prepareStatement(sql))
		{
			ps.setString(1, accountNumber);
			ps.setString(2, pin);

			ResultSet rs = ps.executeQuery();

			if(rs.next())
			{
				return new Account(
						rs.getInt("account_id"),
						rs.getString("account_number"),
						rs.getString("customer_name"),
						rs.getBigDecimal("balance")
						);
			}
		}

		return null;
	}

	public BigDecimal getBalance(int accountId) throws Exception
	{
		String sql = "SELECT balance FROM accounts " + "WHERE account_id=?";

		try(
				Connection conn = DBConnection.getConnection();

				PreparedStatement ps = conn.prepareStatement(sql))
		{
			ps.setInt(1, accountId);

			ResultSet rs = ps.executeQuery();

			if(rs.next())
			{
				return rs.getBigDecimal("balance");
			}
		}

		return BigDecimal.ZERO;
	}


	public void deposit(int accountId, BigDecimal amount) throws Exception
	{
		Connection conn = null;

		try
		{
			// Validate deposit amount
			if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
			{
				throw new Exception("Deposit amount must be greater than zero.");
			}

			conn = DBConnection.getConnection();

			conn.setAutoCommit(false);
			
			String balanceSql = "SELECT balance " + "FROM accounts " + "WHERE account_id=? " + "FOR UPDATE";

			BigDecimal balance;

			try (PreparedStatement ps = conn.prepareStatement(balanceSql))
			{
				ps.setInt(1, accountId);

				ResultSet rs = ps.executeQuery();

				if (!rs.next())
				{
					throw new Exception("Account Not Found");
				}

				balance = rs.getBigDecimal("balance");
			}

			// Calculate new bal.
			BigDecimal newBalance = balance.add(amount);

			// Update acc. bal.
			String updateSql = "UPDATE accounts " +
					"SET balance=? " +
					"WHERE account_id=?";

			try (PreparedStatement ps = conn.prepareStatement(updateSql))
			{
				ps.setBigDecimal(1, newBalance);
				ps.setInt(2, accountId);

				ps.executeUpdate();
			}

			// Record dep. transac.
			String transactionSql = "INSERT INTO transactions " +
					"(account_id, transaction_type, amount, balance_after) " +
					"VALUES (?,?,?,?)";

			try (PreparedStatement ps = conn.prepareStatement(transactionSql))
			{
				ps.setInt(1, accountId);
				ps.setString(2, "DEPOSIT");
				ps.setBigDecimal(3, amount);
				ps.setBigDecimal(4, newBalance);

				ps.executeUpdate();
			}

			// Commit both op.
			conn.commit();
		}
		catch (Exception ex)
		{
			if (conn != null)
			{
				conn.rollback();
			}

			throw ex;
		}
		finally
		{
			if (conn != null)
			{
				conn.close();
			}
		}
	}


	public void withdraw(int accountId, BigDecimal amount) throws Exception
	{
		Connection conn = null;

		try
		{
			conn = DBConnection.getConnection();

			conn.setAutoCommit(false);

			String balanceSql = "SELECT balance " + "FROM accounts " + "WHERE account_id=? " + "FOR UPDATE";

			BigDecimal balance;

			try(PreparedStatement ps = conn.prepareStatement(balanceSql))
			{
				ps.setInt(1, accountId);

				ResultSet rs = ps.executeQuery();

				if(!rs.next())
				{
					throw new Exception("Account Not Found");
				}

				balance = rs.getBigDecimal("balance");
			}

			if(balance.compareTo(amount) < 0)
			{
				throw new Exception("Insufficient Funds");
			}

			BigDecimal newBalance = balance.subtract(amount);

			String updateSql = "UPDATE accounts " + "SET balance=? " + "WHERE account_id=?";

			try(PreparedStatement ps = conn.prepareStatement(updateSql))
			{
				ps.setBigDecimal(1, newBalance);
				ps.setInt(2, accountId);

				ps.executeUpdate();
			}

			String transactionSql = "INSERT INTO transactions " + "(account_id, transaction_type, amount, balance_after) " + "VALUES (?,?,?,?)";

			try(
					PreparedStatement ps = conn.prepareStatement(transactionSql))
			{
				ps.setInt(1, accountId);
				ps.setString(2, "WITHDRAWAL");
				ps.setBigDecimal(3, amount);
				ps.setBigDecimal(4, newBalance);

				ps.executeUpdate();
			}

			conn.commit();
		}
		catch(Exception ex)
		{
			if(conn != null)
			{
				conn.rollback();
			}

			throw ex;
		}
		finally
		{
			if(conn != null)
			{
				conn.close();
			}
		}
	}

	public java.util.List<TransactionRecord>
	getTransactions(int accountId) throws Exception
	{
		java.util.List<TransactionRecord> list = new java.util.ArrayList<>();

		String sql = "SELECT * " + "FROM transactions " + "WHERE account_id=? " + "ORDER BY transaction_time DESC";

		try(
				Connection conn = DBConnection.getConnection();

				PreparedStatement ps = conn.prepareStatement(sql))
		{
			ps.setInt(1, accountId);

			ResultSet rs = ps.executeQuery();

			while(rs.next())
			{
				list.add(new TransactionRecord(
						rs.getLong("transaction_id"),
						rs.getString("transaction_type"),
						rs.getBigDecimal("amount"),
						rs.getBigDecimal("balance_after"),
						rs.getTimestamp("transaction_time")
						.toString()
						));
			}
		}

		return list;
	}
}
