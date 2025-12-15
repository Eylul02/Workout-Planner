package com.gps.workout_view;

import com.gps.workout_controller.LoginController;
import com.gps.workout_data.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.layout.Priority;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class LoginPanel {

    private VBox view;
    private LoginController controller;
    // Callback to notify the main App upon successful login/registration
    private Consumer<User> onLoginSuccess;

    // Color scheme (consistent with the rest of the app)
    private static final String PRIMARY_COLOR = "#FFFFFF";
    private static final String SECONDARY_COLOR = "#2196F3";
    private static final String ACCENT_COLOR = "#1976D2";
    private static final String TEXT_COLOR = "#212121";
    private static final String LIGHT_GRAY = "#F5F5F5";
    private static final String ERROR_COLOR = "#D32F2F";

    public LoginPanel(LoginController controller, Consumer<User> onLoginSuccess) {
        this.controller = controller;
        this.onLoginSuccess = onLoginSuccess;

        view = new VBox();
        view.setAlignment(Pos.CENTER);
        view.setStyle("-fx-background-color: " + LIGHT_GRAY + ";");

        // Start by showing the Login form
        showLoginForm();
    }

    public VBox getView() {
        return view;
    }

    /**
     * Builds and displays the Login form.
     */
    private void showLoginForm() {
        view.getChildren().clear();

        VBox card = createCard();

        Label titleLabel = new Label("Welcome Back");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.web(SECONDARY_COLOR));

        // Username Field
        TextField userField = new TextField();
        userField.setPromptText("Username");
        styleField(userField);

        // Password Field
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        styleField(passField);

        // Error Label
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.web(ERROR_COLOR));
        errorLabel.setVisible(false);

        // Login Button
        Button loginButton = new Button("Sign In");
        stylePrimaryButton(loginButton);
        loginButton.setMaxWidth(Double.MAX_VALUE);

        loginButton.setOnAction(e -> {
            try {
                User user = controller.login(userField.getText(), passField.getText());

                // FIX: Set the static user instance upon successful login
                LoginController.setCurrentUser(user);

                // Success! Call the App callback
                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(user);
                }
            } catch (Exception ex) {
                errorLabel.setText(ex.getMessage());
                errorLabel.setVisible(true);
            }
        });

        // Link to Register
        Hyperlink registerLink = new Hyperlink("Don't have an account? Create one.");
        registerLink.setTextFill(Color.web(ACCENT_COLOR));
        registerLink.setOnAction(e -> showRegisterForm());

        card.getChildren().addAll(titleLabel, new Label(" "), userField, passField, errorLabel, new Label(" "), loginButton, registerLink);
        view.getChildren().add(card);
    }

    /**
     * Builds and displays the Registration form.
     */
    private void showRegisterForm() {
        view.getChildren().clear();

        VBox card = createCard();
        // The registration card needs to be slightly wider
        card.setPrefWidth(400);

        Label titleLabel = new Label("Create Account");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.web(SECONDARY_COLOR));

        // --- Fields ---
        TextField userField = new TextField();
        userField.setPromptText("Username *");
        styleField(userField);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password *");
        styleField(passField);

        DatePicker dobPicker = new DatePicker();
        dobPicker.setPromptText("Date of Birth");
        dobPicker.setMaxWidth(Double.MAX_VALUE);
        dobPicker.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-background-radius: 5;");

        TextField weightField = new TextField();
        weightField.setPromptText("Weight (kg)");
        styleField(weightField);

        TextField heightField = new TextField();
        heightField.setPromptText("Height (cm)");
        styleField(heightField);

        TextArea goalsArea = new TextArea();
        goalsArea.setPromptText("Fitness Goals (comma separated)");
        goalsArea.setPrefRowCount(3);
        goalsArea.setWrapText(true);
        goalsArea.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-background-radius: 5;");

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.web(ERROR_COLOR));
        errorLabel.setVisible(false);
        errorLabel.setWrapText(true);

        Button registerButton = new Button("Sign Up");
        stylePrimaryButton(registerButton);
        registerButton.setMaxWidth(Double.MAX_VALUE);

        registerButton.setOnAction(e -> {
            try {
                // Simple Validation and Parsing
                double weight = 0;
                if (!weightField.getText().isEmpty()) weight = Double.parseDouble(weightField.getText());

                double height = 0;
                if (!heightField.getText().isEmpty()) height = Double.parseDouble(heightField.getText());

                List<String> goals = new ArrayList<>();
                if (!goalsArea.getText().isEmpty()) {
                    for (String g : goalsArea.getText().split(",")) {
                        goals.add(g.trim());
                    }
                }

                User newUser = controller.register(
                        userField.getText(),
                        passField.getText(),
                        dobPicker.getValue(),
                        weight,
                        height,
                        goals
                );

                // FIX: Set the static user instance upon successful registration
                LoginController.setCurrentUser(newUser);

                // Success! Call the App callback
                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(newUser);
                }

            } catch (NumberFormatException nfe) {
                errorLabel.setText("Invalid number format for Weight or Height.");
                errorLabel.setVisible(true);
            } catch (Exception ex) {
                errorLabel.setText(ex.getMessage());
                errorLabel.setVisible(true);
            }
        });

        Hyperlink loginLink = new Hyperlink("Already have an account? Sign In.");
        loginLink.setTextFill(Color.web(ACCENT_COLOR));
        loginLink.setOnAction(e -> showLoginForm());

        // ScrollPane for case where screen is small
        VBox formContent = new VBox(10);
        formContent.getChildren().addAll(
                titleLabel, new Label(" "),
                new Label("Credentials"), userField, passField,
                new Label("Personal Details"), dobPicker, weightField, heightField,
                new Label("Goals"), goalsArea,
                errorLabel, new Label(" "),
                registerButton, loginLink
        );

        ScrollPane scroll = new ScrollPane(formContent);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-width: 0;");
        scroll.setPrefHeight(500);

        card.getChildren().add(scroll);
        view.getChildren().add(card);
    }

    // --- Style Helpers ---

    private VBox createCard() {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setPrefWidth(350);
        card.setMaxWidth(450);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);"
        );
        return card;
    }

    private void styleField(TextField field) {
        field.setPrefHeight(40);
        field.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #E0E0E0;" +
                        "-fx-border-radius: 5;" +
                        "-fx-padding: 10;"
        );
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle(
                        "-fx-background-color: white;" +
                                "-fx-border-color: " + SECONDARY_COLOR + ";" +
                                "-fx-border-radius: 5;" +
                                "-fx-padding: 10;"
                );
            } else {
                field.setStyle(
                        "-fx-background-color: white;" +
                                "-fx-border-color: #E0E0E0;" +
                                "-fx-border-radius: 5;" +
                                "-fx-padding: 10;"
                );
            }
        });
    }

    private void stylePrimaryButton(Button btn) {
        btn.setFont(Font.font("System", FontWeight.BOLD, 14));
        btn.setTextFill(Color.WHITE);
        btn.setPrefHeight(40);
        btn.setStyle(
                "-fx-background-color: " + SECONDARY_COLOR + ";" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: " + ACCENT_COLOR + "; -fx-background-radius: 5; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-background-radius: 5; -fx-cursor: hand;"));
    }
}