package com.fityatra;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javafx.scene.image.ImageView;



public class App extends Application {

    private final String DB_URL = "jdbc:mysql://localhost:3306/fityatra";
    private final String DB_USER = "root";
    private final String DB_PASSWORD = "ritesh@123";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("FitYatra - User Registration");

        // Left Side Navbar
        VBox navbar = createNavbar();

        // Right Side content area
        StackPane contentArea = new StackPane();

        // Horizontal layout: navbar + content
        HBox mainLayout = new HBox();
        mainLayout.getChildren().addAll(navbar, contentArea);
        HBox.setHgrow(contentArea, Priority.ALWAYS);

        Scene scene = new Scene(mainLayout, 1000, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Show registration page by default
        loadBMICalculatorPage(contentArea);
    }

    private VBox createNavbar() {
        VBox navbar = new VBox(10);
        navbar.setPadding(new Insets(10));
        navbar.setStyle("-fx-background-color: #2c3e50;");
        navbar.setPrefWidth(200); // fixed width for uniform size

        Image logoImage = new Image(getClass().getResourceAsStream("logo1.png")); 
    ImageView logoView = new ImageView(logoImage);
    logoView.setFitWidth(150);
    logoView.setPreserveRatio(true);
    logoView.setSmooth(true);

    // Center align karo logo
    VBox.setMargin(logoView, new Insets(10, 30, 10, 30)); // bottom margin for spacing
    navbar.getChildren().add(logoView);

        String[] btnNames = { "BMI Calculator", "Guidance", "Six Pack", "Register", "Show Daily Routine", "Daily Routine", "Graph" };

        for (String name : btnNames) {
            Button btn = createButton(name);
            switch (name) {
                case "BMI Calculator" -> btn.setOnAction(e -> loadBMICalculatorPage(
                        (StackPane) ((HBox) btn.getParent().getParent()).getChildren().get(1)));
                case "Guidance" -> btn.setOnAction(
                        e -> loadGuidancePage((StackPane) ((HBox) btn.getParent().getParent()).getChildren().get(1)));
                case "Six Pack" -> btn.setOnAction(
                        e -> loadSixPackPage((StackPane) ((HBox) btn.getParent().getParent()).getChildren().get(1)));
                case "Register" -> btn.setOnAction(
                        e -> loadRegisterPage((StackPane) ((HBox) btn.getParent().getParent()).getChildren().get(1)));
                case "Show Daily Routine" -> btn.setOnAction(
                        e -> loadLoginPage((StackPane) ((HBox) btn.getParent().getParent()).getChildren().get(1)));
                case "Daily Routine" -> btn.setOnAction(e -> loadDailyRoutinePage(
                        (StackPane) ((HBox) btn.getParent().getParent()).getChildren().get(1)));
                case "Graph" -> btn.setOnAction(
                        e -> getGraphPage((StackPane) ((HBox) btn.getParent().getParent()).getChildren().get(1)));
            }
            navbar.getChildren().add(btn);
        }

        return navbar;
    }

