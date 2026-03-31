package views;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UserDAO;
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

public class TransferView {

    private Account fromAccount;
    private User currentUser;
    private AccountDAO accountDAO = new AccountDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();
    private UserDAO userDAO = new UserDAO();

    public TransferView(Account fromAccount, User currentUser) {
        this.fromAccount = fromAccount;
        this.currentUser = currentUser;
    }

    public void start(Stage stage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #f4f6f9;");

        Label title = new Label("🔄 TRANSFER MONEY");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        formBox.setMaxWidth(450);
        formBox.setPadding(new Insets(30));
        formBox.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label fromLabel = new Label("From Account: " + fromAccount.getAccountNumber());
        fromLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Label balanceLabel = new Label("Your Balance: $" + fromAccount.getBalance());
        balanceLabel.setFont(Font.font("Arial", 14));

        Label toLabel = new Label("To Username:");
        TextField toUsernameField = new TextField();
        toUsernameField.setPromptText("Enter recipient's username");

        Label amountLabel = new Label("Amount to Transfer:");
        TextField amountField = new TextField();
        amountField.setPromptText("Enter amount");

        Label descriptionLabel = new Label("Description:");
        TextField descriptionField = new TextField();
        descriptionField.setPromptText("e.g., Payment, Gift");

        Button transferBtn = new Button("TRANSFER");
        transferBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10;");
        transferBtn.setMaxWidth(Double.MAX_VALUE);

        Button backBtn = new Button("← Back");
        backBtn.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white;");

        Label statusLabel = new Label();

        formBox.getChildren().addAll(fromLabel, balanceLabel, toLabel, toUsernameField,
                amountLabel, amountField, descriptionLabel, descriptionField,
                transferBtn, backBtn, statusLabel);
        root.getChildren().addAll(title, formBox);

        transferBtn.setOnAction(e -> {
            try {
                String toUsername = toUsernameField.getText().trim();
                BigDecimal amount = new BigDecimal(amountField.getText().trim());
                String description = descriptionField.getText().trim();

                System.out.println("=== TRANSFER STARTED ===");
                System.out.println("To: " + toUsername);
                System.out.println("Amount: " + amount);

                if (toUsername.isEmpty()) {
                    statusLabel.setText("Please enter recipient username");
                    statusLabel.setTextFill(Color.RED);
                    return;
                }

                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    statusLabel.setText("Amount must be greater than 0");
                    statusLabel.setTextFill(Color.RED);
                    return;
                }

                if (amount.compareTo(fromAccount.getBalance()) > 0) {
                    statusLabel.setText("Insufficient funds. Available: $" + fromAccount.getBalance());
                    statusLabel.setTextFill(Color.RED);
                    return;
                }

                User toUser = userDAO.getUserByUsername(toUsername);
                if (toUser == null) {
                    statusLabel.setText("Recipient not found");
                    statusLabel.setTextFill(Color.RED);
                    return;
                }

                System.out.println("Recipient found: " + toUser.getUsername());

                Account toAccount = accountDAO.getAccountByUserId(toUser.getId());
                if (toAccount == null) {
                    statusLabel.setText("Recipient does not have a bank account");
                    statusLabel.setTextFill(Color.RED);
                    return;
                }

                System.out.println("Recipient account: " + toAccount.getAccountNumber());

                if (toUser.getId() == currentUser.getId()) {
                    statusLabel.setText("Cannot transfer to yourself");
                    statusLabel.setTextFill(Color.RED);
                    return;
                }

                // Perform withdrawal from sender
                boolean withdrawSuccess = accountDAO.withdraw(fromAccount.getAccountNumber(), amount);
                System.out.println("Withdraw success: " + withdrawSuccess);

                if (!withdrawSuccess) {
                    statusLabel.setText("Transfer failed");
                    statusLabel.setTextFill(Color.RED);
                    return;
                }

                // Perform deposit to recipient
                boolean depositSuccess = accountDAO.deposit(toAccount.getAccountNumber(), amount);
                System.out.println("Deposit success: " + depositSuccess);

                if (!depositSuccess) {
                    accountDAO.deposit(fromAccount.getAccountNumber(), amount);
                    statusLabel.setText("Transfer failed - please try again");
                    statusLabel.setTextFill(Color.RED);
                    return;
                }

                // Save sender's transaction
                String outDesc = description.isEmpty() ? "Transfer to " + toUsername : description;
                Transaction outTrans = new Transaction();
                outTrans.setAccountNumber(fromAccount.getAccountNumber());
                outTrans.setTransactionType("TRANSFER_OUT");
                outTrans.setAmount(amount);
                outTrans.setDescription("To: " + toUsername + " - " + outDesc);
                boolean savedOut = transactionDAO.addTransaction(outTrans);
                System.out.println("Sender transaction saved: " + savedOut);

                // Save recipient's transaction
                Transaction inTrans = new Transaction();
                inTrans.setAccountNumber(toAccount.getAccountNumber());
                inTrans.setTransactionType("TRANSFER_IN");
                inTrans.setAmount(amount);
                inTrans.setDescription("From: " + currentUser.getUsername() + " - " + outDesc);
                boolean savedIn = transactionDAO.addTransaction(inTrans);
                System.out.println("Recipient transaction saved: " + savedIn);

                System.out.println("=== TRANSFER COMPLETE ===");

                statusLabel.setText("✅ Transfer successful! Sent $" + amount + " to " + toUsername);
                statusLabel.setTextFill(Color.GREEN);

                toUsernameField.clear();
                amountField.clear();
                descriptionField.clear();

                Account updated = accountDAO.getAccountByUserId(fromAccount.getUserId());
                balanceLabel.setText("Your Balance: $" + updated.getBalance());
                fromAccount.setBalance(updated.getBalance());

            } catch (NumberFormatException ex) {
                statusLabel.setText("Please enter a valid amount");
                statusLabel.setTextFill(Color.RED);
            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                statusLabel.setTextFill(Color.RED);
                ex.printStackTrace();
            }
        });

        backBtn.setOnAction(e -> {
            DashboardView dashboard = new DashboardView(currentUser);
            dashboard.start(stage);
        });

        Scene scene = new Scene(root, 550, 650);
        stage.setScene(scene);
        stage.setTitle("DRP BANK - Transfer");
        stage.show();
    }
}