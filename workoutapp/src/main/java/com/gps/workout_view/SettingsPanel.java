package com.gps.workout_view;

import com.gps.workout_controller.LoginController;
import com.gps.workout_data.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
// --- IMPORTS EM FALTA ADICIONADOS AQUI ---
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.stage.Modality;
// -----------------------------------------
import java.io.IOException;

/**
 * Task 31 - Settings Panel Skeleton
 */
public class SettingsPanel extends VBox {

    // Color scheme - Same as ExerciseLibraryPanel
    private static final String PRIMARY_COLOR = "#FFFFFF";
    private static final String SECONDARY_COLOR = "#2196F3";
    private static final String ACCENT_COLOR = "#1976D2";
    private static final String TEXT_COLOR = "#212121";
    private static final String LIGHT_GRAY = "#F5F5F5";

    // --- ADDED/MODIFIED FIELDS ---
    private final User currentUser;
    private final LoginController loginController;
    // -----------------------------

    // MODIFIED CONSTRUCTOR: Now accepts User and LoginController
    public SettingsPanel(User currentUser, LoginController loginController) {
        this.currentUser = currentUser;
        this.loginController = loginController;

        // Mobile-optimized spacing and padding
        this.setSpacing(0);
        this.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        // Header (following ExerciseLibraryPanel pattern)
        VBox header = createHeader();

        // Content area with scroll for mobile
        ScrollPane contentScroll = createContentArea();

        this.getChildren().addAll(header, contentScroll);
        VBox.setVgrow(contentScroll, Priority.ALWAYS);
    }

