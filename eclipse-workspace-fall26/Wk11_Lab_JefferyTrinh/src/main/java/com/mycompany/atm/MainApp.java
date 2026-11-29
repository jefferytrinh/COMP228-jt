// Drop down menu of green "Run" button and select red icon "Wk11_Lab_JefferyTrinh"
// alternative: right click project, then Run As -> Maven Build... -> enter in Goals: javafx:run

package com.mycompany.atm;

import java.math.BigDecimal;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.concurrent.Task;

public class MainApp extends Application
{
	private ATMService service = new ATMService();

	@Override
	public void start(Stage stage)
	{
		GridPane grid = new GridPane();

		grid.setHgap(10);
		grid.setVgap(10);

		Label lblAccount = new Label("Account Number");

		TextField txtAccount = new TextField();

		Label lblPin = new Label("PIN");

		PasswordField txtPin = new PasswordField();

		Button btnLogin = new Button("Login");

		Label lblStatus = new Label();

		grid.add(lblAccount,0,0);
		grid.add(txtAccount,1,0);

		grid.add(lblPin,0,1);
		grid.add(txtPin,1,1);

		grid.add(btnLogin,1,2);

		grid.add(lblStatus,1,3);

		btnLogin.setOnAction(e ->
		{
			try
			{
				Account account = service.login(txtAccount.getText(), txtPin.getText());

				if(account != null)
				{
					showDashboard(account);
				}
				else
				{
					lblStatus.setText("Invalid Login");
				}
			}
			catch(Exception ex)
			{
				lblStatus.setText(ex.getMessage());
			}
		});

		Scene scene = new Scene(grid,350,200);

		stage.setScene(scene);

		stage.setTitle("Campus ATM");

		stage.show();
	}

	private void showDashboard(Account account)
	{
		Stage dashboard = new Stage();

		Label lblName = new Label("Customer: " + account.getCustomerName());

		Label lblAccount = new Label("Account Number: " + account.getAccountNumber());

		Label lblBalance = new Label("Balance: $" + account.getBalance());

		Label lblProcessing = new Label();

		Button btnRefresh = new Button("Refresh Balance");

		Button btnDeposit = new Button("Deposit");

		Button btnWithdraw = new Button("Withdraw");

		Button btnHistory = new Button("History");

		Button btnLogout = new Button("Logout");

		btnRefresh.setOnAction(e ->
		{
			try
			{
				lblBalance.setText("Balance: $" + service.getBalance(account.getAccountId()));
			}
			catch(Exception ex)
			{
				ex.printStackTrace();
			}
		});

		btnDeposit.setOnAction(e ->
		{
			TextInputDialog dialog = new TextInputDialog();

			dialog.setHeaderText("Deposit Amount");

			dialog.showAndWait().ifPresent(value ->
			{
				Task<Void> task = new Task<>()
				{
					@Override
					protected Void call() throws Exception
					{
						service.deposit(account.getAccountId(), new BigDecimal(value));

						return null;
					}
				};

				task.setOnRunning(event ->
				{
					lblProcessing.setText("Processing Deposit...");
				});

				task.setOnSucceeded(event ->
				{
					try
					{
						lblBalance.setText("Balance: $" + service.getBalance(account.getAccountId()));

						lblProcessing.setText("Deposit Successful");
					}
					catch(Exception ex)
					{
						ex.printStackTrace();
					}
				});

				task.setOnFailed(event ->
				{
					lblProcessing.setText("Deposit Failed");

					System.out.println("==== DEPOSIT ERROR ====");

					task.getException().printStackTrace();

					Alert alert = new Alert(Alert.AlertType.ERROR);

					alert.setTitle("Deposit Error");
					alert.setHeaderText("Deposit Failed");

					alert.setContentText(task.getException().getMessage());

					alert.showAndWait();
				});


				new Thread(task).start();
			});
		});

		btnWithdraw.setOnAction(e ->
		{
			TextInputDialog dialog = new TextInputDialog();

			dialog.setHeaderText("Withdraw Amount");

			dialog.showAndWait().ifPresent(value ->
			{
				Task<Void> task = new Task<>()
				{
					@Override
					protected Void call() throws Exception
					{
						service.withdraw(account.getAccountId(), new BigDecimal(value));

						return null;
					}
				};

				task.setOnRunning(event ->
				{
					lblProcessing.setText("Processing Withdrawal...");
				});

				task.setOnSucceeded(event ->
				{
					try
					{
						lblBalance.setText("Balance: $" + service.getBalance(account.getAccountId()));

						lblProcessing.setText("Withdrawal Successful");
					}
					catch(Exception ex)
					{
						ex.printStackTrace();
					}
				});
				
				task.setOnFailed(event ->
				{
				    lblProcessing.setText("Withdrawal Failed");

				    System.out.println("==== WITHDRAWAL ERROR ====");

				    task.getException().printStackTrace();

				    Alert alert =
				            new Alert(Alert.AlertType.ERROR);

				    alert.setTitle("Withddrawal Error");
				    alert.setHeaderText(null);

				    alert.setContentText(
				            task.getException().toString());

				    alert.showAndWait();
				});


				new Thread(task).start();
			});
		});

		btnHistory.setOnAction(e ->
		{
			try
			{
				Stage historyStage = new Stage();

				TableView<TransactionRecord> table = new TableView<>();

				TableColumn<TransactionRecord, Long> colId = new TableColumn<>("ID");

				colId.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("transactionId"));

				TableColumn<TransactionRecord, String> colType = new TableColumn<>("Type");

				colType.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("transactionType"));

				TableColumn<TransactionRecord, String> colTime = new TableColumn<>("Time");

				colTime.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("transactionTime"));

				TableColumn<TransactionRecord, BigDecimal> colAmount = new TableColumn<>("Amount");

				colAmount.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("amount"));

				TableColumn<TransactionRecord, BigDecimal> colBalance = new TableColumn<>("Balance After");

				colBalance.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("balanceAfter"));

				table.getColumns().addAll(colId, colType, colAmount, colBalance, colTime);
				
				// table.getitems()
				Task<java.util.List<TransactionRecord>> task = new Task<>()
				{
					@Override
					protected java.util.List<TransactionRecord> call() throws Exception
					{
						return service.getTransactions(account.getAccountId());
					}
				};

				task.setOnSucceeded(event ->
				{
					table.getItems().setAll(task.getValue());
				});

				new Thread(task).start();

				Scene scene = new Scene(table, 800, 400);

				historyStage.setScene(scene);

				historyStage.setTitle("Transaction History");

				historyStage.show();
			}
			catch(Exception ex)
			{
				ex.printStackTrace();
			}
		});

		btnLogout.setOnAction(e -> dashboard.close());

		VBox root = new VBox(
				10,
				lblName,
				lblAccount,
				lblBalance,
				lblProcessing,
				btnRefresh,
				btnDeposit,
				btnWithdraw,
				btnHistory,
				btnLogout);

		Scene scene = new Scene(root,400,300);

		dashboard.setScene(scene);

		dashboard.setTitle("ATM Dashboard");

		dashboard.show();
	}

	public static void main(String[] args)
	{
		launch(args);
	}
}