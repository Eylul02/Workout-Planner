package com.gps.workout_view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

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

    public SettingsPanel() {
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

    /**
     * Profile Settings - User profile editing
     */
    private VBox createProfileSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        // User profile information
        HBox nameBox = createSettingRow("Full Name", "John Doe", true);
        HBox emailBox = createSettingRow("Email", "john@example.com", true);
        HBox usernameBox = createSettingRow("Username", "johndoe", true);

        // Profile actions
        HBox changePhotoBox = createActionSetting("Change Profile Photo", "Change");
        HBox editProfileBox = createActionSetting("Edit Profile", "Edit");

        content.getChildren().addAll(nameBox, emailBox, usernameBox, changePhotoBox, editProfileBox);
        return content;
    }

    /**
     * Notification Settings - Foundation for US10
     * This makes sense because notifications are global, not per-workout
     */
    private VBox createNotificationSettingsContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10, 0, 0, 0));

        HBox enableNotificationsBox = createToggleSetting("Enable Notifications", true);
        HBox reminderTimeBox = createSettingRow("Reminder Time", "30 minutes before", true);
        HBox soundBox = createToggleSetting("Notification Sound", true);
        HBox vibrationBox = createToggleSetting("Vibration", true);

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

        HBox analyticsBox = createToggleSetting("Share Analytics", false);
        HBox backupBox = createToggleSetting("Auto Backup", true);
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
     * Toggle Setting - Mobile switch style
     */
    private HBox createToggleSetting(String label, boolean enabled) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 0, 8, 0));

        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setTextFill(Color.web(TEXT_COLOR));
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        ToggleSwitch toggle = new ToggleSwitch(enabled);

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