    /**
     * Header - Same pattern as ExerciseLibraryPanel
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
     * Content Area - Mobile scrollable content
     */
    private ScrollPane createContentArea() {
        VBox contentContainer = new VBox(15);
        contentContainer.setPadding(new Insets(20));
        contentContainer.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        // Settings sections - Profile first, then other settings
        VBox profileSection = createSettingsSection(
                "Profile",
                "Edit your personal information and profile",
                createProfileSettingsContent()
        );

        // US10: Notification Settings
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
     * Settings Section Template - Following ExerciseLibraryPanel fieldBox pattern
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

        // Separator - Same as ExerciseLibraryPanel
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
                // In a real app, show an error alert here.
            }
        }
    }
    // ----------------------------------------


    /**
     * Profile Settings - User profile editing (ATUALIZADO)
     */
    private VBox createProfileSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        // Username (Apenas leitura)
        HBox usernameBox = createSettingRow("Username", currentUser.getUsername(), false);

        // Peso (Weight) - Com dados reais
        HBox weightBox = createSettingRow("Weight", String.format("%.1f kg", currentUser.getWeight()), true);
        weightBox.setOnMouseClicked(e -> showEditProfileDialog());

        // Altura (Height) - Com dados reais
        HBox heightBox = createSettingRow("Height", String.format("%.1f cm", currentUser.getHeight()), true);
        heightBox.setOnMouseClicked(e -> showEditProfileDialog());

        // Profile actions
        HBox changePhotoBox = createActionSetting("Change Profile Photo", "Change");

        // Botão Edit Profile
        HBox editProfileBox = createActionSetting("Edit Profile", "Edit");

        // Adicionar ação ao botão "Edit" dentro do HBox
        if (editProfileBox.getChildren().size() > 1 && editProfileBox.getChildren().get(1) instanceof Button) {
            Button editBtn = (Button) editProfileBox.getChildren().get(1);
            editBtn.setOnAction(e -> showEditProfileDialog());
        }

        content.getChildren().addAll(usernameBox, weightBox, heightBox, changePhotoBox, editProfileBox);
        return content;
    }

    private void refreshUI() {
        // O índice 1 corresponde ao ScrollPane adicionado no construtor (0 é o header)
        if (this.getChildren().size() > 1) {
            ScrollPane newContent = createContentArea();
            this.getChildren().set(1, newContent);
            // Re-aplicar Vgrow para garantir que ocupa o espaço todo
            VBox.setVgrow(newContent, Priority.ALWAYS);
        }
    }

    /**
     * Mostra o diálogo para editar o perfil (Peso e Altura).
     * Inclui a lógica de persistência (US16).
     */
    private void showEditProfileDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Edit Profile");
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox dialogContent = new VBox(15);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setStyle("-fx-background-color: white;");
        dialogContent.setPrefWidth(350);

        Label titleLabel = new Label("Update Body Metrics");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));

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

        // Lógica de Salvar (Passo 3 integrado aqui)
        saveButton.setOnAction(e -> {
            try {
                double newWeight = Double.parseDouble(weightField.getText().replace(",", "."));
                double newHeight = Double.parseDouble(heightField.getText().replace(",", "."));

                if (newWeight <= 0 || newHeight <= 0) {
                    errorLabel.setText("Values must be positive.");
                    errorLabel.setVisible(true);
                    return;
                }

                // 1. Atualizar o objeto em memória
                currentUser.setWeight(newWeight);
                currentUser.setHeight(newHeight);

                // 2. Persistir no ficheiro (Backend)
                loginController.saveUser(currentUser);

                // 3. Atualizar a UI e fechar
                refreshUI();
                dialog.close();

                System.out.println("Profile updated: " + newWeight + "kg, " + newHeight + "cm");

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
     * Notification Settings - Implements AC 1 (Enable/Disable) and AC 6 (Reminder Time)
     */
    private VBox createNotificationSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        // AC 1: Enable/Disable Notifications
        HBox enableNotificationsBox = createToggleSetting(
                "Enable Workout Reminders",
                currentUser.isNotificationsEnabled(), // Load current state
                (ToggleSwitch toggle) -> {
                    currentUser.setNotificationsEnabled(toggle.isSelected());
                    saveUser("Notifications enabled state updated."); // AC 5: Setting persists
                }
        );

        // AC 6 (partial): Set reminder time
        // The display value must be dynamically fetched and updated
        HBox reminderTimeBox = createEditableSettingRow(
                "Reminder Time Before Workout",
                String.valueOf(currentUser.getNotificationReminderMinutes()) + " minutes",
                String.valueOf(currentUser.getNotificationReminderMinutes()),
                "minutes",
                (newValue) -> {
                    try {
                        int minutes = Integer.parseInt(newValue.trim());
                        if (minutes >= 5 && minutes <= 120) { // Set reasonable bounds
                            currentUser.setNotificationReminderMinutes(minutes);
                            saveUser("Reminder minutes updated to " + minutes); // AC 5: Setting persists
                        } else {
                            // Show error message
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
     * Appearance Settings - Global UI preferences
     */
    private VBox createAppearanceSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        HBox themeBox = createSettingRow("Theme", "Light", true);
        HBox languageBox = createSettingRow("Language", "English", true);
        HBox unitsBox = createSettingRow("Measurement Units", "Metric", true);

        content.getChildren().addAll(themeBox, languageBox, unitsBox);
        return content;
    }

    /**
     * Data Settings - Privacy and data management
     */
    private VBox createDataSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        HBox analyticsBox = createToggleSetting("Share Analytics", false, null);
        HBox backupBox = createToggleSetting("Auto Backup", true, null);
        HBox exportBox = createActionSetting("Export All Data", "Export");
        HBox resetBox = createActionSetting("Reset All Data", "Reset");

        content.getChildren().addAll(analyticsBox, backupBox, exportBox, resetBox);
        return content;
    }

    /**
     * About Section - App info and support
     */
    private VBox createAboutSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        HBox versionBox = createSettingRow("App Version", "1.0.0", false);
        HBox helpBox = createActionSetting("Help & Support", "Contact");
        HBox privacyBox = createActionSetting("Privacy Policy", "View");
        HBox termsBox = createActionSetting("Terms of Service", "View");

        content.getChildren().addAll(versionBox, helpBox, privacyBox, termsBox);
        return content;
    }

    /**
     * Setting Row with value - Similar to ExerciseLibraryPanel fieldBox
     */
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

        // Click indicator (like mobile settings)
        if (clickable) {
            Label arrowLabel = new Label("›");
            arrowLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
            arrowLabel.setTextFill(Color.web("#999"));
            row.getChildren().addAll(nameLabel, spacer, valueLabel, arrowLabel);

            // Placeholder click action (only for non-editable rows)
            row.setOnMouseClicked(e -> System.out.println("Clicked on " + label));
        } else {
            row.getChildren().addAll(nameLabel, spacer, valueLabel);
        }

        // Mobile touch feedback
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

    /**
     * Custom row for reminder time setting, allowing direct editing (simulated via dialog)
     */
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

        // This label will be updated by the dialog callback
        final Label finalValueLabel = valueLabel;

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label arrowLabel = new Label("›");
        arrowLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        arrowLabel.setTextFill(Color.web("#999"));

        row.getChildren().addAll(nameLabel, spacer, finalValueLabel, arrowLabel);

        // Click handler to open editing dialog
        row.setStyle("-fx-cursor: hand;");
        row.setOnMouseClicked(e -> showEditSettingDialog(label, initialValue, unit, (String newValue) -> {
            onSave.accept(newValue);
            // Update the displayed value after successful save
            finalValueLabel.setText(newValue + " " + unit);
        }));

        // Mobile touch feedback
        row.setOnMouseEntered(e ->
                row.setStyle("-fx-background-color: " + LIGHT_GRAY + "; -fx-cursor: hand; -fx-background-radius: 5;")
        );
        row.setOnMouseExited(e ->
                row.setStyle("-fx-background-color: transparent; -fx-cursor: hand;")
        );

        return row;
    }

    /**
     * Helper to show a generic setting edit dialog (used for reminder time)
     */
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

    /**
     * Toggle Setting - Mobile switch style with action handler.
     */
    private HBox createToggleSetting(String label, boolean enabled, java.util.function.Consumer<ToggleSwitch> onToggle) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 0, 8, 0));

        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setTextFill(Color.web(TEXT_COLOR));
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        ToggleSwitch toggle = new ToggleSwitch(enabled);

        // Add action listener
        if (onToggle != null) {
            toggle.selectedProperty().addListener((obs, oldVal, newVal) -> onToggle.accept(toggle));
        }

        row.getChildren().addAll(nameLabel, toggle);
        return row;
    }

    /**
     * Action Setting - Button style
     */
    private HBox createActionSetting(String label, String actionText) {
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

    /**
     * Custom Toggle Switch for mobile appearance
     */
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

            // Selected state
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