package views;

import com.bank.dao.UserDAO;
import com.bank.models.User;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class LoginView extends Application {

    private Stage primaryStage;
    private UserDAO userDAO = new UserDAO();

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("DRP BANK - Login");
        primaryStage.setResizable(false);

        VBox mainLayout = new VBox(20);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(40));
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #f0f2f5, #ffffff);");

        Label titleLabel = new Label("🏦 DRP BANK");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#2c3e50"));

        Label subtitleLabel = new Label("Secure Banking at Your Fingertips");
        subtitleLabel.setFont(Font.font("Arial", 14));
        subtitleLabel.setTextFill(Color.web("#7f8c8d"));

        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        formBox.setMaxWidth(350);
        formBox.setPadding(new Insets(30));
        formBox.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label userLabel = new Label("Username");
        userLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");

        Label passLabel = new Label("Password");
        passLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");

        Button loginButton = new Button("LOGIN");
        loginButton.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10; -fx-cursor: hand;");
        loginButton.setMaxWidth(Double.MAX_VALUE);

        Hyperlink registerLink = new Hyperlink("Don't have an account? Create one");
        registerLink.setStyle("-fx-text-fill: #3498db;");

        Label statusLabel = new Label();
        statusLabel.setTextFill(Color.RED);

        formBox.getChildren().addAll(userLabel, usernameField, passLabel, passwordField, loginButton, registerLink, statusLabel);
        mainLayout.getChildren().addAll(titleLabel, subtitleLabel, formBox);

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please enter username and password");
                return;
            }

            User user = userDAO.loginUser(username, password);

            if (user != null) {
                DashboardView dashboard = new DashboardView(user);
                dashboard.start(primaryStage);
            } else {
                statusLabel.setText("Invalid username or password");
            }
        });

        registerLink.setOnAction(e -> {
            RegisterView registerView = new RegisterView();
            registerView.start(primaryStage);
        });

        Scene scene = new Scene(mainLayout, 450, 550);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}