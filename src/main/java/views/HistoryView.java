package views;

import com.bank.dao.TransactionDAO;
import com.bank.models.Account;
import com.bank.models.Transaction;
import com.bank.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.math.BigDecimal;

public class HistoryView {

    private Account account;
    private User user;
    private TransactionDAO transactionDAO = new TransactionDAO();

    public HistoryView(Account account, User user) {
        this.account = account;
        this.user = user;
    }

    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f4f6f9;");

        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #2c3e50;");

        Button backBtn = new Button("← Back to Dashboard");
        backBtn.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");

        Label titleLabel = new Label("Transaction History");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.WHITE);

        Label accountLabel = new Label("Account: " + account.getAccountNumber());
        accountLabel.setFont(Font.font("Arial", 14));
        accountLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(backBtn, spacer, titleLabel, accountLabel);

        VBox center = new VBox(15);
        center.setPadding(new Insets(30));

        Label balanceLabel = new Label("Current Balance: $" + account.getBalance());
        balanceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        balanceLabel.setTextFill(Color.web("#2c3e50"));

        TableView<Transaction> table = new TableView<>();
        table.setStyle("-fx-background-color: white;");

        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("transactionDate"));
        dateCol.setPrefWidth(170);

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("transactionType"));
        typeCol.setPrefWidth(120);

        TableColumn<Transaction, BigDecimal> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setPrefWidth(100);

        TableColumn<Transaction, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(350);

        amountCol.setCellFactory(column -> new TableCell<Transaction, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText("$" + amount);
                    Transaction t = (Transaction) getTableRow().getItem();
                    if (t != null) {
                        if (t.getTransactionType().equals("DEPOSIT") || t.getTransactionType().equals("TRANSFER_IN")) {
                            setTextFill(Color.GREEN);
                        } else {
                            setTextFill(Color.RED);
                        }
                    }
                }
            }
        });

        table.getColumns().addAll(dateCol, typeCol, amountCol, descCol);

        // Load data
        java.util.List<Transaction> transactionList = transactionDAO.getTransactionsByAccount(account.getAccountNumber());
        ObservableList<Transaction> transactions = FXCollections.observableArrayList(transactionList);
        table.setItems(transactions);

        if (transactions.isEmpty()) {
            table.setPlaceholder(new Label("No transactions yet."));
        }

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20;");
        refreshBtn.setOnAction(e -> {
            java.util.List<Transaction> refreshedList = transactionDAO.getTransactionsByAccount(account.getAccountNumber());
            table.setItems(FXCollections.observableArrayList(refreshedList));

            com.bank.dao.AccountDAO accountDAO = new com.bank.dao.AccountDAO();
            Account updated = accountDAO.getAccountByUserId(account.getUserId());
            balanceLabel.setText("Current Balance: $" + updated.getBalance());
            account.setBalance(updated.getBalance());
        });

        HBox buttonBar = new HBox(10);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);
        buttonBar.getChildren().add(refreshBtn);

        center.getChildren().addAll(balanceLabel, table, buttonBar);
        root.setTop(header);
        root.setCenter(center);

        backBtn.setOnAction(e -> {
            DashboardView dashboard = new DashboardView(user);
            dashboard.start(stage);
        });

        Scene scene = new Scene(root, 1000, 550);
        stage.setScene(scene);
        stage.setTitle("DRP BANK - Transaction History");
        stage.show();
    }
}