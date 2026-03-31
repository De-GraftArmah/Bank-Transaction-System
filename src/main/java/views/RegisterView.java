package views;

import com.bank.dao.UserDAO;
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

public class RegisterView {

    private UserDAO userDAO = new UserDAO();

    public void start(Stage stage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #f0f2f5, #ffffff);");

        Label titleLabel = new Label("📝 Create Account");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.web("#2c3e50"));

        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        formBox.setMaxWidth(350);
        formBox.setPadding(new Insets(30));
        formBox.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius: 10;");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Full Name");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm Password");

        Button registerBtn = new Button("REGISTER");
        registerBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10;");
        registerBtn.setMaxWidth(Double.MAX_VALUE);

        Hyperlink loginLink = new Hyperlink("Already have an account? Login");
        loginLink.setStyle("-fx-text-fill: #3498db;");

        Label statusLabel = new Label();

        formBox.getChildren().addAll(fullNameField, usernameField, emailField,
                passwordField, confirmField, registerBtn, loginLink, statusLabel);
        root.getChildren().addAll(titleLabel, formBox);

        registerBtn.setOnAction(e -> {
            String fullName = fullNameField.getText().trim();
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String confirm = confirmField.getText();

            if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                statusLabel.setText("All fields are required");
                statusLabel.setTextFill(Color.RED);
                return;
            }

            if (!password.equals(confirm)) {
                statusLabel.setText("Passwords do not match");
                statusLabel.setTextFill(Color.RED);
                return;
            }

            User newUser = new User(username, password, fullName, email);
            boolean registered = userDAO.registerUser(newUser);

            if (registered) {
                statusLabel.setText("✅ Registration successful! Please login.");
                statusLabel.setTextFill(Color.GREEN);
                fullNameField.clear();
                usernameField.clear();
                emailField.clear();
                passwordField.clear();
                confirmField.clear();
            } else {
                statusLabel.setText("❌ Username or email already exists");
                statusLabel.setTextFill(Color.RED);
            }
        });

        loginLink.setOnAction(e -> {
            LoginView loginView = new LoginView();
            loginView.start(stage);
        });

        Scene scene = new Scene(root, 450, 600);
        stage.setScene(scene);
        stage.setTitle("DRP BANK - Register");
        stage.show();
    }
}