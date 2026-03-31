package views;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.models.Account;
import com.bank.models.Transaction;
import com.bank.models.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.math.BigDecimal;

public class WithdrawView {

    private Account account;
    private User user;
    private AccountDAO accountDAO = new AccountDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();

    public WithdrawView(Account account, User user) {
        this.account = account;
        this.user = user;
    }

    public void start(Stage stage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #f4f6f9;");

        Label title = new Label("💸 WITHDRAW MONEY");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        formBox.setMaxWidth(400);
        formBox.setPadding(new Insets(30));
        formBox.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label accountLabel = new Label("Account: " + account.getAccountNumber());
        accountLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Label balanceLabel = new Label("Current Balance: $" + account.getBalance());
        balanceLabel.setFont(Font.font("Arial", 14));

        Label amountLabel = new Label("Amount to Withdraw:");
        TextField amountField = new TextField();
        amountField.setPromptText("Enter amount");

        Label descriptionLabel = new Label("Description:");
        TextField descriptionField = new TextField();
        descriptionField.setPromptText("e.g., ATM, Shopping");

        Button withdrawBtn = new Button("WITHDRAW");
        withdrawBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10;");
        withdrawBtn.setMaxWidth(Double.MAX_VALUE);

        Button backBtn = new Button("← Back");
        backBtn.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white;");

        Label statusLabel = new Label();

        formBox.getChildren().addAll(accountLabel, balanceLabel, amountLabel, amountField,
                descriptionLabel, descriptionField, withdrawBtn, backBtn, statusLabel);
        root.getChildren().addAll(title, formBox);

        withdrawBtn.setOnAction(e -> {
            try {
                BigDecimal amount = new BigDecimal(amountField.getText().trim());
                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    statusLabel.setText("Amount must be greater than 0");
                    statusLabel.setTextFill(Color.RED);
                    return;
                }

                if (amount.compareTo(account.getBalance()) > 0) {
                    statusLabel.setText("Insufficient funds. Available: $" + account.getBalance());
                    statusLabel.setTextFill(Color.RED);
                    return;
                }

                boolean success = accountDAO.withdraw(account.getAccountNumber(), amount);

                if (success) {
                    String desc = descriptionField.getText().trim();
                    if (desc.isEmpty()) desc = "Withdrawal";

                    Transaction transaction = new Transaction(account.getAccountNumber(), "WITHDRAWAL", amount, desc);
                    transactionDAO.addTransaction(transaction);

                    statusLabel.setText("✅ Withdrawal successful! Withdrew $" + amount);
                    statusLabel.setTextFill(Color.GREEN);
                    amountField.clear();
                    descriptionField.clear();

                    Account updated = accountDAO.getAccountByUserId(account.getUserId());
                    balanceLabel.setText("Current Balance: $" + updated.getBalance());
                    account.setBalance(updated.getBalance());
                } else {
                    statusLabel.setText("❌ Withdrawal failed");
                    statusLabel.setTextFill(Color.RED);
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("Please enter a valid number");
                statusLabel.setTextFill(Color.RED);
            }
        });

        backBtn.setOnAction(e -> {
            DashboardView dashboard = new DashboardView(user);
            dashboard.start(stage);
        });

        Scene scene = new Scene(root, 500, 550);
        stage.setScene(scene);
        stage.setTitle("DRP BANK - Withdraw");
        stage.show();
    }
}