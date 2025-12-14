package com.gps.workout_view;

import com.gps.workout_controller.GoalController;
import com.gps.workout_controller.LoginController;
import com.gps.workout_controller.UserStatisticsController;
import com.gps.workout_controller.WorkoutCalendarController;
import com.gps.workout_data.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
// Imports necessários para os diálogos
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.stage.Modality;
import java.io.IOException;
import java.util.Optional;

/**
 * Task 31 - Settings Panel Skeleton
 */
public class SettingsPanel extends VBox {

    // Color scheme
    private static final String PRIMARY_COLOR = "#FFFFFF";
    private static final String SECONDARY_COLOR = "#2196F3";
    private static final String ACCENT_COLOR = "#1976D2";
    private static final String TEXT_COLOR = "#212121";
    private static final String LIGHT_GRAY = "#F5F5F5";
    private static final String DELETE_COLOR = "#F44336";

    private final User currentUser;
    private final LoginController loginController;
    private final WorkoutCalendarController calendarController;
    private final GoalController goalController;
    private final UserStatisticsController statisticsController;
    private final Runnable onLogout;

    public SettingsPanel(User currentUser,
                         LoginController loginController,
                         WorkoutCalendarController calendarController,
                         GoalController goalController,
                         UserStatisticsController statisticsController,
                         Runnable onLogout) {
        this.currentUser = currentUser;
        this.loginController = loginController;
        this.calendarController = calendarController;
        this.goalController = goalController;
        this.statisticsController = statisticsController;
        this.onLogout = onLogout;

        // Mobile-optimized spacing and padding
        this.setSpacing(0);
        this.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        // Header
        VBox header = createHeader();

        // Content area with scroll for mobile
        ScrollPane contentScroll = createContentArea();

        this.getChildren().addAll(header, contentScroll);
        VBox.setVgrow(contentScroll, Priority.ALWAYS);
    }

    /**
     * Header
     */
    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-padding: 20;");
        header.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Settings");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);

        Label subtitleLabel = new Label("Application preferences and configuration");
        subtitleLabel.setFont(Font.font("System", 14));
        subtitleLabel.setTextFill(Color.WHITE);
        subtitleLabel.setStyle("-fx-opacity: 0.9;");

        VBox.setMargin(subtitleLabel, new Insets(5, 0, 0, 0));
        header.getChildren().addAll(titleLabel, subtitleLabel);

