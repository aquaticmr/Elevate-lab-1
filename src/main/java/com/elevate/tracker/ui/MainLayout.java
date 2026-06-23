package com.elevate.tracker.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MainLayout extends BorderPane {

    private final VBox sidebar;
    private final StackPane contentArea;

    private Button btnDashboard;
    private Button btnExpenses;
    private Button btnCategories;

    private DashboardView dashboardView;
    private ExpensesView expensesView;
    private CategoriesView categoriesView;

    public MainLayout() {
        this.sidebar = new VBox();
        this.contentArea = new StackPane();

        initSidebar();
        initContentArea();

        this.setLeft(sidebar);
        this.setCenter(contentArea);

        // Load dashboard by default
        showDashboard();
    }

    private void initSidebar() {
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);
        sidebar.setMinWidth(220);

        // Header/App Title
        VBox headerBox = new VBox(4);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new javafx.geometry.Insets(0, 0, 30, 0));

        Label appName = new Label("Elevate");
        appName.setFont(Font.font("System", FontWeight.BOLD, 22));
        appName.setTextFill(Color.WHITE);

        Label appSubtitle = new Label("EXPENSE TRACKER");
        appSubtitle.setFont(Font.font("System", FontWeight.SEMI_BOLD, 10));
        appSubtitle.setTextFill(Color.valueOf(Theme.COLOR_TEXT_SECONDARY));
        
        headerBox.getChildren().addAll(appName, appSubtitle);

        // Navigation Buttons
        btnDashboard = createNavButton("📊  Dashboard");
        btnExpenses = createNavButton("💸  Expenses");
        btnCategories = createNavButton("🏷️  Categories");

        btnDashboard.setOnAction(e -> showDashboard());
        btnExpenses.setOnAction(e -> showExpenses());
        btnCategories.setOnAction(e -> showCategories());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Version Label at bottom
        Label version = new Label("v1.0.0");
        version.setFont(Font.font("System", FontWeight.NORMAL, 10));
        version.setTextFill(Color.valueOf(Theme.COLOR_TEXT_SECONDARY));
        version.setAlignment(Pos.CENTER);
        version.setMaxWidth(Double.MAX_VALUE);

        sidebar.getChildren().addAll(headerBox, btnDashboard, btnExpenses, btnCategories, spacer, version);
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    private void initContentArea() {
        contentArea.setPadding(Theme.PADDING_LARGE);
        contentArea.setStyle("-fx-background-color: " + Theme.COLOR_BG + ";");
    }

    public void showDashboard() {
        setActiveButton(btnDashboard);
        if (dashboardView == null) {
            dashboardView = new DashboardView(this);
        } else {
            dashboardView.refreshData(); // Refresh metrics and JFreeChart
        }
        contentArea.getChildren().setAll(dashboardView);
    }

    public void showExpenses() {
        setActiveButton(btnExpenses);
        if (expensesView == null) {
            expensesView = new ExpensesView(this);
        } else {
            expensesView.refreshData();
        }
        contentArea.getChildren().setAll(expensesView);
    }

    public void showCategories() {
        setActiveButton(btnCategories);
        if (categoriesView == null) {
            categoriesView = new CategoriesView(this);
        } else {
            categoriesView.refreshData();
        }
        contentArea.getChildren().setAll(categoriesView);
    }

    private void setActiveButton(Button activeButton) {
        btnDashboard.getStyleClass().remove("active");
        btnExpenses.getStyleClass().remove("active");
        btnCategories.getStyleClass().remove("active");
        activeButton.getStyleClass().add("active");
    }
}