    private Button createButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE); // Full width
        button.setStyle("-fx-font-size: 14px; -fx-text-fill: white; -fx-background-color: #34495e; "
                + "-fx-border-color: #2980b9; -fx-padding: 10px;");
        return button;
    }

    private void loadRegisterPage(StackPane contentArea) {
        HBox pageLayout = new HBox();
        pageLayout.setPadding(new Insets(30));
        pageLayout.setSpacing(40);

        VBox formLayout = new VBox(12);
        formLayout.setAlignment(Pos.CENTER_LEFT);
        formLayout.setPadding(new Insets(20));
        formLayout.setStyle("-fx-background-color: #ecf0f1; -fx-border-radius: 10px;");
        formLayout.setPrefWidth(400);

        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();
        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        Label emailLabel = new Label("Email:");
        TextField emailField = new TextField();
        Label ageLabel = new Label("Age:");
        TextField ageField = new TextField();
        Label genderLabel = new Label("Gender:");
        ComboBox<String> genderComboBox = new ComboBox<>();
        genderComboBox.getItems().addAll("Male", "Female", "Other");
        genderComboBox.setPromptText("Select");

        Button registerButton = new Button("Register");
        Label statusLabel = new Label();

        registerButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            String email = emailField.getText().trim();
            String ageText = ageField.getText().trim();
            String gender = genderComboBox.getValue();

            if (username.isEmpty() || password.isEmpty() || email.isEmpty() || ageText.isEmpty() || gender == null) {
                statusLabel.setText("Please fill all fields!");
                return;
            }

            try {
                int age = Integer.parseInt(ageText);
                Timestamp createdAt = Timestamp.valueOf(LocalDateTime.now());

                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                    String sql = "INSERT INTO register (username, password, email, age, gender, created_at) VALUES (?, ?, ?, ?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, username);
                    stmt.setString(2, password);
                    stmt.setString(3, email);
                    stmt.setInt(4, age);
                    stmt.setString(5, gender);
                    stmt.setTimestamp(6, createdAt);

                    int rowsInserted = stmt.executeUpdate();
                    if (rowsInserted > 0) {
                        statusLabel.setText("Registration successful!");
                        usernameField.clear();
                        passwordField.clear();
                        emailField.clear();
                        ageField.clear();
                        genderComboBox.setValue(null);
                    } else {
                        statusLabel.setText("Failed to register.");
                    }
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("Age must be a number.");
            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        formLayout.getChildren().addAll(usernameLabel, usernameField, passwordLabel, passwordField, emailLabel,
                emailField, ageLabel, ageField, genderLabel, genderComboBox, registerButton, statusLabel);

        pageLayout.getChildren().add(formLayout);
        contentArea.getChildren().setAll(pageLayout);
    }

    private void loadBMICalculatorPage(StackPane contentArea) {
        VBox bmiLayout = new VBox(20);
        bmiLayout.setPadding(new Insets(40));
        bmiLayout.setAlignment(Pos.CENTER);
        bmiLayout.setStyle("-fx-background-color: #f0f8ff;");

        Label heading = new Label("BMI Calculator");
        heading.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        formBox.setStyle(
                "-fx-background-color: #ffffff; -fx-padding: 30px; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label heightLabel = new Label("Height (in Feet):");
        heightLabel.setStyle("-fx-font-size: 14px;");
        TextField heightField = new TextField();
        heightField.setPromptText("Enter your height");
        heightField.setMaxWidth(250);

        Label weightLabel = new Label("Weight (in kg):");
        weightLabel.setStyle("-fx-font-size: 14px;");
        TextField weightField = new TextField();
        weightField.setPromptText("Enter your weight");
        weightField.setMaxWidth(250);

        Button calculateBtn = new Button("Calculate BMI");
        calculateBtn.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10px 20px; -fx-background-radius: 5px;");
        Label resultLabel = new Label();
        resultLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        calculateBtn.setOnAction(e -> {
      try {
    // Height input in feet
    double heightFeet = Double.parseDouble(heightField.getText().trim());

    // Convert feet to meters
    double heightMeters = heightFeet * 0.3048;  // 1 foot = 0.3048 meter

    // Get weight in kg
    double weightKg = Double.parseDouble(weightField.getText().trim());

    // Calculate BMI
    double bmi = weightKg / (heightMeters * heightMeters);

    // Determine category
    String category;
    if (bmi < 18.5)
        category = "Underweight";
    else if (bmi < 24.9)
        category = "Normal weight";
    else if (bmi < 29.9)
        category = "Overweight";
    else
        category = "Obese";

    // Display result
    resultLabel.setText(String.format("Your BMI is %.2f (%s)", bmi, category));
} catch (NumberFormatException ex) {
    resultLabel.setText("Please enter valid numbers.");
}

        });

        formBox.getChildren().addAll(heightLabel, heightField, weightLabel, weightField, calculateBtn, resultLabel);

        bmiLayout.getChildren().addAll(heading, formBox);
        contentArea.getChildren().setAll(bmiLayout);
    }

    private void loadGuidancePage(StackPane contentArea) {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #e0f7fa, #ffffff);");

        Label titleLabel = new Label("BMI Guidance");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#00796B"));

        TextField bmiField = new TextField();
        bmiField.setPromptText("Enter your BMI (e.g. 24.5)");
        bmiField.setFont(Font.font("Segoe UI", 14));
        bmiField.setMaxWidth(250);
        bmiField.setStyle(
                "-fx-background-radius: 10; -fx-border-radius: 10; -fx-border-color: #00796B; -fx-padding: 8 12;");

        Button getGuidanceButton = new Button("Get Guidance");
        getGuidanceButton.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        getGuidanceButton.setStyle(
                "-fx-background-color: #00796B; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 15; " +
                        "-fx-cursor: hand;");
        getGuidanceButton.setPrefWidth(150);

        Label bmiResultLabel = new Label();
        bmiResultLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 18));
        bmiResultLabel.setTextFill(Color.web("#004D40"));
        bmiResultLabel.setWrapText(true);

        Label workoutLabel = new Label();
        workoutLabel.setFont(Font.font("Segoe UI", 14));
        workoutLabel.setTextFill(Color.web("#00695C"));
        workoutLabel.setWrapText(true);
        workoutLabel.setMaxWidth(480);
        workoutLabel.setStyle("-fx-background-color: #B2DFDB; -fx-padding: 12; -fx-background-radius: 10;");

        Label dietLabel = new Label();
        dietLabel.setFont(Font.font("Segoe UI", 14));
        dietLabel.setTextFill(Color.web("#004D40"));
        dietLabel.setWrapText(true);
        dietLabel.setMaxWidth(480);
        dietLabel.setStyle("-fx-background-color: #C8E6C9; -fx-padding: 12; -fx-background-radius: 10;");

        Label avoidLabel = new Label();
        avoidLabel.setFont(Font.font("Segoe UI", 14));
        avoidLabel.setTextFill(Color.web("#BF360C"));
        avoidLabel.setWrapText(true);
        avoidLabel.setMaxWidth(480);
        avoidLabel.setStyle("-fx-background-color: #FFCCBC; -fx-padding: 12; -fx-background-radius: 10;");

        getGuidanceButton.setOnAction(e -> {
            try {
                float bmi = Float.parseFloat(bmiField.getText());

                String category;
                if (bmi < 18.5) {
                    category = "Underweight";
                } else if (bmi >= 18.5 && bmi < 25) {
                    category = "Normal";
                } else if (bmi >= 25 && bmi < 30) {
                    category = "Overweight";
                } else if (bmi >= 30 && bmi < 35) {
                    category = "Obese Class 1";
                } else if (bmi >= 35 && bmi < 40) {
                    category = "Obese Class 2";
                } else {
                    category = "Morbidly Obese";
                }

                bmiResultLabel.setText(String.format("Your BMI: %.2f (%s)", bmi, category));

                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                    String query = "SELECT gym_workout_routine, diet_plan, avoid_list FROM bmi_guidance WHERE LOWER(bmi_category) LIKE ?";
                    PreparedStatement stmt = conn.prepareStatement(query);
                    stmt.setString(1, "%" + category.toLowerCase() + "%");
                    ResultSet rs = stmt.executeQuery();

                    if (rs.next()) {
                        String workout = rs.getString("gym_workout_routine");
                        String diet = rs.getString("diet_plan");
                        String avoid = rs.getString("avoid_list");

                        workoutLabel.setText("🏋️ Workout Routine:\n" + workout);
                        dietLabel.setText("🍽️ Diet Plan:\n" + diet);
                        avoidLabel.setText("❌ Avoid List:\n" + avoid);
                    } else {
                        workoutLabel.setText("No data found for BMI category: " + category);
                        dietLabel.setText("");
                        avoidLabel.setText("");
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    workoutLabel.setText("Database Error: " + ex.getMessage());
                    dietLabel.setText("");
                    avoidLabel.setText("");
                }

            } catch (NumberFormatException ex) {
                bmiResultLabel.setText("Invalid BMI. Please enter a valid number.");
                workoutLabel.setText("");
                dietLabel.setText("");
                avoidLabel.setText("");
            }
        });

        layout.getChildren().addAll(
                titleLabel,
                new Label("Enter your BMI:"), bmiField,
                getGuidanceButton,
                bmiResultLabel,
                workoutLabel,
                dietLabel,
                avoidLabel);

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent;");
        contentArea.getChildren().setAll(scrollPane);
    }

    private void loadSixPackPage(StackPane contentArea) {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle("-fx-background-color: linear-gradient(to bottom, #fff3e0, #ffffff);");

        Label titleLabel = new Label("Six Pack Guidance");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#EF6C00"));

        TextField bmiField = new TextField();
        bmiField.setPromptText("Enter your BMI (e.g. 24.5)");
        bmiField.setFont(Font.font("Segoe UI", 14));
        bmiField.setMaxWidth(250);
        bmiField.setStyle(
                "-fx-background-radius: 10; -fx-border-radius: 10; -fx-border-color: #EF6C00; -fx-padding: 8 12;");

        Button getGuidanceButton = new Button("Get Guidance");
        getGuidanceButton.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        getGuidanceButton.setStyle(
                "-fx-background-color: #EF6C00; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 15; " +
                        "-fx-cursor: hand;");
        getGuidanceButton.setPrefWidth(150);

        Label bmiResultLabel = new Label();
        bmiResultLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 18));
        bmiResultLabel.setTextFill(Color.web("#E65100"));
        bmiResultLabel.setWrapText(true);

        Label workoutLabel = new Label();
        workoutLabel.setFont(Font.font("Segoe UI", 14));
        workoutLabel.setTextFill(Color.web("#BF360C"));
        workoutLabel.setWrapText(true);
        workoutLabel.setMaxWidth(480);
        workoutLabel.setStyle("-fx-background-color: #FFCCBC; -fx-padding: 12; -fx-background-radius: 10;");

        Label dietLabel = new Label();
        dietLabel.setFont(Font.font("Segoe UI", 14));
        dietLabel.setTextFill(Color.web("#D84315"));
        dietLabel.setWrapText(true);
        dietLabel.setMaxWidth(480);
        dietLabel.setStyle("-fx-background-color: #FFE0B2; -fx-padding: 12; -fx-background-radius: 10;");

        Label avoidLabel = new Label();
        avoidLabel.setFont(Font.font("Segoe UI", 14));
        avoidLabel.setTextFill(Color.web("#BF360C"));
        avoidLabel.setWrapText(true);
        avoidLabel.setMaxWidth(480);
        avoidLabel.setStyle("-fx-background-color: #FFCCBC; -fx-padding: 12; -fx-background-radius: 10;");

        getGuidanceButton.setOnAction(e -> {
            try {
                float bmi = Float.parseFloat(bmiField.getText());

                String category;
                if (bmi < 18.5) {
                    category = "Underweight";
                } else if (bmi >= 18.5 && bmi < 25) {
                    category = "Normal";
                } else if (bmi >= 25 && bmi < 30) {
                    category = "Overweight";
                } else if (bmi >= 30 && bmi < 35) {
                    category = "Obese Class 1";
                } else if (bmi >= 35 && bmi < 40) {
                    category = "Obese Class 2";
                } else {
                    category = "Morbidly Obese";
                }

                bmiResultLabel.setText(String.format("Your BMI: %.2f (%s)", bmi, category));

                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                    String query = "SELECT gym_workout_routine, diet_plan, avoid_list FROM six_pack_guidance WHERE LOWER(bmi_category) LIKE ?";
                    PreparedStatement stmt = conn.prepareStatement(query);
                    stmt.setString(1, "%" + category.toLowerCase() + "%");
                    ResultSet rs = stmt.executeQuery();

                    if (rs.next()) {
                        String workout = rs.getString("gym_workout_routine");
                        String diet = rs.getString("diet_plan");
                        String avoid = rs.getString("avoid_list");

                        workoutLabel.setText("🏋️ Workout Routine:\n" + workout);
                        dietLabel.setText("🍽️ Diet Plan:\n" + diet);
                        avoidLabel.setText("❌ Avoid List:\n" + avoid);
                    } else {
                        workoutLabel.setText("No data found for BMI category: " + category);
                        dietLabel.setText("");
                        avoidLabel.setText("");
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    workoutLabel.setText("Database Error: " + ex.getMessage());
                    dietLabel.setText("");
                    avoidLabel.setText("");
                }

            } catch (NumberFormatException ex) {
                bmiResultLabel.setText("Invalid BMI. Please enter a valid number.");
                workoutLabel.setText("");
                dietLabel.setText("");
                avoidLabel.setText("");
            }
        });

        layout.getChildren().addAll(
                titleLabel,
                new Label("Enter your BMI:"), bmiField,
                getGuidanceButton,
                bmiResultLabel,
                workoutLabel,
                dietLabel,
                avoidLabel);

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent;");
        contentArea.getChildren().setAll(scrollPane);
    }

    private void loadLoginPage(StackPane contentArea) {
        HBox pageLayout = new HBox();
        pageLayout.setPadding(new Insets(30));
        pageLayout.setSpacing(40);

        Label heading = new Label("BMI Calculator");
        heading.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        formBox.setStyle(
                "-fx-background-color: #ffffff; -fx-padding: 30px; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        VBox formLayout = new VBox(12);
        formLayout.setAlignment(Pos.CENTER_LEFT);
        formLayout.setPadding(new Insets(20));
        formLayout.setStyle("-fx-background-color: #ecf0f1; -fx-border-radius: 10px;");
        formLayout.setPrefWidth(400);

        // Username field
        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();

        // Password field
        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();

        // Status label to display messages
        Label statusLabel = new Label();

        // Login button
        Button loginButton = new Button("Show Daily Routine");

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            // Input validation
            if (username.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please fill all fields.");
                return;
            }

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                String sql = "SELECT * FROM register WHERE username = ? AND password = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, username);
                stmt.setString(2, password);

                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    // Successful login
                    statusLabel.setText("Login successful!");
                    // You can load the next page here, for example:
                    loadShowRoutinePage(contentArea, username); // Redirect to BMI calculator page
                } else {
                    // Failed login
                    statusLabel.setText("username, or password.");
                }
            } catch (SQLException ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        // Adding all components to formLayout
        formLayout.getChildren().addAll(usernameLabel, usernameField, passwordLabel, passwordField, loginButton,
                statusLabel);

        pageLayout.getChildren().add(formLayout);
        contentArea.getChildren().setAll(pageLayout);
    }

    private void loadDailyRoutinePage(StackPane contentArea) {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);

        VBox formLayout = new VBox(12);
        formLayout.setPadding(new Insets(20));
        formLayout.setStyle("-fx-background-color: #ecf0f1; -fx-border-radius: 10px;");
        formLayout.setAlignment(Pos.TOP_LEFT);
        formLayout.setPrefWidth(500);

        // Existing fields for routine data
        DatePicker datePicker = new DatePicker();
        TextField pushupsField = new TextField();
        TextField squatsField = new TextField();
        TextField cyclingTimeField = new TextField();
        TextField gymTimeField = new TextField();
        TextField sleepField = new TextField();
        ComboBox<String> moodComboBox = new ComboBox<>();
        moodComboBox.getItems().addAll("Happy", "Tired", "Energetic", "Sad", "Neutral");
        moodComboBox.setPromptText("Select Mood");
        TextArea notesArea = new TextArea();

        // New field for username
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter Username");

        Button submitButton = new Button("Save Activity");
        Label statusLabel = new Label();

        submitButton.setOnAction(e -> {
            String enteredUsername = usernameField.getText().trim();

            if (enteredUsername.isEmpty()) {
                statusLabel.setText("Please enter a username.");
                return;
            }

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                String checkUserQuery = "SELECT COUNT(*) FROM register WHERE username = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkUserQuery);
                checkStmt.setString(1, enteredUsername);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next() && rs.getInt(1) > 0) {
                    //  Use current date instead of manual DatePicker
                    LocalDate today = LocalDate.now();

                    String sql = "INSERT INTO user_gym_activity (username, activity_date, pushups, squats, cycling_time_minutes,total_gym_time_minutes,"
                            + "sleep_hours, mood, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, enteredUsername);
                    stmt.setDate(2, Date.valueOf(today)); 
                    stmt.setInt(3, Integer.parseInt(pushupsField.getText()));
                    stmt.setInt(4, Integer.parseInt(squatsField.getText()));
                    stmt.setFloat(5, Float.parseFloat(cyclingTimeField.getText()));
                    stmt.setFloat(6, Float.parseFloat(gymTimeField.getText()));
                    stmt.setFloat(7, Float.parseFloat(sleepField.getText()));
                    stmt.setString(8, moodComboBox.getValue());
                    stmt.setString(9, notesArea.getText());

                    int rows = stmt.executeUpdate();
                    if (rows > 0) {
                        statusLabel.setText("✅ Routine added successfully!");
                        // Clear form fields
                        pushupsField.clear();
                        squatsField.clear();
                        cyclingTimeField.clear();
                        gymTimeField.clear();
                        sleepField.clear();
                        moodComboBox.setValue(null);
                        notesArea.clear();
                        usernameField.clear(); // Also clear username field
                    } else {
                        statusLabel.setText("❌ Failed to save activity.");
                    }
                } else {
                    statusLabel.setText("⚠️ User not registered. Please register first.");
                }
            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        formLayout.getChildren().addAll(
                new Label("Username:"), usernameField, // Added username field
                new Label("Date:"), datePicker,
                new Label("Pushups:"), pushupsField,
                new Label("Squats:"), squatsField,
                new Label("Cycling Time (min):"), cyclingTimeField,
                new Label("Gym Time (min):"), gymTimeField,
                new Label("Sleep (hours):"), sleepField,
                new Label("Mood:"), moodComboBox,
                new Label("Notes:"), notesArea,
                submitButton,
                statusLabel);

        scrollPane.setContent(formLayout);
        contentArea.getChildren().setAll(scrollPane);
    }

    // private void loadShowRoutinePage(StackPane contentArea) {
    // contentArea.getChildren().setAll(new Label("Show Routine Page"));
    // }

    private void loadShowRoutinePage(StackPane contentArea, String username) {
    VBox routineLayout = new VBox(20);
    routineLayout.setPadding(new Insets(30));
    routineLayout.setAlignment(Pos.TOP_CENTER);
    routineLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #e0f7fa, #80deea);");

    Label heading = new Label("📅 Your Gym Routine");
    heading.setStyle(
        "-fx-font-size: 28px; " +
        "-fx-font-weight: bold; " +
        "-fx-text-fill: #006064; " +
        "-fx-effect: dropshadow(one-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);"
    );

    TextArea routineArea = new TextArea();
    routineArea.setPrefSize(650, 450);
    routineArea.setEditable(false);
    routineArea.setStyle(
        "-fx-control-inner-background: #ffffff;" +
        "-fx-font-family: 'Consolas';" +
        "-fx-font-size: 14px;" +
        "-fx-border-color: #00acc1;" +
        "-fx-border-width: 2;" +
        "-fx-border-radius: 8;" +
        "-fx-background-radius: 8;" +
        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 4, 0.5, 0, 2);"
    );

    try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
        String sql = "SELECT * FROM user_gym_activity WHERE username = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, username);

        ResultSet rs = stmt.executeQuery();
        StringBuilder sb = new StringBuilder();
        while (rs.next()) {
            sb.append("📅 Date: ").append(rs.getDate("activity_date")).append("\n");
            sb.append("💪 Pushups: ").append(rs.getInt("pushups")).append("   ");
            sb.append("🏋️ Squats: ").append(rs.getInt("squats")).append("   ");
            sb.append("🚴 Cycling: ").append(rs.getFloat("cycling_time_minutes")).append(" min\n");
            sb.append("⏱️ Total Gym Time: ").append(rs.getFloat("total_gym_time_minutes")).append(" min\n");
            sb.append("😊 Mood: ").append(rs.getString("mood")).append("\n");
            sb.append("📝 Notes: ").append(rs.getString("notes")).append("\n");
            sb.append("───────────────────────────────\n");
        }
        if (sb.length() == 0) {
            routineArea.setText("❗ No records found for user: " + username);
        } else {
            routineArea.setText(sb.toString());
        }
    } catch (SQLException ex) {
        routineArea.setText("⚠️ Error loading routine: " + ex.getMessage());
    }

    routineLayout.getChildren().addAll(heading, routineArea);
    contentArea.getChildren().setAll(routineLayout);
}

    private void getGraphPage(StackPane contentArea) {
        HBox pageLayout = new HBox();
        pageLayout.setPadding(new Insets(30));
        pageLayout.setSpacing(40);

        Label heading = new Label("BMI Calculator");
        heading.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        formBox.setStyle(
                "-fx-background-color: #ffffff; -fx-padding: 30px; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        VBox formLayout = new VBox(12);
        formLayout.setAlignment(Pos.CENTER_LEFT);
        formLayout.setPadding(new Insets(20));
        formLayout.setStyle("-fx-background-color: #ecf0f1; -fx-border-radius: 10px;");
        formLayout.setPrefWidth(400);

        // Username field
        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();

        // Password field
        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();

        // Status label to display messages
        Label statusLabel = new Label();

        // Login button
        Button loginButton = new Button("Login");

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            // Input validation
            if (username.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please fill all fields.");
                return;
            }

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                String sql = "SELECT * FROM register WHERE username = ? AND password = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, username);
                stmt.setString(2, password);

                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    statusLabel.setText("Login successful!");
                    
                    loadGraphPage(contentArea, username);
                } else {
    
                    statusLabel.setText("username, or password.");
                }
            } catch (SQLException ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        
        formLayout.getChildren().addAll(usernameLabel, usernameField, passwordLabel, passwordField, loginButton,
                statusLabel);

        pageLayout.getChildren().add(formLayout);
        contentArea.getChildren().setAll(pageLayout);
    }

    private void loadGraphPage(StackPane contentArea, String username) {
    VBox graphAndMoodBox = new VBox(20);
    graphAndMoodBox.setPadding(new Insets(20));
    graphAndMoodBox.setStyle("-fx-background-color: linear-gradient(to bottom right, #f5f7fa, #c3cfe2); -fx-background-radius: 15px;");
    graphAndMoodBox.setMaxWidth(900);

    // ================= Top Navigation =================
    HBox navBar = new HBox(20);
    navBar.setAlignment(Pos.CENTER_LEFT);
    navBar.setPadding(new Insets(10));
    navBar.setStyle("-fx-background-color: #dcdde1; -fx-background-radius: 10px;");

    Button lineChartBtn = new Button("Line Chart");
    Button barChartBtn = new Button("Bar Chart");

    lineChartBtn.setStyle("-fx-background-color: #74b9ff; -fx-text-fill: white; -fx-font-weight: bold;");
    barChartBtn.setStyle("-fx-background-color: white; -fx-font-weight: bold;");

    navBar.getChildren().addAll(lineChartBtn, barChartBtn);

    // ================= Chart Axes =================
    CategoryAxis xAxis = new CategoryAxis();
    xAxis.setLabel("Date");
    NumberAxis yAxis = new NumberAxis();
    yAxis.setLabel("Value");

    LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
    lineChart.setTitle("Your Daily Gym and Sleep Analysis");
    lineChart.setMinHeight(400);
    lineChart.setLegendVisible(true);
    lineChart.setStyle("-fx-background-color: #ffffff; -fx-border-radius: 10px; -fx-background-radius: 10px;");

    BarChart<String, Number> barChart = new BarChart<>(new CategoryAxis(), new NumberAxis());
    barChart.setTitle("Your Daily Gym and Sleep Analysis");
    barChart.setMinHeight(400);
    barChart.setLegendVisible(true);
    barChart.setStyle("-fx-background-color: #ffffff; -fx-border-radius: 10px; -fx-background-radius: 10px;");

    // Series
    XYChart.Series<String, Number> gymTimeSeriesLine = new XYChart.Series<>();
    gymTimeSeriesLine.setName("Total Gym Time (minutes)");
    XYChart.Series<String, Number> sleepSeriesLine = new XYChart.Series<>();
    sleepSeriesLine.setName("Sleep Hours");

    XYChart.Series<String, Number> gymTimeSeriesBar = new XYChart.Series<>();
    gymTimeSeriesBar.setName("Total Gym Time (minutes)");
    XYChart.Series<String, Number> sleepSeriesBar = new XYChart.Series<>();
    sleepSeriesBar.setName("Sleep Hours");

    // ================= Mood Table =================
    Label moodTitle = new Label("Mood Timeline:");
    moodTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

    GridPane moodGrid = new GridPane();
    moodGrid.setPadding(new Insets(10));
    moodGrid.setHgap(20);
    moodGrid.setVgap(10);
    moodGrid.setStyle("-fx-background-color: #fefefe; -fx-border-color: #dcdde1; -fx-border-radius: 8px;");
    moodGrid.add(new Label("Date"), 0, 0);
    moodGrid.add(new Label("Mood"), 1, 0);

    int row = 1;

    try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
        String sql = "SELECT activity_date, total_gym_time_minutes, sleep_hours, mood FROM user_gym_activity WHERE username = ? ORDER BY activity_date";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, username);
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            String date = rs.getDate("activity_date").toString();
            float gymTime = rs.getFloat("total_gym_time_minutes");
            float sleep = rs.getFloat("sleep_hours");
            String mood = rs.getString("mood");

            // Add to chart data
            gymTimeSeriesLine.getData().add(new XYChart.Data<>(date, gymTime));
            sleepSeriesLine.getData().add(new XYChart.Data<>(date, sleep));
            gymTimeSeriesBar.getData().add(new XYChart.Data<>(date, gymTime));
            sleepSeriesBar.getData().add(new XYChart.Data<>(date, sleep));

            // Add to mood table
            Label dateLabel = new Label(date);
            Label moodLabel = new Label(mood);
            if (row % 2 == 0) {
                dateLabel.setStyle("-fx-background-color: #f1f2f6;");
                moodLabel.setStyle("-fx-background-color: #f1f2f6;");
            }
            moodGrid.add(dateLabel, 0, row);
            moodGrid.add(moodLabel, 1, row);
            row++;
        }

    } catch (SQLException ex) {
        ex.printStackTrace();
    }

    lineChart.getData().addAll(gymTimeSeriesLine, sleepSeriesLine);
    barChart.getData().addAll(gymTimeSeriesBar, sleepSeriesBar);

    // ================= Toggle Logic =================
    VBox chartBox = new VBox(lineChart); // start with LineChart

    lineChartBtn.setOnAction(e -> {
        chartBox.getChildren().setAll(lineChart);
        lineChartBtn.setStyle("-fx-background-color: #74b9ff; -fx-text-fill: white; -fx-font-weight: bold;");
        barChartBtn.setStyle("-fx-background-color: white; -fx-font-weight: bold;");
    });

    barChartBtn.setOnAction(e -> {
        chartBox.getChildren().setAll(barChart);
        barChartBtn.setStyle("-fx-background-color: #74b9ff; -fx-text-fill: white; -fx-font-weight: bold;");
        lineChartBtn.setStyle("-fx-background-color: white; -fx-font-weight: bold;");
    });

    // ================= Final Layout =================
    graphAndMoodBox.getChildren().addAll(navBar, chartBox, moodTitle, moodGrid);

    ScrollPane mainScrollPane = new ScrollPane(graphAndMoodBox);
    mainScrollPane.setFitToWidth(true);
    mainScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
    mainScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
    mainScrollPane.setStyle("-fx-background-color:transparent;");

    contentArea.getChildren().setAll(mainScrollPane);
}

}