        return header;
    }

    /**
     * Content Area
     */
    private ScrollPane createContentArea() {
        VBox contentContainer = new VBox(15);
        contentContainer.setPadding(new Insets(20));
        contentContainer.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        // Settings sections
        VBox profileSection = createSettingsSection(
                "Profile",
                "Edit your personal information and profile",
                createProfileSettingsContent()
        );

        VBox notificationSection = createSettingsSection(
                "Notifications",
                "Workout reminders and alerts",
                createNotificationSettingsContent()
        );

        VBox appearanceSection = createSettingsSection(
                "Appearance",
                "Visual preferences and theme",
                createAppearanceSettingsContent()
        );

        VBox dataSection = createSettingsSection(
                "Data & Privacy",
                "Data management and privacy settings",
                createDataSettingsContent()
        );

        VBox aboutSection = createSettingsSection(
                "About",
                "Application information and support",
                createAboutSettingsContent()
        );

        contentContainer.getChildren().addAll(
                profileSection,
                notificationSection,
                appearanceSection,
                dataSection,
                aboutSection
        );

        // Mobile-optimized scroll pane
        ScrollPane scrollPane = new ScrollPane(contentContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        return scrollPane;
    }

    /**
     * Settings Section Template
     */
    private VBox createSettingsSection(String title, String description, VBox content) {
        VBox section = new VBox(10);
        section.setStyle(
                "-fx-background-color: " + PRIMARY_COLOR + ";" +
                        "-fx-border-color: " + LIGHT_GRAY + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 15;"
        );

        // Section header
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));

        // Section description
        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("System", 12));
        descLabel.setTextFill(Color.web("#666"));
        descLabel.setWrapText(true);

        // Separator
        Region separator = new Region();
        separator.setPrefHeight(2);
        separator.setStyle("-fx-background-color: " + LIGHT_GRAY + ";");

        section.getChildren().addAll(titleLabel, descLabel, separator, content);
        return section;
    }

    // --- UTILITY METHOD FOR SAVING USER ---
    private void saveUser(String successMessage) {
        if (loginController != null && currentUser != null) {
            try {
                loginController.saveUser(currentUser);
                System.out.println("User settings saved: " + successMessage);
            } catch (IOException e) {
                System.err.println("Error saving user settings: " + e.getMessage());
            }
        }
    }

    /**
     * Profile Settings
     */
    private VBox createProfileSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        // Username
        HBox usernameBox = createSettingRow("Username", currentUser.getUsername(), false);

        // Peso (Weight)
        HBox weightBox = createSettingRow("Weight", String.format("%.1f kg", currentUser.getWeight()), true);
        weightBox.setOnMouseClicked(e -> showEditProfileDialog());

        // Altura (Height)
        HBox heightBox = createSettingRow("Height", String.format("%.1f cm", currentUser.getHeight()), true);
        heightBox.setOnMouseClicked(e -> showEditProfileDialog());

        // Profile actions
        HBox changePhotoBox = createActionSetting("Change Profile Photo", "Change", null);
        HBox editProfileBox = createActionSetting("Edit Profile", "Edit", null);

        // Adicionar ação ao botão "Edit" dentro do HBox
        if (editProfileBox.getChildren().size() > 1 && editProfileBox.getChildren().get(1) instanceof Button) {
            Button editBtn = (Button) editProfileBox.getChildren().get(1);
            editBtn.setOnAction(e -> showEditProfileDialog());
        }

        content.getChildren().addAll(usernameBox, weightBox, heightBox, changePhotoBox, editProfileBox);
        return content;
    }

    private void refreshUI() {
        if (this.getChildren().size() > 1) {
            ScrollPane newContent = createContentArea();
            this.getChildren().set(1, newContent);
            VBox.setVgrow(newContent, Priority.ALWAYS);
        }
    }

    /**
     * ATUALIZADO: Diálogo para editar Perfil (Username, Peso e Altura)
     */
    private void showEditProfileDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Edit Profile");
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox dialogContent = new VBox(15);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setStyle("-fx-background-color: white;");
        dialogContent.setPrefWidth(350);

        Label titleLabel = new Label("Update Profile");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));

        // --- NOVO: Campo Username ---
        Label usernameLabel = new Label("Username");
        usernameLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextField usernameField = new TextField(currentUser.getUsername());
        usernameField.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");
        // ----------------------------

        // Campo Peso
        Label weightLabel = new Label("Weight (kg)");
        weightLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextField weightField = new TextField(String.valueOf(currentUser.getWeight()));
        weightField.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        // Campo Altura
        Label heightLabel = new Label("Height (cm)");
        heightLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        TextField heightField = new TextField(String.valueOf(currentUser.getHeight()));
        heightField.setStyle("-fx-border-color: " + SECONDARY_COLOR + "; -fx-border-radius: 3;");

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setVisible(false);

        // Botões
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-background-color: " + LIGHT_GRAY + "; -fx-text-fill: " + TEXT_COLOR + "; -fx-cursor: hand;");
        cancelButton.setOnAction(e -> dialog.close());

        Button saveButton = new Button("Save Changes");
        saveButton.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-text-fill: white; -fx-cursor: hand;");

        // Lógica de Salvar
        saveButton.setOnAction(e -> {
            try {
                // Ler valores
                String newUsername = usernameField.getText().trim();
                double newWeight = Double.parseDouble(weightField.getText().replace(",", "."));
                double newHeight = Double.parseDouble(heightField.getText().replace(",", "."));

                // Validações
                if (newUsername.isEmpty()) {
                    errorLabel.setText("Username cannot be empty.");
                    errorLabel.setVisible(true);
                    return;
                }

                if (newWeight <= 0 || newHeight <= 0) {
                    errorLabel.setText("Values must be positive.");
                    errorLabel.setVisible(true);
                    return;
                }

                // 1. Atualizar o objeto em memória
                currentUser.setUsername(newUsername); // Atualiza Username
                currentUser.setWeight(newWeight);
                currentUser.setHeight(newHeight);

                // 2. Persistir no ficheiro (Backend)
                loginController.saveUser(currentUser);

                // 3. Atualizar a UI e fechar
                refreshUI();
                dialog.close();

                System.out.println("Profile updated: " + newUsername + ", " + newWeight + "kg, " + newHeight + "cm");

            } catch (NumberFormatException ex) {
                errorLabel.setText("Invalid number format.");
                errorLabel.setVisible(true);
            } catch (IOException ex) {
                errorLabel.setText("Error saving profile: " + ex.getMessage());
                errorLabel.setVisible(true);
            }
        });

        buttonBox.getChildren().addAll(cancelButton, saveButton);

        dialogContent.getChildren().addAll(
                titleLabel,
                usernameLabel, usernameField, // Adicionado ao layout
                weightLabel, weightField,
                heightLabel, heightField,
                errorLabel,
                buttonBox
        );

        Scene scene = new Scene(dialogContent);
        dialog.setScene(scene);
        dialog.show();
    }

    /**
     * Notification Settings
     */
    private VBox createNotificationSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        // Enable/Disable Notifications
        HBox enableNotificationsBox = createToggleSetting(
                "Enable Workout Reminders",
                currentUser.isNotificationsEnabled(),
                (ToggleSwitch toggle) -> {
                    currentUser.setNotificationsEnabled(toggle.isSelected());
                    saveUser("Notifications enabled state updated.");
                }
        );

        // Set reminder time
        HBox reminderTimeBox = createEditableSettingRow(
                "Reminder Time Before Workout",
                String.valueOf(currentUser.getNotificationReminderMinutes()) + " minutes",
                String.valueOf(currentUser.getNotificationReminderMinutes()),
                "minutes",
                (newValue) -> {
                    try {
                        int minutes = Integer.parseInt(newValue.trim());
                        if (minutes >= 5 && minutes <= 120) {
                            currentUser.setNotificationReminderMinutes(minutes);
                            saveUser("Reminder minutes updated to " + minutes);
                        } else {
                            Alert alert = new Alert(Alert.AlertType.ERROR);
                            alert.setTitle("Input Error");
                            alert.setHeaderText(null);
                            alert.setContentText("Reminder time must be between 5 and 120 minutes.");
                            alert.showAndWait();
                        }
                    } catch (NumberFormatException e) {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Input Error");
                        alert.setHeaderText(null);
                        alert.setContentText("Please enter a valid number for minutes.");
                        alert.showAndWait();
                    }
                }
        );

        HBox soundBox = createToggleSetting("Notification Sound", true, null);
        HBox vibrationBox = createToggleSetting("Vibration", true, null);

        content.getChildren().addAll(enableNotificationsBox, reminderTimeBox, soundBox, vibrationBox);
        return content;
    }

    /**
     * Appearance Settings - Persistent
     */
    private VBox createAppearanceSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        // 1. Theme Setting
        HBox themeBox = createCyclableSettingRow(
                "Theme",
                currentUser.getTheme(),
                (currentVal) -> {
                    String newVal = currentVal.equals("Light") ? "Dark" : "Light";
                    currentUser.setTheme(newVal);
                    saveUser("Theme updated to " + newVal);
                    return newVal;
                }
        );

        HBox languageBox = createSettingRow("Language", "English", true);

        // 2. Measurement Unit Setting
        HBox unitsBox = createCyclableSettingRow(
                "Measurement Units",
                currentUser.getMeasurementUnit(),
                (currentVal) -> {
                    String newVal = currentVal.equals("Metric") ? "Imperial" : "Metric";
                    currentUser.setMeasurementUnit(newVal);
                    saveUser("Units updated to " + newVal);
                    return newVal;
                }
        );

        content.getChildren().addAll(themeBox, languageBox, unitsBox);
        return content;
    }

    /**
     * Data Settings
     */
    private VBox createDataSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        HBox analyticsBox = createToggleSetting("Share Analytics", false, null);
        HBox backupBox = createToggleSetting("Auto Backup", true, null);

        HBox exportBox = createActionSetting("Export All Data", "Export", null);

        // Reset All Data button
        HBox resetBox = createActionSetting("Reset All Data", "Reset", e -> handleResetData());

        // Delete Account button
        HBox deleteBox = createActionSetting("Delete Account", "Delete", e -> handleDeleteAccount());

        Button deleteBtn = (Button) deleteBox.getChildren().get(1);

        deleteBtn.setStyle("-fx-background-color: " + DELETE_COLOR + "; -fx-text-fill: white; -fx-padding: 5 12; -fx-background-radius: 15; -fx-cursor: hand;");
        deleteBtn.setOnMouseEntered(ev -> deleteBtn.setStyle("-fx-background-color: #D32F2F; -fx-text-fill: white; -fx-padding: 5 12; -fx-background-radius: 15; -fx-cursor: hand;"));
        deleteBtn.setOnMouseExited(ev -> deleteBtn.setStyle("-fx-background-color: " + DELETE_COLOR + "; -fx-text-fill: white; -fx-padding: 5 12; -fx-background-radius: 15; -fx-cursor: hand;"));

        content.getChildren().addAll(analyticsBox, backupBox, exportBox, resetBox, deleteBox);
        return content;
    }

    /**
     * About Section
     */
    private VBox createAboutSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        HBox versionBox = createSettingRow("App Version", "1.0.0", false);
        HBox helpBox = createActionSetting("Help & Support", "Contact", null);
        HBox privacyBox = createActionSetting("Privacy Policy", "View", null);
        HBox termsBox = createActionSetting("Terms of Service", "View", null);

        content.getChildren().addAll(versionBox, helpBox, privacyBox, termsBox);
        return content;
    }

    private void handleResetData() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Reset All Data");
        alert.setHeaderText("Are you sure you want to reset all your data?");
        alert.setContentText("This will clear all workouts and goals. This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            calendarController.clearAllWorkouts();
            goalController.clearAllGoals();
            statisticsController.recalculateStatistics();

            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Success");
            success.setHeaderText(null);
            success.setContentText("All workout and goal data has been reset.");
            success.showAndWait();
        }
    }

    private void handleDeleteAccount() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Delete Account");
        alert.setHeaderText("Delete your account permanently?");
        alert.setContentText("This will delete your account and ALL associated data files. This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                loginController.deleteUser(currentUser);
                if (onLogout != null) {
                    onLogout.run();
                }
            } catch (IOException ex) {
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("Error");
                error.setHeaderText("Could not delete account");
                error.setContentText(ex.getMessage());
                error.showAndWait();
            }
        }
    }

    private HBox createSettingRow(String label, String value, boolean clickable) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 0, 8, 0));

        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setTextFill(Color.web(TEXT_COLOR));
        nameLabel.setPrefWidth(180);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", 13));
        valueLabel.setTextFill(Color.web("#666"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        if (clickable) {
            Label arrowLabel = new Label("›");
            arrowLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
            arrowLabel.setTextFill(Color.web("#999"));
            row.getChildren().addAll(nameLabel, spacer, valueLabel, arrowLabel);
            row.setOnMouseClicked(e -> System.out.println("Clicked on " + label));
        } else {
            row.getChildren().addAll(nameLabel, spacer, valueLabel);
        }

        if (clickable) {
            row.setStyle("-fx-cursor: hand;");
            row.setOnMouseEntered(e ->
                    row.setStyle("-fx-background-color: " + LIGHT_GRAY + "; -fx-cursor: hand; -fx-background-radius: 5;")
            );
            row.setOnMouseExited(e ->
                    row.setStyle("-fx-background-color: transparent; -fx-cursor: hand;")
            );
        }

        return row;
    }

    private HBox createCyclableSettingRow(String label, String initialValue, java.util.function.Function<String, String> onCycle) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 0, 8, 0));

        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setTextFill(Color.web(TEXT_COLOR));
        nameLabel.setPrefWidth(180);

        Label valueLabel = new Label(initialValue);
        valueLabel.setFont(Font.font("System", 13));
        valueLabel.setTextFill(Color.web("#666"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label arrowLabel = new Label("›");
        arrowLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        arrowLabel.setTextFill(Color.web("#999"));

        row.getChildren().addAll(nameLabel, spacer, valueLabel, arrowLabel);

        row.setStyle("-fx-cursor: hand;");

        row.setOnMouseClicked(e -> {
            String newValue = onCycle.apply(valueLabel.getText());
            valueLabel.setText(newValue);
        });

        row.setOnMouseEntered(e ->
                row.setStyle("-fx-background-color: " + LIGHT_GRAY + "; -fx-cursor: hand; -fx-background-radius: 5;")
        );
        row.setOnMouseExited(e ->
                row.setStyle("-fx-background-color: transparent; -fx-cursor: hand;")
        );

        return row;
    }

    private HBox createEditableSettingRow(String label, String displayValue, String initialValue, String unit, java.util.function.Consumer<String> onSave) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 0, 8, 0));

        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setTextFill(Color.web(TEXT_COLOR));
        nameLabel.setPrefWidth(180);

        Label valueLabel = new Label(displayValue);
        valueLabel.setFont(Font.font("System", 13));
        valueLabel.setTextFill(Color.web("#666"));

        final Label finalValueLabel = valueLabel;

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label arrowLabel = new Label("›");
        arrowLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        arrowLabel.setTextFill(Color.web("#999"));

        row.getChildren().addAll(nameLabel, spacer, finalValueLabel, arrowLabel);

        row.setStyle("-fx-cursor: hand;");
        row.setOnMouseClicked(e -> showEditSettingDialog(label, initialValue, unit, (String newValue) -> {
            onSave.accept(newValue);
            finalValueLabel.setText(newValue + " " + unit);
        }));

        row.setOnMouseEntered(e ->
                row.setStyle("-fx-background-color: " + LIGHT_GRAY + "; -fx-cursor: hand; -fx-background-radius: 5;")
        );
        row.setOnMouseExited(e ->
                row.setStyle("-fx-background-color: transparent; -fx-cursor: hand;")
        );

        return row;
    }

    private void showEditSettingDialog(String title, String initialValue, String unit, java.util.function.Consumer<String> onSave) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Edit " + title);
        dialog.setHeaderText("Set a new value for " + title);

        TextField inputField = new TextField(initialValue);
        inputField.setPromptText("Enter new value in " + unit);

        Label unitLabel = new Label(unit);
        HBox content = new HBox(10, inputField, unitLabel);
        content.setAlignment(Pos.CENTER_LEFT);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                return inputField.getText();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(onSave);
    }

    private HBox createToggleSetting(String label, boolean enabled, java.util.function.Consumer<ToggleSwitch> onToggle) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 0, 8, 0));

        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setTextFill(Color.web(TEXT_COLOR));
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        ToggleSwitch toggle = new ToggleSwitch(enabled);

        if (onToggle != null) {
            toggle.selectedProperty().addListener((obs, oldVal, newVal) -> onToggle.accept(toggle));
        }

        row.getChildren().addAll(nameLabel, toggle);
        return row;
    }

    private HBox createActionSetting(String label, String actionText, javafx.event.EventHandler<javafx.scene.input.MouseEvent> action) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 0, 8, 0));

        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setTextFill(Color.web(TEXT_COLOR));
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        Button actionBtn = new Button(actionText);
        actionBtn.setFont(Font.font("System", 12));
        actionBtn.setStyle(
                "-fx-background-color: " + LIGHT_GRAY + ";" +
                        "-fx-text-fill: " + TEXT_COLOR + ";" +
                        "-fx-padding: 5 12;" +
                        "-fx-background-radius: 15;" +
                        "-fx-cursor: hand;"
        );

        if (action != null) {
            actionBtn.setOnMouseClicked(action);
        }

        actionBtn.setOnMouseEntered(e ->
                actionBtn.setStyle(
                        "-fx-background-color: " + SECONDARY_COLOR + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-padding: 5 12;" +
                                "-fx-background-radius: 15;" +
                                "-fx-cursor: hand;"
                )
        );
        actionBtn.setOnMouseExited(e ->
                actionBtn.setStyle(
                        "-fx-background-color: " + LIGHT_GRAY + ";" +
                                "-fx-text-fill: " + TEXT_COLOR + ";" +
                                "-fx-padding: 5 12;" +
                                "-fx-background-radius: 15;" +
                                "-fx-cursor: hand;"
                )
        );

        row.getChildren().addAll(nameLabel, actionBtn);
        return row;
    }

    private static class ToggleSwitch extends CheckBox {
        private static final String SECONDARY_COLOR = "#2196F3";
        public ToggleSwitch(boolean enabled) {
            setSelected(enabled);
            setStyle(
                    "-fx-background-color: #ccc;" +
                            "-fx-background-radius: 15;" +
                            "-fx-padding: 2;" +
                            "-fx-min-width: 50;" +
                            "-fx-min-height: 25;"
            );

            selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    setStyle(
                            "-fx-background-color: " + SECONDARY_COLOR + ";" +
                                    "-fx-background-radius: 15;" +
                                    "-fx-padding: 2;" +
                                    "-fx-min-width: 50;" +
                                    "-fx-min-height: 25;"
                    );
                } else {
                    setStyle(
                            "-fx-background-color: #ccc;" +
                                    "-fx-background-radius: 15;" +
                                    "-fx-padding: 2;" +
                                    "-fx-min-width: 50;" +
                                    "-fx-min-height: 25;"
                    );
                }
            });
        }
    }
}