package views;

import com.bank.dao.AccountDAO;
import com.bank.models.Account;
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
import views.DepositView;
import views.WithdrawView;
import views.TransferView;
import views.HistoryView;

public class DashboardView {

    private User currentUser;
    private Account account;

    public DashboardView(User user) {
        this.currentUser = user;
    }

    public void start(Stage stage) {
        AccountDAO accountDAO = new AccountDAO();
        account = accountDAO.getAccountByUserId(currentUser.getId());

        if (account == null) {
            accountDAO.createAccount(currentUser.getId(), "SAVINGS");
            account = accountDAO.getAccountByUserId(currentUser.getId());
        }

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f4f6f9;");

        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_RIGHT);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #2c3e50;");

        Label welcomeLabel = new Label("Welcome, " + currentUser.getFullName());
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        welcomeLabel.setTextFill(Color.WHITE);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        logoutBtn.setOnAction(e -> {
            LoginView loginView = new LoginView();
            loginView.start(stage);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(spacer, welcomeLabel, logoutBtn);

        VBox center = new VBox(20);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(30));

        Label title = new Label("Banking Dashboard");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));

        VBox balanceCard = new VBox(10);
        balanceCard.setAlignment(Pos.CENTER);
        balanceCard.setPadding(new Insets(25));
        balanceCard.setMaxWidth(350);
        balanceCard.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label balanceLabel = new Label("Total Balance");
        Label amountLabel = new Label("$" + account.getBalance().toString());
        amountLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        amountLabel.setTextFill(Color.web("#27ae60"));

        balanceCard.getChildren().addAll(balanceLabel, amountLabel);

        GridPane buttons = new GridPane();
        buttons.setHgap(20);
        buttons.setVgap(20);
        buttons.setAlignment(Pos.CENTER);

        Button depositBtn = new Button("💰 DEPOSIT");
        Button withdrawBtn = new Button("💸 WITHDRAW");
        Button transferBtn = new Button("🔄 TRANSFER");
        Button historyBtn = new Button("📋 HISTORY");

        String btnStyle = "-fx-background-color: #2c3e50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12 25;";
        depositBtn.setStyle(btnStyle);
        withdrawBtn.setStyle(btnStyle);
        transferBtn.setStyle(btnStyle);
        historyBtn.setStyle(btnStyle);

        depositBtn.setOnAction(e -> {
            DepositView depositView = new DepositView(account, currentUser);
            depositView.start(stage);
        });

        withdrawBtn.setOnAction(e -> {
            WithdrawView withdrawView = new WithdrawView(account, currentUser);
            withdrawView.start(stage);
        });

        transferBtn.setOnAction(e -> {
            TransferView transferView = new TransferView(account, currentUser);
            transferView.start(stage);
        });

        historyBtn.setOnAction(e -> {
            HistoryView historyView = new HistoryView(account, currentUser);
            historyView.start(stage);
        });

        buttons.add(depositBtn, 0, 0);
        buttons.add(withdrawBtn, 1, 0);
        buttons.add(transferBtn, 0, 1);
        buttons.add(historyBtn, 1, 1);

        center.getChildren().addAll(title, balanceCard, buttons);
        root.setTop(header);
        root.setCenter(center);

        Scene scene = new Scene(root, 800, 600);
        stage.setTitle("DRP BANK - Dashboard");
        stage.setScene(scene);
        stage.show();
    }
}